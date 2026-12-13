package com.volpower.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

/**
 * Volume Down -> Power Up.
 *
 * Normal apps may not open the system power dialog (the real power-key
 * permission is signature-level), but an enabled AccessibilityService can
 * perform GLOBAL_ACTION_POWER_DIALOG. With flagRequestFilterKeyEvents this
 * service also receives volume key events, so Volume Down becomes the trigger.
 *
 * Behaviour (mode stored in SharedPreferences by MainActivity):
 *  - "longpress" (default): press-and-hold for LONG_PRESS_MS opens the power
 *    menu. The very first step of the volume press still goes through so the
 *    user gets normal volume feedback, repeats are consumed while held, and a
 *    short press ends up as a plain volume-down.
 *  - "tap": volume-down is fully replaced — every press opens the power menu.
 */
public class VolumePowerAccessibilityService extends AccessibilityService {

    static final long LONG_PRESS_MS = 600;
        private static final String PREFS = "volpower";
        private static final String MODE_KEY = "mode";
        static final String KEY_SERVICE_CONNECTED = "service_connected";

        @Override
        protected void onServiceConnected() {
            super.onServiceConnected();
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putBoolean(KEY_SERVICE_CONNECTED, true).apply();
            android.util.Log.d("VolPower", "onServiceConnected");
        }

        @Override
        public boolean onUnbind(android.content.Intent intent) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putBoolean(KEY_SERVICE_CONNECTED, false).apply();
            return super.onUnbind(intent);
        }

        private long downTime = 0;
    private boolean fired = false;
    private boolean repeating = false;

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        android.util.Log.d("VolPower", "onKeyEvent " + event);
        if (event == null) return super.onKeyEvent(event);
        if (event.getKeyCode() != KeyEvent.KEYCODE_VOLUME_DOWN) return super.onKeyEvent(event);

        SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean tapMode = "tap".equals(prefs.getString(MODE_KEY, "longpress"));
        long now = System.currentTimeMillis();

        int action = event.getAction();
        if (action == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                downTime = now;
                fired = false;
                repeating = false;
            } else {
                repeating = true;
            }
            if (tapMode) {
                fire();
                return true;
            }
            if (now - downTime >= LONG_PRESS_MS) {
                fire();
                fired = true;
                return true; // consume repeats past the threshold
            }
            if (repeating) return true; // swallow auto-repeats: no runaway volume
            return false; // first step: let the system adjust volume
        }

        // ACTION_UP (and anything else)
        if (tapMode) return true;
        if (fired) {
            fired = false;
            return true;
        }
        if (now - downTime >= LONG_PRESS_MS) {
            fire();
            return true;
        }
        return false; // short press: keep normal volume-down behaviour
    }

    private void fire() {
            android.util.Log.d("VolPower", "fire: power dialog");
            performGlobalAction(GLOBAL_ACTION_POWER_DIALOG);
        }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }
}