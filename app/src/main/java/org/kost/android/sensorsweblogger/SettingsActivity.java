package org.kost.android.sensorsweblogger;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import java.util.Map;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        EdgeToEdgeUtil.setup(this);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.settings_container, new SettingsFragment())
                    .commit();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {
        private SwitchPreferenceCompat locationPref;

        private final ActivityResultLauncher<String[]> foregroundLocation =
                registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                        this::onForegroundLocationResult);

        private final ActivityResultLauncher<String> backgroundLocation =
                registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                        granted -> setLocationEnabled(BestLastLocation.hasPermission(requireContext())));

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.pref_general, rootKey);

            locationPref = findPreference(Prefs.KEY_LOCATION);
            if (locationPref != null) {
                // Turning location on goes through the disclosure and permission flow first.
                locationPref.setOnPreferenceChangeListener((pref, newValue) -> {
                    if (Boolean.TRUE.equals(newValue)) {
                        showDisclosure();
                        return false;
                    }
                    return true;
                });
                if (locationPref.isChecked() && !BestLastLocation.hasPermission(requireContext())) {
                    locationPref.setChecked(false);
                }
            }

            Preference frequency = findPreference(Prefs.KEY_SYNC_FREQUENCY);
            if (frequency != null) {
                // Apply the new interval right away if logging is running.
                frequency.setOnPreferenceChangeListener((pref, newValue) -> {
                    pref.getPreferenceManager().getSharedPreferences().edit()
                            .putString(Prefs.KEY_SYNC_FREQUENCY, (String) newValue).apply();
                    if (Prefs.isRunning(requireContext())) HandleSensors.start(requireContext());
                    return true;
                });
            }

            Preference privacy = findPreference("pref_privacy");
            if (privacy != null) {
                privacy.setOnPreferenceClickListener(pref -> {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse(getString(R.string.privacy_policy_url))));
                    return true;
                });
            }
        }

        @Override
        public void onViewCreated(@androidx.annotation.NonNull android.view.View view, Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            EdgeToEdgeUtil.padContent(getListView());
            getListView().setClipToPadding(false);
        }

        /** Prominent disclosure required by Google Play before requesting location. */
        private void showDisclosure() {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.location_disclosure_title)
                    .setMessage(R.string.location_disclosure_text)
                    .setPositiveButton(R.string.location_disclosure_accept, (d, w) ->
                            foregroundLocation.launch(new String[]{
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION}))
                    .setNegativeButton(R.string.location_disclosure_decline, null)
                    .show();
        }

        private void onForegroundLocationResult(Map<String, Boolean> result) {
            if (!BestLastLocation.hasPermission(requireContext())) {
                setLocationEnabled(false);
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && ContextCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.location_background_title)
                        .setMessage(R.string.location_background_text)
                        .setPositiveButton(R.string.location_background_go, (d, w) ->
                                backgroundLocation.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION))
                        .setNegativeButton(android.R.string.cancel, (d, w) -> setLocationEnabled(true))
                        .show();
                return;
            }
            setLocationEnabled(true);
        }

        private void setLocationEnabled(boolean enabled) {
            if (locationPref != null) locationPref.setChecked(enabled);
            if (!enabled) {
                Toast.makeText(requireContext(), R.string.location_denied, Toast.LENGTH_LONG).show();
            }
        }
    }
}
