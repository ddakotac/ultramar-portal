# MkI trial — 2026-12-16

Operator on Emma, USB connection; model KFMUWI, build PS7329.3851N.
Operator transcript excerpts (stack traces omitted):

| Group | Recovery journal basename | Result |
|---|---|---|
| whisperlink | debloat-whisperlink-20261216-222625.l7kBkJ | Security exception: Cannot disable a protected package: com.amazon.whisperlink.core.android |
| extras | debloat-extras-20261216-222649.ZitNaZ | Security exception: Cannot disable a protected package: com.amazon.kindle.kso |
| metrics | debloat-metrics-20261216-222700.HR7YvV | Security exception: Cannot disable a protected package: com.amazon.client.metrics |

All three were initially enabled=0 (default) and each group logged "Package manager refused or connection failed; stopping. Journal retained." No successful package mutation was reported. The other extras were not attempted. Journals are under ~/.local/share/outremer/android/mustang/ on Emma. Verify current states if necessary, rather than blindly restoring a package whose change was rejected.

MkII treats the explicit protected-package refusal as a nonfatal skip only if an unchanged original state is verified. The three observed protected packages are skipped without retrying on this specific firmware. Unexpected errors still stop the run.
