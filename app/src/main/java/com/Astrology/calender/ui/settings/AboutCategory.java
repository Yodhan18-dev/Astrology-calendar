package com.Astrology.calender.ui.settings;

import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.Astrology.calender.BuildConfig;
import com.Astrology.calender.Hider;
import com.Astrology.calender.R;

public class AboutCategory extends BaseCategory {
    public AboutCategory(@NonNull FragmentActivity activity, @NonNull PreferenceScreen screen) {
        super(activity, screen);
        setTitle(R.string.about);

        var forceUnhidePref = new Preference(activity);
        forceUnhidePref.setTitle(R.string.force_unhide);
        forceUnhidePref.setIcon(R.drawable.settings_backup_restore_black_24dp);
        forceUnhidePref.setSummary(R.string.force_unhide_description);
        forceUnhidePref.setOnPreferenceClickListener(preference -> {
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(R.string.force_unhide)
                    .setMessage(R.string.force_unhide_confirm_msg)
                    .setPositiveButton(R.string.confirm, (dialog, which) -> {
                        Hider.forceUnhide(activity);
                        Toast.makeText(activity, R.string.performing_force_unhide, Toast.LENGTH_LONG).show();
                        activity.finish();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
            return true;
        });
        addPreference(forceUnhidePref);

        if (BuildConfig.DEBUG) {
            var debugPref = new Preference(activity);
            debugPref.setTitle(R.string.show_debug_info);
            debugPref.setIcon(R.drawable.ic_null);
            debugPref.setSummary(R.string.debug_info_description);
            addPreference(debugPref);
        }
    }
}
