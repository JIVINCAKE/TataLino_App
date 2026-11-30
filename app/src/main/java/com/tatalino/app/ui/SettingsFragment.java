package com.tatalino.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.tatalino.app.R;
import com.tatalino.app.reminder.ReminderScheduler;
import com.tatalino.app.util.PrefsManager;
import com.tatalino.app.util.TimeUtils;

/** Settings / Profile: edit account, theme (light/dark/system), study reminder and About. */
public class SettingsFragment extends Fragment {

    private PrefsManager prefs;
    private TextView tvAccountValue;
    private TextView tvAppearanceValue;
    private TextView tvReminderValue;

    private final ActivityResultLauncher<String> notificationPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted && isAdded()) {
                    Toast.makeText(requireContext(), R.string.reminder_perm_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        prefs = new PrefsManager(requireContext());

        View rowAccount = root.findViewById(R.id.row_account);
        View rowAppearance = root.findViewById(R.id.row_appearance);
        View rowReminder = root.findViewById(R.id.row_reminder);
        View rowAbout = root.findViewById(R.id.row_about);

        tvAccountValue = bindRow(rowAccount, R.string.setting_account, R.drawable.ic_mascot, false);
        tvAppearanceValue = bindRow(rowAppearance, R.string.setting_appearance, R.drawable.ic_visibility, false);
        tvReminderValue = bindRow(rowReminder, R.string.setting_reminders, R.drawable.ic_bell, true);
        bindRow(rowAbout, R.string.setting_about, R.drawable.ic_info, true);
        rowAppearance.findViewById(R.id.iv_row_chevron).setVisibility(View.GONE);
        // The mascot is a full-colour image, so it must not be tinted.
        ImageViewCompat.setImageTintList((ImageView) rowAccount.findViewById(R.id.iv_row_icon), null);

        rowAccount.setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), ProfileSetupActivity.class);
            i.putExtra(ProfileSetupActivity.EXTRA_EDIT_MODE, true);
            startActivity(i);
        });
        rowReminder.setOnClickListener(v -> onReminderClicked());
        rowAbout.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.ok, null)
                .show());

        setupThemeChooser(root);
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshValues();
    }

    /** Fills an included settings row and returns its value TextView. */
    private TextView bindRow(View row, int titleRes, @DrawableRes int iconRes, boolean showChevron) {
        ((TextView) row.findViewById(R.id.tv_row_title)).setText(titleRes);
        ((ImageView) row.findViewById(R.id.iv_row_icon)).setImageResource(iconRes);
        row.findViewById(R.id.iv_row_chevron).setVisibility(View.VISIBLE);
        return row.findViewById(R.id.tv_row_value);
    }

    private void refreshValues() {
        int age = prefs.getAge();
        tvAccountValue.setText(age > 0
                ? getString(R.string.account_sub_age, prefs.getName(), age)
                : prefs.getName());

        switch (prefs.getThemeMode()) {
            case PrefsManager.THEME_LIGHT:
                tvAppearanceValue.setText(R.string.mode_light);
                break;
            case PrefsManager.THEME_DARK:
                tvAppearanceValue.setText(R.string.mode_dark);
                break;
            default:
                tvAppearanceValue.setText(R.string.mode_system);
        }

        tvReminderValue.setText(prefs.isReminderOn()
                ? TimeUtils.clockOf(prefs.getReminderHour(), prefs.getReminderMinute())
                : getString(R.string.reminder_off));
    }

    // ---- Theme ----
    private void setupThemeChooser(View root) {
        MaterialButtonToggleGroup group = root.findViewById(R.id.group_theme);
        switch (prefs.getThemeMode()) {
            case PrefsManager.THEME_LIGHT:
                group.check(R.id.btn_theme_light);
                break;
            case PrefsManager.THEME_DARK:
                group.check(R.id.btn_theme_dark);
                break;
            default:
                group.check(R.id.btn_theme_system);
        }
        group.addOnButtonCheckedListener((g, checkedId, isChecked) -> {
            if (!isChecked) return;
            int mode = checkedId == R.id.btn_theme_light ? PrefsManager.THEME_LIGHT
                    : checkedId == R.id.btn_theme_dark ? PrefsManager.THEME_DARK
                    : PrefsManager.THEME_SYSTEM;
            if (mode != prefs.getThemeMode()) {
                prefs.setThemeMode(mode);   // recreates the activity with the new theme
            }
        });
    }

    // ---- Study reminder ----
    private void onReminderClicked() {
        if (!prefs.isReminderOn()) {
            showTimePicker();
            return;
        }
        String[] options = {getString(R.string.reminder_change), getString(R.string.reminder_turn_off)};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.setting_reminders)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showTimePicker();
                    } else {
                        prefs.saveReminder(false, prefs.getReminderHour(), prefs.getReminderMinute());
                        ReminderScheduler.cancel(requireContext());
                        refreshValues();
                        Toast.makeText(requireContext(), R.string.reminder_disabled, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showTimePicker() {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(prefs.getReminderHour())
                .setMinute(prefs.getReminderMinute())
                .setTitleText(R.string.reminder_picker_title)
                .build();
        picker.addOnPositiveButtonClickListener(v -> enableReminder(picker.getHour(), picker.getMinute()));
        picker.show(getChildFragmentManager(), "reminder_time");
    }

    private void enableReminder(int hour, int minute) {
        prefs.saveReminder(true, hour, minute);
        ReminderScheduler.schedule(requireContext(), hour, minute);
        refreshValues();
        Toast.makeText(requireContext(),
                getString(R.string.reminder_set, TimeUtils.clockOf(hour, minute)), Toast.LENGTH_SHORT).show();

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
