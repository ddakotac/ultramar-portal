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

## Amazon Fire 7 (2019) / Mustang

Profile: [amazon-fire7-mustang.yaml](amazon-fire7-mustang.yaml), 1.0.0, experimental. Exact KFMUWI / mustang / PS7329.3851N matching (lowercase normalized facts). Amazon identifies this model as MT8163V/B, 32-bit ABI, 1 GB RAM: https://www.developer.amazon.com/docs/fire-tablets/ft-device-specifications-fire-models.html?v=firehd7_2019 . The owner's stock Fire OS 7.3.2.9 has Android 9, no su, and only Amazon WebView 114 eligible. PASS works, device admin receiver appears in the device-policy dump, ADB 223/224 sleep/wake worked, but the app does not inherit ADB shell privileges. Use rootless screen-timeout with the runtime's device-admin fallback if available, not privileged keyevent. On 2026-12-16 the owner confirmed that screen control works via PASS. Exact active profile revision/route and Android power-state evidence were not supplied; keep the archived candidate experimental until these, local wake, lock-screen recovery and long-sleep behavior are checked. Device-admin lock may require the device PIN afterward. No provisioning changes to packages, WebView, launcher or display settings. See [Mustang dossier](../mustang/README.md) for refused protected packages and baseline PSS.

## Samsung Galaxy A10e / SM-A102U

Profile: [samsung-galaxy-a10e-sm-a102u.yaml](samsung-galaxy-a10e-sm-a102u.yaml), 1.0.0, experimental. Owner corrected identification to A10e and provided [device evidence](evidence/20261216-a10e-sm-a102u.md). Match exact SM-A102U / a10e / PPR1.180610.011.A102USQSDAVD1, stock Android 9 / API 28, 32-bit ABI, no su. Exynos 7884B and 294 physical PPI per Samsung specification sheet. Rootless screen-timeout plus Android proximity driver; PASS device admin receiver observed. Camera and microphone are advertised candidates. No ambient-light sensor declared. Backlight sysfs exists but privileges unproven, so do not select a privileged backlight driver. Preserve the active Chrome 138 WebView and 280 dpi override; no software or package provisioning. Validate profile, screen off/on, proximity calibration, wake-on-wave, lock screen and recovery after extended sleep before marking verified.

## Samsung Galaxy A10 (reference draft, not the owner's A10e)

Profile: [samsung-galaxy-a10.yaml](samsung-galaxy-a10.yaml), 0.1.0, draft. Assumes the actual Galaxy A10 SM-A105 variant (not A10e SM-A102 or A10s SM-A107) and stock unrooted firmware. Matches SM-A105 model prefix plus a10 device prefix pending owner-supplied exact identity. Exynos 7884 hardware family reference: https://www.ifixit.com/Device/Samsung_Galaxy_A10 . Do not activate if the observed identity differs; revise from device facts. Ordinary Android enumeration handles sensors, microphone and camera. Collect build, root availability, WebView, device admin, Android sensor observations and screen controls. Test actual screen off, remote wake, local wake, lock-screen behavior and recovery. No provisioning changes. Both rootless profiles use the screen-timeout driver ID previously reported by the G7 validator; target runtime must still validate. If that driver is unavailable, check the installed Profile page driver catalogue; safe fallback is paired screen.brightness-zero declaration and brightness-zero route, not an invented driver. Format: https://panel-assistant.io/reference/profiles/format/ .

## ONN 100071483 / Ella

Profile: [onn-100071483.yaml](onn-100071483.yaml), version 1.0.0.

Evidence, 2026-12-10: user confirmed the supplied profile resolved the screen control problem on Ella. Hardware model and device both 100071483, manufacturer JOYAR, platform mt8168. Magisk 31.0 root execution and root-owned hapaneld-helper processes observed. `/sys/class/backlight/` absent. ADB input keyevents 223/224 successfully slept and woke the device. Generic profile explicitly reported DIM ONLY, using brightness-zero; custom profile uses screen.keyevent / keyevent. No firmware, SELinux or APK changes needed. Custom profile uses no fallback and exact model/device matching.

Archived YAML is the exact candidate supplied before user confirmed success, not a fresh export from the tablet. Keep maturity experimental pending broader validation; local touch-to-wake, recovery after extended sleep, reboot behavior, and operation on other ONN firmware are not yet established. Do not automatically apply to unrelated ONN models or non-rooted variants.

Separate issue: Companion minimal APK update rejected with INSTALL_FAILED_UPDATE_INCOMPATIBLE (signatures do not match). Not evidence of broken root; retain installed app and its signing channel rather than uninstalling merely to switch updater. Distribution source not confirmed.
