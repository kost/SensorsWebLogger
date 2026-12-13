# SensorsWebLogger
Android application - Sensors Web Logger

This application will send Environment Sensors data together with location to custom URL you specify. It is actually nice alternative to Arduino sensors if you just need logging of the temperature/humidity/pressure and your phone have such sensors.
It tries to be nice with battery as it will try to get the best location possible with current settings on the phone.
In order to protect your privacy, application logs sensors data to the localhost (127.0.0.1) by default. You can change URL in Settings. HTTPS URLs are supported and encouraged in order to protect your privacy.
Source is available under GNU General Public License(GNU GPL) v2.0.

Location is optional and off by default. See [PRIVACY.md](PRIVACY.md).

Logging runs through WorkManager, so it survives reboots. Android does not run periodic work more often than every 15 minutes.

Each reading is sent as an HTTP GET with the query parameters `device`, `sensor`, `value`, `timestamp`, `lat` and `lon` (`lat`/`lon` are `na` when location is off or unknown).

# Build

Requires JDK 17 or 21 and the Android SDK (platform 36). Clone the repository, change to the project directory and run:

    ANDROID_HOME=~/Android/Sdk ./gradlew assembleDebug

Release bundle for Google Play (sign it with your upload key):

    ANDROID_HOME=~/Android/Sdk ./gradlew bundleRelease
