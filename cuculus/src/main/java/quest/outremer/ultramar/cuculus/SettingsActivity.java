package quest.outremer.ultramar.cuculus;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Explicit, independent configuration task; never redirects on resume. */
public final class SettingsActivity extends Activity {
    private Preferences preferences;
    private TextView current;
    private ListView list;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = new Preferences(this);
        LinearLayout content = Ui.column(this);
        Ui.text(this, content, R.string.heading, 24);
        current = Ui.text(this, content, R.string.no_target, 18);
        Ui.text(this, content, R.string.picker_hint, 14);
        Ui.button(this, content, R.string.home_settings, view -> Ui.openHomeSettings(this));

        list = new ListView(this);
        TextView empty = Ui.text(this, content, R.string.no_apps, 16);
        list.setEmptyView(empty);
        content.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(content);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        final PackageManager pm = getPackageManager();
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = pm.queryIntentActivities(launcher, 0);
        final List<Target> targets = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo info : found) {
            if (info.activityInfo == null) {
                continue;
            }
            String name = info.activityInfo.packageName;
            if (getPackageName().equals(name) || !seen.add(name)
                    || pm.getLaunchIntentForPackage(name) == null) {
                continue;
            }
            CharSequence label = info.loadLabel(pm);
            targets.add(new Target(name, label == null ? name : label.toString()));
        }
        final Collator collator = Collator.getInstance();
        // Collections.sort, rather than List.sort, for Android 5 compatibility.
        java.util.Collections.sort(targets, (a, b) -> {
            int order = collator.compare(a.label, b.label);
            return order == 0 ? a.packageName.compareTo(b.packageName) : order;
        });

        final List<String> rows = new ArrayList<>();
        for (Target target : targets) {
            rows.add(target.label + "\n" + target.packageName);
        }
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, rows));
        list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        String selected = preferences.target();
        current.setText(selected.isEmpty() ? getString(R.string.no_target)
                : getString(R.string.current_target, selected));
        list.clearChoices();
        for (int i = 0; i < targets.size(); i++) {
            if (selected.equals(targets.get(i).packageName)) {
                list.setItemChecked(i, true);
                current.setText(getString(R.string.current_target, targets.get(i).label
                        + " (" + selected + ")"));
                break;
            }
        }
        list.setOnItemClickListener((parent, view, position, id) -> {
            Target target = targets.get(position);
            if (preferences.select(target.packageName)) {
                current.setText(getString(R.string.current_target,
                        target.label + " (" + target.packageName + ")"));
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.save_failed, Toast.LENGTH_LONG).show();
                refresh();
            }
        });
    }

    private static final class Target {
        final String packageName;
        final String label;

        Target(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }
    }
}
