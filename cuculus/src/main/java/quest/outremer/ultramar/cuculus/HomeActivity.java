package quest.outremer.ultramar.cuculus;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Stay in Android's Home task. Launch the selected app in its own task whenever
 * Android resumes Home. Do not finish this activity or run a background service.
 */
public final class HomeActivity extends Activity {
    private static final String TAG = "Cuculus";
    private Preferences preferences;
    private TextView status;
    private Button configure;
    private Button retry;
    private Button homeSettings;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = new Preferences(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = Ui.column(this);
        scroll.addView(content);
        Ui.text(this, content, R.string.heading, 24);
        status = Ui.text(this, content, R.string.redirecting, 18);
        configure = Ui.button(this, content, R.string.configure, view -> openConfiguration());
        retry = Ui.button(this, content, R.string.retry, view -> {
            if (preferences.retry()) {
                redirect();
            } else {
                fallback(R.string.save_failed, true);
            }
        });
        homeSettings = Ui.button(this, content, R.string.home_settings,
                view -> Ui.openHomeSettings(this));
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        redirect();
    }

    private void redirect() {
        String target = preferences.target();
        if (target.isEmpty()) {
            fallback(R.string.not_configured, false);
            return;
        }
        if (getPackageName().equals(target)) {
            fallback(R.string.target_missing, false);
            return;
        }
        Intent launch = getPackageManager().getLaunchIntentForPackage(target);
        if (launch == null) {
            fallback(R.string.target_missing, false);
            return;
        }
        if (preferences.blocked()) {
            fallback(R.string.loop_blocked, true);
            return;
        }
        if (!preferences.permitLaunch(System.currentTimeMillis())) {
            fallback(preferences.blocked() ? R.string.loop_blocked : R.string.save_failed, true);
            return;
        }

        status.setText(R.string.redirecting);
        configure.setVisibility(View.GONE);
        retry.setVisibility(View.GONE);
        homeSettings.setVisibility(View.GONE);
        // The package-manager intent already has NEW_TASK; keep it explicit.
        // Do not clear the target task: Home should restore existing app state.
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            Log.i(TAG, "Home redirect: " + target);
            startActivity(launch);
        } catch (ActivityNotFoundException | SecurityException failure) {
            Log.w(TAG, "Unable to launch " + target, failure);
            fallback(R.string.launch_failed, true);
        }
    }

    private void fallback(int message, boolean canRetry) {
        status.setText(message);
        configure.setVisibility(View.VISIBLE);
        homeSettings.setVisibility(View.VISIBLE);
        retry.setVisibility(canRetry ? View.VISIBLE : View.GONE);
    }

    private void openConfiguration() {
        try {
            startActivity(new Intent(this, SettingsActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException failure) {
            Toast.makeText(this, R.string.settings_error, Toast.LENGTH_LONG).show();
        }
    }
}
