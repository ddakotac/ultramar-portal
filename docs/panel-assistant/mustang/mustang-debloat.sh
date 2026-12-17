#!/usr/bin/env bash
# Fire 7 2019 (mustang), Fire OS PS7329.3851N. No root, no removal.
set -euo pipefail
umask 077
die() { printf 'ERROR: %s\n' "$*" >&2; exit 1; }
usage() {
    cat <<'EOF'
Usage:
  bash mustang-debloat.sh plan     ADB_SERIAL extras|whisperlink|metrics
  bash mustang-debloat.sh apply    ADB_SERIAL extras|whisperlink|metrics
  bash mustang-debloat.sh inspect  ADB_SERIAL
  bash mustang-debloat.sh rollback ADB_SERIAL JOURNAL_DIRECTORY

Use the USB serial (adb -d get-serialno) so rollback does not rely on Wi-Fi.
Each apply creates a unique state directory, captures a baseline and changes
only the requested group. Keep the printed directory for rollback.
EOF
}
[[ $# -ge 2 ]] || { usage; exit 1; }
mode=$1; d=$2; arg=${3:-}
a() { adb -s "$d" "$@"; }
prop() { a shell getprop "$1" | tr -d '\r'; }
[[ $(a get-state) == device ]] || die "Target is not connected/authorized"
[[ $(prop ro.product.model) == KFMUWI && $(prop ro.product.device) == mustang ]] ||
    die "Not a Fire 7 2019 Mustang"
build=$(prop ro.build.display.id)
[[ "$mode" != apply || "$build" == PS7329.3851N ]] ||
    die "Different firmware ($build); review the package policy again before applying"
serial=$(prop ro.serialno)
if [[ -z "$serial" ]]; then serial=$(prop ro.boot.serialno); fi

groups() {
    case "$1" in
        extras) printf '%s\n' com.amazon.kindle.kso com.amazon.recess com.amazon.cloud9.kids com.amazon.comms.kids ;;
        whisperlink) printf '%s\n' com.amazon.whisperlink.core.android ;;
        metrics) printf '%s\n' com.amazon.client.metrics ;;
        *) die "Choose extras, whisperlink or metrics" ;;
    esac
}
is_allowed() {
    case "$1" in
        com.amazon.kindle.kso|com.amazon.recess|com.amazon.cloud9.kids|com.amazon.comms.kids|com.amazon.whisperlink.core.android|com.amazon.client.metrics) return 0 ;;
        *) return 1 ;;
    esac
}
known_protected() {
    [[ "$build" == PS7329.3851N ]] || return 1
    case "$1" in
        com.amazon.whisperlink.core.android|com.amazon.kindle.kso|com.amazon.client.metrics) return 0 ;;
        *) return 1 ;;
    esac
}
enabled_list() { a shell pm list packages -e --user 0 | tr -d '\r'; }
disabled_list() { a shell pm list packages -d --user 0 | tr -d '\r'; }
user_enabled_state() {
    a shell dumpsys package "$1" | tr -d '\r' |
        awk '$1=="User" && $2=="0:" && !found {for (i=1;i<=NF;i++) if ($i ~ /^enabled=[0-9]+$/) {sub(/^enabled=/,"",$i); print $i; found=1}}'
}
snapshot() {
    local path=$1
    mkdir -p "$path"
    enabled_list | sort > "$path/enabled.txt"
    disabled_list | sort > "$path/disabled.txt"
    a shell cat /proc/meminfo > "$path/meminfo.txt"
    a shell dumpsys meminfo > "$path/pss.txt"
    a shell dumpsys webviewupdate > "$path/webview.txt"
    a shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME > "$path/home.txt"
}
state_root=${MUSTANG_STATE_ROOT:-"$HOME/.local/share/outremer/android/mustang"}
case "$mode" in
    inspect)
        for p in amazon.speech.sim com.amazon.client.metrics com.amazon.whisperlink.core.android com.amazon.imp com.amazon.tcomm; do
            printf '\n=== %s: running services and bindings ===\n' "$p"
            a shell dumpsys activity services "$p"
        done
        ;;
    plan|apply)
        [[ -n "$arg" ]] || die "Specify a group"
        packages=$(groups "$arg")
        enabled=$(enabled_list)
        printf 'Device KFMUWI / %s / group %s\n' "$build" "$arg"
        case "$arg" in
            extras) echo "Optional promotions, ads and kids services; not measured running." ;;
            whisperlink) echo "Amazon discovery/casting service; may affect Amazon remote/casting." ;;
            metrics) echo "EXPERIMENTAL: may affect Fire OS Settings or produce binding errors. Check Settings after applying." ;;
        esac
        while IFS= read -r p; do
            if known_protected "$p"; then
                printf 'Skip (confirmed OEM-protected on this build): %s\n' "$p"
            elif grep -Fxq "package:$p" <<<"$enabled"; then
                printf 'Candidate: %s (enabled state=%s)\n' "$p" "$(user_enabled_state "$p")"
            else
                printf 'Skip (not enabled): %s\n' "$p"
            fi
        done <<<"$packages"
        [[ "$mode" == apply ]] || exit 0
        # Require the USB serial and a device identity that can also be checked during rollback.
        [[ -n "$serial" ]] || die "Could not establish physical serial identity"
        [[ $(adb -d get-serialno) == "$d" ]] || die "Apply over USB; use adb -d get-serialno as ADB_SERIAL"
        help=$(a shell pm help 2>&1 || true)
        [[ "$help" == *default-state* ]] || die "Package manager lacks verified default-state rollback"
        mkdir -p "$state_root"
        b=$(mktemp -d "$state_root/debloat-${arg}-$(date +%Y%m%d-%H%M%S).XXXXXX")
        printf '%s\n' "$serial" > "$b/device-serial"
        printf '%s\n' "$build" > "$b/build"
        printf '%s\n' "$arg" > "$b/group"
        : > "$b/rollback.tsv"
        : > "$b/protected.tsv"
        changed=0
        blocked=0
        printf 'Recovery journal: %s\n' "$b"
        printf 'Rollback: bash %q rollback %q %q\n' "$0" "$d" "$b"
        snapshot "$b/before"
        while IFS= read -r p; do
            is_allowed "$p" || die "Internal allowlist check: $p"
            if known_protected "$p"; then
                printf '%s\tknown-protected\n' "$p" >> "$b/protected.tsv"
                blocked=$((blocked+1))
                continue
            fi
            enabled=$(enabled_list)
            grep -Fxq "package:$p" <<<"$enabled" || continue
            original=$(user_enabled_state "$p")
            [[ "$original" == 0 || "$original" == 1 ]] || die "Unable to establish enabled state of $p"
            # Journal prior to mutation so interruption after the write remains recoverable.
            printf '%s\t%s\n' "$p" "$original" >> "$b/rollback.tsv"
            ok=0
            if a shell pm disable-user --user 0 "$p" 2>&1 | tee -a "$b/actions.log" "$b/disable-$p.log"; then
                ok=1
            fi
            if grep -Fq "Cannot disable a protected package: $p" "$b/disable-$p.log" &&
               [[ "$(user_enabled_state "$p")" == "$original" ]]; then
                # The refusal is explicit and no setting changed. Preserve the
                # evidence, then remove only this unchanged attempt from rollback.
                printf '%s\tverified-unchanged\n' "$p" >> "$b/protected.tsv"
                sed '$d' "$b/rollback.tsv" > "$b/rollback.tsv.tmp"
                mv "$b/rollback.tsv.tmp" "$b/rollback.tsv"
                blocked=$((blocked+1))
                printf 'OEM-protected (unchanged): %s; continuing\n' "$p"
                continue
            fi
            [[ "$ok" == 1 ]] || die "Unexpected refusal or connection failure; stopping. Journal retained."
            disabled=$(disabled_list)
            grep -Fxq "package:$p" <<<"$disabled" || die "$p did not become disabled; stop, inspect and roll back if necessary"
            printf 'Disabled: %s\n' "$p"
            changed=$((changed+1))
        done <<<"$packages"
        printf 'Disabled: %s; protected/skipped: %s\n' "$changed" "$blocked"
        echo "Capturing post-change snapshot after 15 seconds..."
        sleep 15
        snapshot "$b/after"
        printf '\nAvailable RAM before/after (KiB):\n'
        grep '^MemAvailable:' "$b/before/meminfo.txt" "$b/after/meminfo.txt" || true
        echo "Verify PASS interaction, wake/sleep, Settings and Wi-Fi. No restart performed."
        ;;
    rollback)
        [[ -n "$arg" && -r "$arg/rollback.tsv" && -r "$arg/device-serial" ]] || die "Specify the original journal directory"
        [[ -n "$serial" && $(cat "$arg/device-serial") == "$serial" ]] || die "Journal belongs to a different tablet"
        [[ $(cat "$arg/build") == "$build" ]] || echo "WARNING: firmware changed since the journal was created" >&2
        # Validate the whole journal before changing anything.
        while IFS=$'\t' read -r p original; do
            is_allowed "$p" && [[ "$original" == 0 || "$original" == 1 ]] || die "Unexpected rollback entry"
        done < "$arg/rollback.tsv"
        failed=0
        while IFS=$'\t' read -r p original; do
            cmd=enable
            [[ "$original" == 0 ]] && cmd=default-state
            if a shell pm "$cmd" --user 0 "$p"; then
                if [[ "$(user_enabled_state "$p")" == "$original" ]]; then
                    printf 'Restored %s to enabled=%s\n' "$p" "$original"
                else
                    echo "Restore not verified: $p" >&2; failed=1
                fi
            else
                echo "Restore failed: $p" >&2; failed=1
            fi
        done < <(tac "$arg/rollback.tsv")
        [[ "$failed" == 0 ]] || die "At least one restore failed; journal retained"
        snapshot "$arg/restored-$(date +%Y%m%d-%H%M%S)"
        echo "Rollback verified for all recorded packages. Test PASS and Settings."
        ;;
    *) usage; exit 1 ;;
esac
