package org.kost.android.sensorsweblogger;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    TextView txtView;
    ScrollView scroller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        EdgeToEdgeUtil.setup(this);

        txtView = findViewById(R.id.txtDisplay);
        scroller = findViewById(R.id.scrollView);
        EdgeToEdgeUtil.padContent(scroller);

        // Keep textview scrolled down
        txtView.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                scrollToBottom();
            }
        });

        if (savedInstanceState != null) {
            txtView.setText(savedInstanceState.getString("txtView"));
        } else {
            txtView.setText("Initializing...\n");
            new HandleSensors(getApplicationContext(), txtView);
            showStatus();
        }
    }

    private void showStatus() {
        txtView.append("Logging to " + Prefs.url(this) + "\n");
        txtView.append("Location: " + (Prefs.includeLocation(this) ? "included" : "not included") + "\n");
        String last = Prefs.get(this).getString(Prefs.KEY_LAST_STATUS, null);
        if (last != null) txtView.append("Last run " + last + "\n");
        txtView.append("Change if URL is not good and start service!\n");
    }

    private void scrollToBottom() {
        scroller.post(() -> scroller.smoothScrollTo(0, txtView.getBottom()));
    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {
        savedInstanceState.putString("txtView", txtView.getText().toString());

        // Always call the superclass so it can save the view hierarchy state
        super.onSaveInstanceState(savedInstanceState);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.action_startservice) {
            txtView.append("Starting service (every " + Prefs.intervalMinutes(this) + " minutes)\n");
            HandleSensors.start(this);
            return true;
        }
        if (id == R.id.action_stopservice) {
            txtView.append("Stopping service\n");
            HandleSensors.stop(this);
            return true;
        }
        if (id == R.id.action_dispsensors) {
            new HandleSensors(getApplicationContext(), txtView);
            showStatus();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
