# Fire 7 Mustang — reversible kiosk debloat

Target: Amazon Fire 7 (2019), KFMUWI / mustang, Fire OS 7.3.2.9
(`PS7329.3851N`), Android 9, 32-bit ARM. PASS works on the stock locked,
unrooted firmware and Amazon WebView. Do not transplant this package policy
to other builds or devices without review.

## 2026-12-16 inventory

Raw operator-supplied package, process and PSS evidence:
[evidence/20261216-pre-debloat.md](evidence/20261216-pre-debloat.md).
Original SHA-256:
`093af1ac0ed8149571795e246b932618191dae369f52e2cc3d3f4fe1feb2f0d4`.
Operator baseline directory:
`/home/dakota/.local/share/outremer/android/mustang/debloat-20261216-221236`.

27 packages were already disabled, including the obvious Amazon consumer
apps. Preserve those states. The main PASS process used 150597 KiB PSS and
the active Amazon WebView sandbox 199204 KiB PSS, or 349801 KiB (~342 MiB)
combined; auxiliary WebView processes are not included. These are
single-snapshot measurements, not a benchmark or a guaranteed reclaimable
amount of RAM.

| Package | Observed PSS (KiB) | Decision |
|---|---:|---|
| com.amazon.whisperlink.core.android | 10296 | OEM-protected; ADB disable refused on target build |
| com.amazon.client.metrics | 11218 | OEM-protected; ADB disable refused on target build |
| amazon.speech.sim | 22263 | Inspect bindings first; other Fire devices have reported system-UI dependencies; Mustang behavior unverified |
| com.amazon.tcomm | 7606 | Retain until dependency analysis |
| com.amazon.imp | 6077 | Retain; sign-in/account dependencies possible |
| com.amazon.platform | 5970 | Retain |
| com.amazon.kindle.kso | Not observed | OEM-protected; ADB disable refused on target build |
| com.amazon.recess | Not observed | Optional promotional component cleanup |
| com.amazon.cloud9.kids | Not observed | Optional Kids cleanup |
| com.amazon.comms.kids | Not observed | Optional Kids cleanup |

Preserve the sole eligible WebView provider, launcher, settings, account and
device management infrastructure, Wi-Fi, OTA and security services. The
extras are for a dedicated kiosk that does not use Amazon Kids or Special
Offers. They are not expected to recover significant steady-state RAM based
on this snapshot. Preserve all third-party applications; do not remove
existing kiosk infrastructure.

## Initial device trial (2026-12-16)

The owner ran the initial utility on USB-connected Mustang using the reviewed
firmware. All three attempts were rejected by the Android package manager
with `SecurityException: Cannot disable a protected package`. The refused
packages were Whisperlink, Kindle Special Offers and client metrics.
Every group stopped at that first refusal (no successful disable reported);
the three remaining extras were not reached. The shell retained each
recovery journal, but an unchanged package needs no rollback.
The operator can verify the original enabled=0 settings with dumpsys.

MkII skips the three confirmed protected packages on the reviewed build.
A newly encountered explicit protected-package refusal is recorded in
`protected.tsv`, and only if the original enabled setting is verified
unchanged, its rollback entry is removed and the next candidate tested.
Any other failure stops the run with its pre-mutation journal preserved.
No rootless workaround, package removal, OTA change or boot modification is
attempted.

## Run on Emma using USB ADB

From an authenticated repo checkout:

```bash
cd Ultramar-Portal/docs/panel-assistant/mustang
D=$(adb -d get-serialno)
bash mustang-debloat.sh plan "$D" extras
bash mustang-debloat.sh apply "$D" extras
```

Maintain USB attachment. Check PASS dashboard, switch between cards, use
screen off/on, test Settings, and test Wi-Fi. The three remaining optional
extras are the only untested disabled-state candidates from this inventory;
apply only if Amazon Kids is unused. The whisperlink and metrics groups
now report the confirmed blocked candidates without attempting changes.
Watch for dependency errors or increased reconnects.
Inspect the untested speech-service and other dependencies with:

```bash
bash mustang-debloat.sh inspect "$D"
```

Every apply writes a new journal and captures before/after PSS, meminfo,
enabled/disabled lists, launcher and WebView information in
`~/.local/share/outremer/android/mustang/debloat-<group>-*`.
The after snapshot follows 15 seconds' settling time. Compare repeated
measurements under the same dashboard, screen state and workload for an
actual performance conclusion. No automatic reboot, root, file deletion,
APK uninstall or app data clearing. A reboot test remains a separate step
after confirming functionality and keeping USB available.

## Rollback

Use the exact printed journal directory; rollback restores only packages
recorded before mutation in that run, in reverse order. It restores
originally default-state packages with `pm default-state` and explicitly
enabled packages with `pm enable`, verifying each setting. Pre-existing
disabled packages remain untouched. The journal is retained on errors.

```bash
bash mustang-debloat.sh rollback "$D" /path/to/printed/journal
```

If using multiple groups, roll back the most recent run first. The tool
checks physical tablet identity and requires the reviewed build for apply.
It must confirm the package manager supports exact default-state rollback
before proceeding. Fire OS may refuse privileged package changes; record verified protected
refusals, stop on any other failure and do not circumvent the package policy. Recovery still requires a
responsive, authorized ADB connection.

## Validation

MkII shell syntax and five host-side fake-ADB unit tests passed:
read-only plan; exact rollback preserving prior disabled packages; rejection
of a different firmware; unexpected refusal after partial mutation with
recovery journal; explicit protected refusal with verified unchanged state
and continued execution. MkI ran on the real tablet and encountered three
protected-package refusals; MkII has not yet been run on it. No successful
debloat result or RAM improvement claimed until operator validation.

```bash
bash -n mustang-debloat.sh
python3 test_mustang_debloat.py -v
```
