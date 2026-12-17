# Panel Assistant evaluation

Recorded 2026-12-06. External Android dashboard client under evaluation, not an Ultramar Portal fork or committed replacement. Focus Ultramaris is the HA installation; Cura is one Sistema, not the installation name.

## Motivation and observations

- Conventional HA dashboard/Companion rendering is usable on only four of the user's 20+ Android devices (Pixel Tablet, Galaxy tablet, Pixel phone, Flip 4). Existing custom HA integration can rate-limit dashboard state delivery under load.
- Initial test on an unrooted Unecto UE010 (ECO_10): stock HA barely loads; Panel Assistant is very responsive after initial entity hydration/filtering. User also reports excellent device controls. This is qualitative, not a measured benchmark.
- Retain existing Lovelace configurations and custom cards. Filter irrelevant states upstream rather than merely dropping them after delivery. Rate limiting and filtering can complement each other; validate interactions.
- Trial before fleet-wide rollout; do not retire Portal, Cuculus or Companion functionality prematurely.

## Observed issues and wishlist

| Priority | Item | Status / desired behavior |
|---|---|---|
| High | Cold launch configuration overlay | User reports setup/configure overlay on cold launch despite existing configuration. Collect build, setup status and logs; dashboard should open directly on valid setup. Cause unverified. |
| High | In-use entity reoptimization | User reports unexpected renderer reload with reoptimizing-entities message during active use. Separate discovery from application; prefer hot subscription update if feasible, otherwise retain last known-good filter and apply only when idle, display off, scheduled, or manually approved. Preserve current view and interaction state where possible. |
| High | Arbitrary application launch | Direct authenticated HA action targeting a panel and Android package, optionally activity/deep link; return outcome. Avoid dependence on ADB or cloud push for routine control. No documented arbitrary-launch control established in current evaluation. |
| High | Foreground application reporting | Report actual foreground package/activity where permissions permit, so automation can reconcile desired and actual state. |
| Medium | App inventory | Discover launchable installed apps with readable names and stable package IDs. |
| Medium | Launcher ownership | Explicit dedicated-kiosk vs general-purpose mode; preserve chosen launcher on updates; avoid conflicts with Cuculus/Portal. User would consider Panel Assistant default launcher if arbitrary app launching works. |
| Medium | Rootless maintenance connectivity | Investigate modern paired wireless ADB discovery/reconnect; do not require permanent legacy TCP ADB for dashboard/control. |

These are internal evaluation items, not submitted upstream issues. Confirm installed app/integration versions and reproduce before filing. Prefer upstream fixes over a fork.

## Future centralized ADB management

The current Cassia-based ADB commissioning procedure is a historical workstation workflow. The intended fleet architecture now places the ADB gateway on OHS as a standalone host-level service. Ultramar Terminal will be its primary operator client. This is not implemented yet; the initial gateway will not depend on Home Assistant, and Portal remains an Android runtime application rather than an ADB host. See [the Android gateway plan](../android-fleet/ADB-GATEWAY-PLAN.md).

## Entity filter learning

Documentation describes static configuration scanning plus runtime dependency evidence. Use Entities > Scan dashboard now, visit relevant tabs/pop-ups/conditional paths, inspect candidates and safety checks, pin indirect dependencies, and Apply policy set. Avoid clearing learned data without cause. A stable set should need fewer changes over time, but automatic reload frequency and actual trigger remain unverified; dynamic templates may continue introducing dependencies. Current docs describe retaining a known-good filter while rebuilding candidates. If cards become stale, review/pin dependencies; unfiltered reload is fallback (may be slow on weak hardware).

## ADB and control

Unecto production build: ro.debuggable=0, ro.build.type=user, no accessible su. Wireless pairing and connection work, then adb tcpip 5555 enables legacy network ADB for current runtime. service.adb.tcp.port=5555; persist.adb.tcp.port unset; attempting to set persistent property failed. Reboot survival untested. Root-only Panel Assistant Network ADB switch absent on this phone. Do not root solely for ADB; keep legacy ADB on trusted LAN. Panel Assistant ordinary device controls/dashboard are separate from ADB; maintenance may require it. Companion command_launch_app is a possible fallback (local persistent connection preferable to cloud push), but user reports unreliable mobile notification commands; prefer acknowledged native control.

## Next validation

