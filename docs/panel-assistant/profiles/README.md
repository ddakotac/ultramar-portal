# Outremer Panel Assistant hardware profiles

## Provisioning convention

Inspect the selected built-in profile and capability diagnostics on every newly commissioned device. Generic is a safe fallback, not a declaration of all available hardware capabilities. Retain a suitable built-in profile where it works; create an exact-match custom profile where demonstrated hardware behavior warrants it. Do not assume matching model numbers guarantee matching firmware or root privileges.

Collect hardware identity using ADB:

```sh
for p in ro.product.model ro.product.device ro.product.manufacturer ro.board.platform; do
    printf '%-28s ' "$p"
    adb -s "$D" shell getprop "$p"
done
```

Export the existing profile; preserve unrelated settings where practical. Custom profiles require a unique ID, non-fallback matching and compatible driver declarations. Validate, import and activate; retain Generic or previous profile as rollback. Test actual behavior, not merely the reported state. Check remote wake, local wake, reboot persistence, connectivity after sleep, lock-screen behavior and any other capabilities changed. Do not enable undocumented hardware controls speculatively.

## ONN 100071483 / Ella

Profile: [onn-100071483.yaml](onn-100071483.yaml), version 1.0.0.

Evidence, 2026-12-10: user confirmed the supplied profile resolved the screen control problem on Ella. Hardware model and device both 100071483, manufacturer JOYAR, platform mt8168. Magisk 31.0 root execution and root-owned hapaneld-helper processes observed. `/sys/class/backlight/` absent. ADB input keyevents 223/224 successfully slept and woke the device. Generic profile explicitly reported DIM ONLY, using brightness-zero; custom profile uses screen.keyevent / keyevent. No firmware, SELinux or APK changes needed. Custom profile uses no fallback and exact model/device matching.

Archived YAML is the exact candidate supplied before user confirmed success, not a fresh export from the tablet. Keep maturity experimental pending broader validation; local touch-to-wake, recovery after extended sleep, reboot behavior, and operation on other ONN firmware are not yet established. Do not automatically apply to unrelated ONN models or non-rooted variants.

Separate issue: Companion minimal APK update rejected with INSTALL_FAILED_UPDATE_INCOMPATIBLE (signatures do not match). Not evidence of broken root; retain installed app and its signing channel rather than uninstalling merely to switch updater. Distribution source not confirmed.
