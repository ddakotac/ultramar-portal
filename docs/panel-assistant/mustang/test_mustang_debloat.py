"""Unit-style subprocess tests with a fake ADB; not a hardware test."""
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SCRIPT = Path(__file__).with_name("mustang-debloat.sh")
FAKE = r"""#!/usr/bin/env python3
import json,os,sys
from pathlib import Path
f=Path(os.environ["FAKE_STATE"]); s=json.loads(f.read_text())
a=sys.argv[1:]
if a==["-d","get-serialno"]: print("USB123"); sys.exit(0)
assert a[:2]==["-s","USB123"], a
a=a[2:]
if a==["get-state"]: print("device"); sys.exit(0)
assert a.pop(0)=="shell"
if a[0]=="getprop":
 print({"ro.product.model":"KFMUWI","ro.product.device":"mustang","ro.build.display.id":s["build"],"ro.serialno":"USB123"}.get(a[1],"")); sys.exit(0)
if a==["pm","help"]: print("default-state disable-user enable"); sys.exit(0)
if a[:3]==["pm","list","packages"]:
 for p,v in s["packages"].items():
  if (a[3]=="-e" and v in (0,1)) or (a[3]=="-d" and v not in (0,1)): print("package:"+p)
 sys.exit(0)
if a[:2]==["dumpsys","package"]:
 if a[2] in s["packages"]: print("  User 0: ceDataInode=123 installed=true hidden=false enabled="+str(s["packages"][a[2]]))
 sys.exit(0)
if a[0]=="pm" and a[1] in ("disable-user","enable","default-state"):
 p=a[-1]
 if a[1]=="disable-user" and s.get("protected")==p:
  print("Security exception: Cannot disable a protected package: "+p,file=sys.stderr); sys.exit(1)
 if a[1]=="disable-user" and s.get("refuse")==p: print("SecurityException", file=sys.stderr); sys.exit(1)
 s["packages"][p]={"disable-user":3,"enable":1,"default-state":0}[a[1]]
 f.write_text(json.dumps(s)); print("Package "+p+" new state"); sys.exit(0)
if a==["cat","/proc/meminfo"]: print("MemAvailable: 200000 kB"); sys.exit(0)
if a[0]=="dumpsys" or a[0]=="cmd": print("mock"); sys.exit(0)
raise SystemExit("unhandled "+str(a))
"""
class TestDebloat(unittest.TestCase):
    def setUp(self):
        td=tempfile.TemporaryDirectory(); self.addCleanup(td.cleanup)
        self.root=Path(td.name)
        self.state=self.root/"state.json"
        self.original={"build":"PS7329.3851N","packages":{
            "com.amazon.kindle.kso":0,"com.amazon.recess":1,
            "com.amazon.cloud9.kids":3,"com.amazon.comms.kids":0,
            "com.amazon.webview.chromium":0,"com.amazon.firelauncher":0,
            "com.amazon.client.metrics":0}}
        self.state.write_text(json.dumps(self.original))
        adb=self.root/"adb"; adb.write_text(FAKE); adb.chmod(0o755)
        sleep=self.root/"sleep"; sleep.write_text("#!/bin/sh\nexit 0\n"); sleep.chmod(0o755)
        self.env=dict(os.environ, PATH=str(self.root)+":"+os.environ["PATH"],
                      FAKE_STATE=str(self.state), MUSTANG_STATE_ROOT=str(self.root/"journals"))
    def run_script(self,mode,arg=None):
        return subprocess.run(["bash",str(SCRIPT),mode,"USB123"]+([str(arg)] if arg else []),
                              env=self.env,text=True,capture_output=True)
    def read(self): return json.loads(self.state.read_text())
    def journals(self): return list((self.root/"journals").glob("debloat-*"))
    def test_plan_read_only(self):
        r=self.run_script("plan","extras"); self.assertEqual(r.returncode,0,r.stderr)
        self.assertEqual(self.read(),self.original)
        self.assertFalse(self.journals())
    def test_apply_and_exact_rollback(self):
        r=self.run_script("apply","extras"); self.assertEqual(r.returncode,0,r.stderr)
        changed=self.read()["packages"]
        for p in ("com.amazon.recess","com.amazon.comms.kids"):
            self.assertEqual(changed[p],3)
        for p in ("com.amazon.kindle.kso","com.amazon.webview.chromium","com.amazon.firelauncher","com.amazon.client.metrics"):
            self.assertEqual(changed[p],0)
        b=self.journals()[0]
        self.assertNotIn("cloud9.kids",(b/"rollback.tsv").read_text())
        r=self.run_script("rollback",b); self.assertEqual(r.returncode,0,r.stderr)
        self.assertEqual(self.read(),self.original)
    def test_wrong_build(self):
        self.state.write_text(json.dumps(dict(self.original,build="wrong")))
        r=self.run_script("apply","extras")
        self.assertNotEqual(r.returncode,0)
        self.assertFalse(self.journals())
    def test_refusal_preserves_recovery(self):
        self.state.write_text(json.dumps(dict(self.original,refuse="com.amazon.comms.kids")))
        r=self.run_script("apply","extras")
        self.assertNotEqual(r.returncode,0)
        self.assertEqual(self.read()["packages"]["com.amazon.recess"],3)
        self.assertEqual(self.read()["packages"]["com.amazon.comms.kids"],0)
        r=self.run_script("rollback",self.journals()[0]); self.assertEqual(r.returncode,0,r.stderr)
        self.assertEqual(self.read()["packages"],self.original["packages"])
    def test_protected_refusal_continues_without_rollback_entry(self):
        self.state.write_text(json.dumps(dict(self.original,protected="com.amazon.recess")))
        r=self.run_script("apply","extras"); self.assertEqual(r.returncode,0,r.stderr)
        changed=self.read()["packages"]
        self.assertEqual(changed["com.amazon.kindle.kso"],0)
        self.assertEqual(changed["com.amazon.recess"],1)
        self.assertEqual(changed["com.amazon.comms.kids"],3)
        b=self.journals()[0]
        self.assertNotIn("com.amazon.recess",(b/"rollback.tsv").read_text())
        self.assertIn("com.amazon.recess\tverified-unchanged",(b/"protected.tsv").read_text())
        self.assertIn("com.amazon.kindle.kso\tknown-protected",(b/"protected.tsv").read_text())
        r=self.run_script("rollback",b); self.assertEqual(r.returncode,0,r.stderr)
        self.assertEqual(self.read()["packages"],self.original["packages"])
if __name__=="__main__": unittest.main()
