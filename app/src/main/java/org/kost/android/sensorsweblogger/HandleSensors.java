package org.kost.android.sensorsweblogger;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.widget.TextView;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Detects the supported environment sensors and schedules the periodic logging work. */
public class HandleSensors {
    public static final String WORK_NAME = "sensor_logging";

    /** Environment sensors the app logs. */
    public static final int[] SENSOR_TYPES = {
            Sensor.TYPE_LIGHT,
            Sensor.TYPE_AMBIENT_TEMPERATURE,
            Sensor.TYPE_PRESSURE,
            Sensor.TYPE_RELATIVE_HUMIDITY,
    };

    private static final String[] SENSOR_LABELS = {
            "light", "ambient temperature", "pressure", "relative humidity",
    };

    private final List<Sensor> available = new ArrayList<>();

    public HandleSensors(Context context, TextView txtView) {
        if (txtView != null) txtView.append("Detecting Sensors\n");

        SensorManager sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager == null) {
            if (txtView != null) txtView.append("No sensor service!\n");
            return;
        }

        for (Sensor sensor : sensorManager.getSensorList(Sensor.TYPE_ALL)) {
            if (txtView != null) txtView.append("Sensor: " + sensor.getName() + "\n");
        }

        for (int i = 0; i < SENSOR_TYPES.length; i++) {
            Sensor sensor = sensorManager.getDefaultSensor(SENSOR_TYPES[i]);
            if (sensor != null) {
                available.add(sensor);
            } else if (txtView != null) {
                txtView.append("No " + SENSOR_LABELS[i] + " sensor!\n");
            }
        }
    }

    public List<Sensor> getAvailable() {
        return available;
    }

    /** Schedules (or reschedules with the current interval) the periodic logging work. Survives reboots. */
    public static void start(Context context) {
        long minutes = Prefs.intervalMinutes(context);
        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(SensorWorker.class, minutes, TimeUnit.MINUTES).build();
        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request);
        Prefs.get(context).edit().putBoolean(Prefs.KEY_RUNNING, true).apply();
    }

    public static void stop(Context context) {
        WorkManager.getInstance(context.getApplicationContext()).cancelUniqueWork(WORK_NAME);
        Prefs.get(context).edit().putBoolean(Prefs.KEY_RUNNING, false).apply();
    }
}
