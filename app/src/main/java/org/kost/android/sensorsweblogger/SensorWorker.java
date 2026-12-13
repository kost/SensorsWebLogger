package org.kost.android.sensorsweblogger;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.DateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Takes one reading from every available environment sensor and sends it to the configured URL. */
public class SensorWorker extends Worker {
    private static final String TAG = "SensorWorker";
    private static final long SENSOR_TIMEOUT_SECONDS = 10;

    public SensorWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        SensorManager sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager == null) return Result.success();

        String deviceName = Prefs.deviceName(context);
        String url = Prefs.url(context);

        String lat = "na";
        String lon = "na";
        if (Prefs.includeLocation(context)) {
            Location location = new BestLastLocation().getBestLocation(context);
            if (location != null) {
                lat = String.valueOf(location.getLatitude());
                lon = String.valueOf(location.getLongitude());
            }
        }

        int sent = 0;
        int failed = 0;
        SendSensorData sender = new SendSensorData();
        for (int type : HandleSensors.SENSOR_TYPES) {
            Sensor sensor = sensorManager.getDefaultSensor(type);
            if (sensor == null) continue;

            SensorEvent event = readOnce(sensorManager, sensor);
            if (event == null) continue;

            Map<String, String> params = new LinkedHashMap<>();
            params.put("device", deviceName);
            params.put("sensor", sensor.getName());
            params.put("value", String.valueOf(event.values[0]));
            params.put("timestamp", String.valueOf(event.timestamp));
            params.put("lat", lat);
            params.put("lon", lon);

            if (sender.sendData(url, params)) {
                sent++;
            } else {
                failed++;
            }
        }

        String status = DateFormat.getDateTimeInstance().format(new Date())
                + ": sent " + sent + ", failed " + failed;
        Log.i(TAG, status);
        Prefs.get(context).edit().putString(Prefs.KEY_LAST_STATUS, status).apply();
        return Result.success();
    }

    private static SensorEvent readOnce(SensorManager sensorManager, Sensor sensor) {
        final SensorEvent[] result = new SensorEvent[1];
        final CountDownLatch latch = new CountDownLatch(1);
        SensorEventListener listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (result[0] == null) {
                    result[0] = event;
                    latch.countDown();
                }
            }

            @Override
            public void onAccuracyChanged(Sensor s, int accuracy) {
            }
        };

        HandlerThread thread = new HandlerThread("sensor-read");
        thread.start();
        try {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL,
                    new Handler(thread.getLooper()));
            latch.await(SENSOR_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            sensorManager.unregisterListener(listener);
            thread.quitSafely();
        }
        return result[0];
    }
}
