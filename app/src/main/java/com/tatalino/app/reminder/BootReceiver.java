package com.tatalino.app.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.tatalino.app.util.PrefsManager;

/** Alarms are cleared on reboot, so re-schedule the reminder if it was turned on. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            PrefsManager prefs = new PrefsManager(context);
            if (prefs.isReminderOn()) {
                ReminderScheduler.schedule(context, prefs.getReminderHour(), prefs.getReminderMinute());
            }
        }
    }
}