- Cold boot and app relaunch: capture overlay, app/integration versions, setup status and logs.
- Track unexpected reloads with timestamps, current view, filter counts and diagnostics; compare after learning stabilizes.
- Verify Streamline, templated heroes, conditional cards, YAMP and other custom cards; pin dependencies as needed.
- Test Wi-Fi/HA restart recovery and long-running memory/CPU behavior. Compare stock HA, Panel Assistant unfiltered (only if practicable) and filtered on same device; no quantified performance claim yet.
- Verify launcher selection, app updates and reboot behavior; do not remove existing kiosk controls until proven.

## Amazon Fire 7 (2019, Mustang) trial — 2026-12-16

Dak reports PASS working on the $20 Fire tablet after USB ADB commissioning, without a firmware modification during this trial. Observed via ADB on Emma: `KFMUWI`, `mustang`, Android 9/API 28, `armeabi-v7a,armeabi`, stock active and preferred WebView `com.amazon.webview.chromium` version `114.amazon-webview-v114-5735-tablet.5735.220.49`, version code 60657432. Only Amazon WebView listed as valid. Pre-install `MemTotal: 1000076 kB`, `MemFree: 66876 kB`, `MemAvailable: 299120 kB`, `Buffers: 4740 kB`, `Cached: 291696 kB`. Wi-Fi `10.0.0.131/23`; `adb -d tcpip 5555` and network connection authenticated successfully. PASS installation/use reported working; exact installed release, profile, control capabilities, post-install resource use and cold reboot behavior not yet verified. Root has not been established for this tablet.

Next: measure steady-state and interactive PASS resource use, test screen off/wake with USB recovery available, inspect current default Home and device-admin state, capture Fire OS build/bootloader/root facts and provider list. Do not replace the working Amazon WebView or flash a generic image: provider eligibility is firmware-specific and a Mustang custom ROM requires a verified compatible unlock path. Evaluate reversible rootless kiosk commissioning first; full root, custom ROM and persistent network ADB remain separate unverified milestones. Record new evidence as tested. 

### Mustang post-install diagnostics (2026-12-16)

Firmware `PS7329.3851N` / incremental `0029294005124` (Fire OS 7.3.2.9), security patch `2023-08-01`, `user`, `ro.debuggable=0`, `ro.boot.flash.locked=1`, verified boot `green`, vbmeta state empty. Shell UID 2000, no `su`. `/sys/class/backlight` absent. Default HOME resolves to `com.amazon.firelauncher/.Launcher`; PASS device administrator `io.panelassistant.android/.platform.PanelDeviceAdminReceiver` appears in device-policy dump. PASS main-process snapshot: TOTAL PSS 180296 KiB, swap PSS 17138 KiB, graphics PSS 43626 KiB, Java heap PSS 19196 KiB, native heap PSS 23396 KiB, code PSS 35624 KiB. System post-install MemTotal 1000076 KiB; MemFree 78976 KiB; MemAvailable 208720 KiB; Buffers 1628 KiB; Cached 196460 KiB. This is one uncontrolled snapshot, not the complete WebView process footprint. ADB `input keyevent 223` yields `mWakefulness=Asleep`, `Display Power: state=OFF` after five seconds; `input keyevent 224` executes via Wi-Fi, user reports waking worked. Touch wake, native PASS screen route, deep sleep recovery and cold boot still unverified. No root, firmware, packages or launcher changed in this test.

Next pass: Dak requested disabling Amazon consumer-app bloat. Inventory actual enabled packages and PSS by process before selecting optional apps, log changes with rollback via `pm enable --user 0`, retain Amazon WebView, existing launcher (until independent HOME recovery verified), OS frameworks and OTA/security components. Avoid broad Amazon namespace removal or borrowing Fire TV debloat lists without model-specific evidence.

### Mustang staged rootless debloat

See [Mustang device-specific package policy, recovery script, tests and raw PSS inventory](mustang/README.md). Pre-debloat inventory confirms 27 already-disabled packages and a combined ~342 MiB PSS across PASS and its primary WebView renderer. The first device trial confirmed OEM package protection for Whisperlink, Kindle Special Offers and client metrics. MkII skips these three and handles further verified protected refusals without aborting the remaining optional candidates. MkII is host-side mock-tested; no successful real-device debloat, RAM improvement or reboot behavior has yet been verified. Exact rollback restores prior per-user enabled settings, not arbitrary defaults.

## References

- https://panel-assistant.io/manage/built-in-renderer/
- https://panel-assistant.io/manage/performance/
- https://panel-assistant.io/reference/api/
- https://panel-assistant.io/release-notes/
- https://github.com/panel-assistant/android
- https://github.com/panel-assistant/ha-integration
