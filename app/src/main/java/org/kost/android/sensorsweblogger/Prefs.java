package org.kost.android.sensorsweblogger;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

/** Typed access to the settings shared by the UI and the background worker. */
public final class Prefs {
    public static final String KEY_DEVICE_NAME = "pref_device_name";
    public static final String KEY_URL = "pref_url";
    public static final String KEY_LOCATION = "pref_location";
    public static final String KEY_SYNC_FREQUENCY = "sync_frequency";
    public static final String KEY_LAST_STATUS = "last_status";
    public static final String KEY_RUNNING = "running";

    private Prefs() {
    }

    public static SharedPreferences get(Context context) {
        PreferenceManager.setDefaultValues(context, R.xml.pref_general, false);
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static String deviceName(Context context) {
        return get(context).getString(KEY_DEVICE_NAME, context.getString(R.string.pref_default_device_name));
    }

    public static String url(Context context) {
        return get(context).getString(KEY_URL, context.getString(R.string.pref_default_url));
    }

    public static boolean includeLocation(Context context) {
        return get(context).getBoolean(KEY_LOCATION, false);
    }

    public static boolean isRunning(Context context) {
        return get(context).getBoolean(KEY_RUNNING, false);
    }

    /** Sync interval in minutes. WorkManager does not run periodic work more often than every 15 minutes. */
    public static long intervalMinutes(Context context) {
        try {
            return Math.max(15, Long.parseLong(get(context).getString(KEY_SYNC_FREQUENCY, "15")));
        } catch (NumberFormatException e) {
            return 15;
        }
    }
}
