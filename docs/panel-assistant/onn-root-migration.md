# Regular ONN 100135924 root migration

## Status (2026-12-11)

COMPLETE: on 2026-12-11 Dak confirmed Veil, Cubicula and Atrium all running Panel Assistant with Magisk root. Veil and Cubicula independently demonstrated successful boot of official Magisk 31.0 and persistent network ADB; Cubicula explicitly returned root through `su -c id` and removed its obsolete Kitsune manager APK. Atrium preparation verified all three partition backups, identical kernel/DTB/ramdisk to Veil, and preservation of nat_y=600. Atrium final success is user-reported, not independently logged here. Removal of the old manager APK on Veil and Atrium, individual profile activation, privileged helper process checks, and screen sleep/wake tests are not separately confirmed. All three use the shared 100135924 profile candidate; Ella remains a separate model. The root migration is complete; remaining per-device functional tests are separate.

Scope: ONN 100135924, device mid7021_mq, MT6765, custom ARM64 conversion kernel, LineageOS 22.2 GSI, unlocked bootloader, A/B partitions, Kitsune 26.4. Not Ella (100071483). Kitsune's broken manager stub caused hanging su requests and Panel Assistant initialization stalls. Native rooted ADB was usable independently. Do not use Kitsune's internal uninstaller or flash an image from another tablet.

## Procedure

Install adb and fastboot on the Linux workstation if needed. Obtain official Magisk v31.0 from https://github.com/topjohnwu/Magisk/releases/tag/v31.0. Use a trusted LAN, authorized ADB, USB access, and a known working physical recovery/fastboot path before flashing. Retain original partition images outside temporary directories and back them up separately.

Set variables for the actual target; run in Bash on x86_64 Linux. A fresh backup directory intentionally fails if it already exists.

```bash
HOST=atrium-tab.lan
NAME=atrium
D="$HOST:5555"
WORK=$(mktemp -d /tmp/onn-magisk.XXXXXXXX)
BACKUP="$HOME/.local/share/outremer/android/$NAME/boot-backup-$(date +%Y%m%d-%H%M%S)"
mkdir -p "$(dirname "$BACKUP")"
mkdir "$BACKUP"
curl -fL --retry 3 https://github.com/topjohnwu/Magisk/releases/download/v31.0/Magisk-v31.0.apk -o "$WORK/Magisk-v31.0.apk"
unzip -p "$WORK/Magisk-v31.0.apk" lib/x86_64/libmagiskboot.so > "$WORK/magiskboot"
chmod +x "$WORK/magiskboot"
MB="$WORK/magiskboot"
```

### Read-only extraction and inspection

```bash
(
set -euo pipefail
adb connect "$D"
adb -s "$D" root
sleep 3
adb connect "$D"
[ "$(adb -s "$D" shell id -u | tr -d '\r')" = 0 ]
[ "$(adb -s "$D" shell getprop ro.product.model | tr -d '\r')" = 100135924 ]
[ "$(adb -s "$D" shell getprop ro.product.device | tr -d '\r')" = mid7021_mq ]
SLOT=$(adb -s "$D" shell getprop ro.boot.slot_suffix | tr -d '\r')
[[ "$SLOT" =~ ^_[ab]$ ]]
printf '%s\n' "$SLOT" > "$BACKUP/active-slot"
for BASE in boot init_boot vendor_boot; do
    P="${BASE}${SLOT}"; DEV="/dev/block/by-name/$P"
    SIZE=$(adb -s "$D" shell "blockdev --getsize64 $DEV" | tr -d '\r')
    [[ "$SIZE" =~ ^[1-9][0-9]*$ ]]
    adb -s "$D" exec-out "dd if=$DEV bs=1048576 2>/dev/null" > "$BACKUP/$P.img.partial"
    [ "$(stat -c%s "$BACKUP/$P.img.partial")" = "$SIZE" ]
    REMOTE=$(adb -s "$D" shell "sha256sum $DEV" | awk '{print $1}')
    LOCAL=$(sha256sum "$BACKUP/$P.img.partial" | awk '{print $1}')
    [ "$REMOTE" = "$LOCAL" ]
    mv "$BACKUP/$P.img.partial" "$BACKUP/$P.img"
done
(cd "$BACKUP"; sha256sum "boot$SLOT.img" "init_boot$SLOT.img" "vendor_boot$SLOT.img" > SHA256SUMS)
mkdir "$WORK/original"
cd "$WORK/original"
"$MB" unpack "$BACKUP/boot$SLOT.img" 2>&1 | tee "$BACKUP/original-unpack.txt"
sha256sum kernel dtb > "$BACKUP/kernel-original.sha256"
RC=0; "$MB" cpio ramdisk.cpio test || RC=$?
[ "$RC" -eq 1 ]
"$MB" cpio ramdisk.cpio 'exists .backup/.magisk'
"$MB" cpio ramdisk.cpio 'exists .backup/init'
"$MB" cpio ramdisk.cpio 'ls -r overlay.d'
)
```

Review before continuing. Known decompressed kernel hash: 1842c42e81bacacd5aa8ac319f92682d7de9ae609a20080c85c033fda67a8fcd. DTB: 531aef36946a3b60548ac98862e35d3664e389c9a608965c9b9ad3375b4ce956. Known overlay contains init.mid7021cap.rc, magisk64.xz and stub.xz. The init script is an old diagnostic recorder, observed stopped on Veil; it was deliberately not transplanted. Investigate any difference or unexpected modification before proceeding.

