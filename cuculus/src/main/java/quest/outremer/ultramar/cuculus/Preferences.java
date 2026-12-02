package quest.outremer.ultramar.cuculus;

import android.content.Context;
import android.content.SharedPreferences;

final class Preferences {
    private static final String TARGET = "target";
    private static final String START = "window_start";
    private static final String COUNT = "window_count";
    private static final String BLOCKED = "blocked";

    private final SharedPreferences prefs;

    Preferences(Context context) {
        prefs = context.getSharedPreferences("cuculus", Context.MODE_PRIVATE);
    }

    String target() {
        return prefs.getString(TARGET, "");
    }

    boolean blocked() {
        return prefs.getBoolean(BLOCKED, false);
    }

    boolean select(String packageName) {
        return reset(prefs.edit().putString(TARGET, packageName)).commit();
    }

    boolean retry() {
        return reset(prefs.edit()).commit();
    }

    boolean permitLaunch(long nowMs) {
        LaunchWindow old = new LaunchWindow(prefs.getLong(START, 0),
                prefs.getInt(COUNT, 0), blocked());
        LaunchWindow next = old.next(nowMs);
        // Persist before launching so process death cannot erase the guard.
        boolean saved = prefs.edit().putLong(START, next.startMs)
                .putInt(COUNT, next.count).putBoolean(BLOCKED, next.blocked).commit();
        return saved && !next.blocked;
    }

    private SharedPreferences.Editor reset(SharedPreferences.Editor editor) {
        return editor.remove(START).remove(COUNT).remove(BLOCKED);
    }
}
