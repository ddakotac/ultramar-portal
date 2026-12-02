# Cuculus MkXI

Version 0.1.0 · Experimental · Android 5.0+ (API 21)

Cuculus is the single-app Home redirector in the Ultramar family. Like a cuckoo,
it occupies the Android Home slot and lets another app do the work.

Select an installed application, then select Cuculus as the Android Home app.
When Android resumes its Home activity, Cuculus opens the selected application's
normal launcher intent in a separate task. Android, not Cuculus, manages the
target application's process and task lifecycle.

No service, boot receiver, polling, network access, Accessibility, Device Owner
or root. No runtime libraries and no dependence on Lucerna or Portal.
This is not a secure kiosk, a hang detector or an independent crash supervisor.
A native crash dialog or another resumable task can delay/prevent return to Home.
A clean exit or crash is recovered only if Android actually resumes Home.

## Build

From the repository root, using the existing JDK 17 / Gradle wrapper and
Android SDK 35 setup:

```sh
./gradlew :cuculus:lintDebug :cuculus:testDebugUnitTest :cuculus:assembleDebug
```

APK: `cuculus/build/outputs/apk/debug/cuculus-debug.apk`.
Debug signing is suitable for qualification; use a stable private release key
and APK Signature Scheme v1 when distributing an Android 5-compatible release.
The current module does not configure release signing.

## Install and configure

```sh
DEV=tab4.lan:5555
adb connect "$DEV"
adb -s "$DEV" install -r cuculus/build/outputs/apk/debug/cuculus-debug.apk
adb -s "$DEV" shell am start -n quest.outremer.ultramar.cuculus/.SettingsActivity
```

Select Kodi (`org.xbmc.kodi`) or another target. Use **Choose Android Home app**
to select Cuculus, or clear the old launcher's defaults in Android Settings
and press Home, choosing Cuculus and **Always**. Android 5 vendor ROMs may
present different UI. Do not disable or uninstall the previous launcher.

Settings remains accessible via the explicit ADB command above and the normal
Cuculus app icon when using another launcher. The Settings screen is a separate
task and is excluded from Recents.

## Crash-loop protection

At most four Home redirects are permitted in a 20-second window. A fifth
pauses automatic redirects and displays a recovery screen; **Retry launch**
or reselecting the target clears the guard. A missing/unlaunchable target
also presents a recovery screen. Rapid deliberate Home presses can trigger
the guard. The state is persistent, including across process death and reboot,
until manually reset; a non-blocked expired window resets automatically.

## Qualification on Tab4 (Android 5.1.1 / API 22)

1. Install the APK and open Settings; verify that Kodi is listed and selection
   persists across reopening.
2. Set Cuculus as Home and press Home; Kodi should launch.
3. Press Home from Kodi, then exit Kodi normally; verify Kodi returns and no
   second task is created unnecessarily.
4. Reboot, unlock if required and verify Kodi launches without a boot receiver.
5. Exercise actual application crash/exit if reproducible. A native crash dialog
   may need dismissal. `am force-stop` can be used as a separate destructive
   test but is not equivalent to an ordinary process crash.
6. Press Home rapidly to exercise the crash-loop recovery screen; retry or
   reselect the target and confirm recovery. If rapid Home presses are
   intercepted by Kodi, use a fast-exiting test app instead.
7. Verify Lucerna display sleep and wake still work unchanged; verify the
   explicit Settings command while Kodi is in front.
8. Change Home back to the original launcher, uninstall Cuculus, verify Home.

Useful logs:

```sh
adb -s "$DEV" logcat -s Cuculus:I AndroidRuntime:E
adb -s "$DEV" shell dumpsys activity activities
```

Rollback:

```sh
adb -s "$DEV" uninstall quest.outremer.ultramar.cuculus
adb -s "$DEV" shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

No change to existing Portal or Lucerna configuration is necessary.
The existing Portal application remains in :app. Only the Gradle module
inclusion is shared. Public distribution is not part of this experimental
commit; keep private repository contents and signing credentials private.
