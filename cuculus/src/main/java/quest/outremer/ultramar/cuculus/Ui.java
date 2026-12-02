package quest.outremer.ultramar.cuculus;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

final class Ui {
    private Ui() {}

    static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    static LinearLayout column(Activity activity) {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 20);
        layout.setPadding(padding, padding, padding, padding);
        return layout;
    }

    static TextView text(Activity activity, LinearLayout parent, int resource, float size) {
        TextView view = new TextView(activity);
        view.setText(resource);
        view.setTextSize(size);
        view.setPadding(0, dp(activity, 6), 0, dp(activity, 6));
        parent.addView(view, new LinearLayout.LayoutParams(-1, -2));
        return view;
    }

    static Button button(Activity activity, LinearLayout parent, int resource,
                         View.OnClickListener listener) {
        Button button = new Button(activity);
        button.setText(resource);
        button.setOnClickListener(listener);
        parent.addView(button, new LinearLayout.LayoutParams(-1, -2));
        return button;
    }

    static void openHomeSettings(Activity activity) {
        try {
            activity.startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (ActivityNotFoundException | SecurityException ignored) {
                Toast.makeText(activity, R.string.home_settings_failed, Toast.LENGTH_LONG).show();
            }
        }
    }
}
