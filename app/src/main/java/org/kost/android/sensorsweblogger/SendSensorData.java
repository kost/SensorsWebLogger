package org.kost.android.sensorsweblogger;

import android.net.Uri;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

public class SendSensorData {
    private static final String TAG = "SendSensorData";
    private static final int TIMEOUT_MS = 15000;

    protected String addSensorDataToUrl(String url, Map<String, String> params) {
        Uri.Builder builder = Uri.parse(url).buildUpon();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            builder.appendQueryParameter(entry.getKey(), entry.getValue());
        }
        return builder.build().toString();
    }

    /** Sends the readings as GET query parameters. Returns true on a 2xx response. */
    public boolean sendData(String baseUrl, Map<String, String> params) {
        String logUrl = addSensorDataToUrl(baseUrl, params);
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(logUrl).openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            int code = connection.getResponseCode();
            try (InputStream in = code < 400 ? connection.getInputStream() : connection.getErrorStream()) {
                if (in != null) {
                    byte[] buffer = new byte[1024];
                    while (in.read(buffer) != -1) {
                        // drain so the connection can be reused
                    }
                }
            }
            return code >= 200 && code < 300;
        } catch (IOException | ClassCastException | IllegalArgumentException e) {
            Log.w(TAG, "Sending to " + baseUrl + " failed: " + e);
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