Veil and Cubicula had identical original kernel, DTB and ramdisk, but different command lines: cst226se_core.nat_y=1024 and 600 respectively. Preserve the entire command line, not just its touchscreen parameter. Existing permissive SELinux boot parameter was inherited, not introduced. Only boot_a was patched on both tablets; init_boot and vendor_boot were backed up but not modified.

### Restore and stage

```bash
(
set -euo pipefail
SLOT=$(cat "$BACKUP/active-slot")
mkdir "$WORK/restore"
cd "$WORK/restore"
"$MB" unpack "$BACKUP/boot$SLOT.img"
"$MB" cpio ramdisk.cpio restore
"$MB" cpio ramdisk.cpio test
"$MB" repack "$BACKUP/boot$SLOT.img" "$BACKUP/$NAME-boot-restored.img"
mkdir verify; cd verify
"$MB" unpack "$BACKUP/$NAME-boot-restored.img" 2>&1 | tee "$BACKUP/restored-unpack.txt"
sha256sum -c "$BACKUP/kernel-original.sha256"
"$MB" cpio ramdisk.cpio test
ORIG=$(grep '^CMDLINE' "$BACKUP/original-unpack.txt")
NEW=$(grep '^CMDLINE' "$BACKUP/restored-unpack.txt")
[ "$ORIG" = "$NEW" ]
adb -s "$D" install -r "$WORK/Magisk-v31.0.apk"
adb -s "$D" push "$BACKUP/$NAME-boot-restored.img" "/sdcard/Download/$NAME-boot-restored.img"
adb -s "$D" shell monkey -p com.topjohnwu.magisk -c android.intent.category.LAUNCHER 1
)
```

On target: official Magisk > Install > Select and Patch a File > select the restored image > Let's Go. Do not Direct Install. Record exact generated basename.

### Retrieve and verify

```bash
(
set -euo pipefail
SLOT=$(cat "$BACKUP/active-slot")
adb -s "$D" shell 'ls -lt /sdcard/Download/magisk_patched-31000_*.img'
read -rp 'Exact newly generated filename (basename): ' PATCH
[[ "$PATCH" =~ ^magisk_patched-31000_[a-zA-Z0-9]+\.img$ ]]
IMAGE="$BACKUP/$NAME-boot-magisk31.img"
adb -s "$D" pull "/sdcard/Download/$PATCH" "$IMAGE"
SIZE=$(stat -c%s "$IMAGE")
[ "$SIZE" -gt 0 ] && [ "$SIZE" -le "$(stat -c%s "$BACKUP/boot$SLOT.img")" ] || exit 1
cd "$(mktemp -d "$WORK/verify.XXXXXXXX")"
"$MB" unpack "$IMAGE" 2>&1 | tee "$BACKUP/patched-unpack.txt"
sha256sum -c "$BACKUP/kernel-original.sha256"
ORIG=$(grep '^CMDLINE' "$BACKUP/original-unpack.txt")
NEW=$(grep '^CMDLINE' "$BACKUP/patched-unpack.txt")
[ "$ORIG" = "$NEW" ]
RC=0; "$MB" cpio ramdisk.cpio test || RC=$?
[ "$RC" -eq 1 ]
"$MB" cpio ramdisk.cpio 'ls -r overlay.d'
if "$MB" cpio ramdisk.cpio 'exists overlay.d/init.mid7021cap.rc'; then exit 1; fi
cd "$BACKUP"
sha256sum -c SHA256SUMS
sha256sum "$NAME-boot-magisk31.img" > SHA256SUMS-MAGISK31
)
```

Expected new overlay: init-ld.xz, magisk.xz, stub.xz. The individual steps have been exercised successfully on two devices; this generalized recipe with additional command-line gates has not itself been run end-to-end.

### Flash and acceptance

Connect correct tablet over USB, ensure physical fastboot recovery works, and reboot to bootloader: `adb -s "$D" reboot bootloader`. Inspect `fastboot devices`, `fastboot getvar product` (expected mid7021_mq_32) and `fastboot getvar current-slot` (must match saved active-slot). Use the exact fastboot serial if more than one device present; otherwise ensure only correct tablet is connected. Stop on mismatch. From the backup directory:

```bash
cd "$BACKUP"
SLOT=$(cat active-slot)
sha256sum -c SHA256SUMS &&
sha256sum -c SHA256SUMS-MAGISK31 &&
fastboot flash "boot$SLOT" "$NAME-boot-magisk31.img" &&
fastboot reboot
```

First boot on Veil showed prolonged black screen before LineageOS logo. Confirm actual boot/device state before intervening. After boot: adb connect; sys.boot_completed=1; magisk -v=31.0:MAGISK:R; shell id normally UID 2000; authorize `su -c id` and confirm UID 0. Remove old manager APK with `adb -s "$D" uninstall io.github.huskydg.magisk` only after root works. Authorize PASS, restart it, check root-owned hapaneld-helper and management registration. Import [regular ONN profile](profiles/onn-100135924.yaml) and test screen control. Lower WS Shield temporarily for commissioning if needed; raise afterward. If PASS keeps restarting, set another Home launcher or temporarily disable its package, then re-enable without clearing data.

Rollback: enter fastboot on target, verify slot and identity, verify original backup checksum, flash ONLY original `boot$SLOT.img` to its matching slot and reboot. This restores boot partition but cannot undo any userdata changes. No factory reset, slot switch, vbmeta change or GSI reflash in this procedure.
