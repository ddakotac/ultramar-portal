package quest.outremer.ultramar.cuculus;

/**
 * Small deterministic guard, independent of Android. A fourth launch is allowed;
 * a fifth within the 20-second window pauses further automatic launches.
 */
final class LaunchWindow {
    static final long WINDOW_MS = 20_000L;
    static final int MAX_LAUNCHES = 4;

    final long startMs;
    final int count;
    final boolean blocked;

    LaunchWindow(long startMs, int count, boolean blocked) {
        this.startMs = startMs;
        this.count = count;
        this.blocked = blocked;
    }

    LaunchWindow next(long nowMs) {
        if (blocked) {
            return this;
        }
        // Also reset on wall-clock rollback or an absent/corrupt window.
        if (count <= 0 || nowMs < startMs || nowMs - startMs >= WINDOW_MS) {
            return new LaunchWindow(nowMs, 1, false);
        }
        if (count >= MAX_LAUNCHES) {
            return new LaunchWindow(startMs, count, true);
        }
        return new LaunchWindow(startMs, count + 1, false);
    }
}
