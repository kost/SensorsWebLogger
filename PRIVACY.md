# Sensors Web Logger – Privacy Policy

_Last updated: 13 December 2026_

Sensors Web Logger ("the app") is an open source application (GNU GPL v2.0) that periodically reads the
environment sensors of your device and sends the readings to a web address (URL) that **you** configure.

## Data the app processes

| Data | When | Purpose |
|------|------|---------|
| Sensor readings (light, ambient temperature, pressure, relative humidity) and their timestamps | Always, while logging is started | Core functionality: logging the readings to your server |
| Device name you type in Settings (default "MyDevice") | Always, while logging is started | Identifying the device on your server |
| Device location (latitude and longitude), including in the background | Only if you turn on **Include location** in Settings and grant the location permission | Attaching the location to each reading |

## Where the data goes

- The data is sent **only** to the URL you entered in Settings. By default this is `http://127.0.0.1/`
  (the device itself), so nothing leaves the device until you change it.
- The developer does not receive, collect, store or sell any data. The app contains no analytics,
  advertising or third-party SDKs.
- If you enter an `http://` URL the data is sent unencrypted. Use an `https://` URL to protect it in transit.
- What happens with the data on the server you configured is governed by whoever operates that server.

## Your choices

- Location is off by default. You can turn it off at any time in Settings, or revoke the permission
  in Android settings.
- Use **Stop Service** in the app menu to stop all logging. Uninstalling the app removes all its settings.

## Contact

Questions about this policy: open an issue at https://github.com/kost/SensorsWebLogger/issues
