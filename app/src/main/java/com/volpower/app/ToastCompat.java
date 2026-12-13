package com.volpower.app;

import android.content.Context;
import android.widget.Toast;

/** Tiny shim so MainActivity stays lazy about context plumbing. */
final class ToastCompat {
    private ToastCompat() { }
    static void show(Context c, String msg) {
        Toast.makeText(c.getApplicationContext(), msg, Toast.LENGTH_LONG).show();
    }
}