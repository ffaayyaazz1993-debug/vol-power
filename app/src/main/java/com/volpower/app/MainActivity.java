package com.volpower.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.app.Activity;

public class MainActivity extends Activity {

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.status_text);

        Button enableBtn = findViewById(R.id.enable_button);
        enableBtn.setOnClickListener(v -> {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            ToastCompat.show(this, "Enable 'Volume Power' in the services list");
        });

        RadioGroup modeGroup = findViewById(R.id.mode_group);
        // Restore the saved mode WITHOUT notifying the listener (which would
        // immediately rewrite the same value back).
        String savedMode = getSharedPreferences("volpower", Context.MODE_PRIVATE)
                .getString("mode", "longpress");
        modeGroup.setOnCheckedChangeListener(null);
        modeGroup.check("tap".equals(savedMode) ? R.id.mode_tap : R.id.mode_longpress);
        modeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String mode = checkedId == R.id.mode_tap ? "tap" : "longpress";
            getSharedPreferences("volpower", Context.MODE_PRIVATE).edit()
                    .putString("mode", mode).apply();
        });

        refreshStatus();
    }

    private void refreshStatus() {
        boolean on = isServiceEnabled();
        statusText.setText(on
                ? "Service is ON — hold Volume Down to open the power menu."
                : "Service is OFF — enable it to make Volume Down act as Power Up.");
        statusText.setTextColor(on ? 0xFF2E7D32 : 0xFFC62828);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private boolean isServiceEnabled() {
        // Android 12+ hides the enabled-services list from regular apps, so the
        // service itself drops a flag in shared prefs (same uid) on connect.
        return getSharedPreferences("volpower", Context.MODE_PRIVATE)
                .getBoolean(VolumePowerAccessibilityService.KEY_SERVICE_CONNECTED, false);
    }
}