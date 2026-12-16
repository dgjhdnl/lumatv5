package com.example.tvdimmer;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/** Android starts this service again by itself after every reboot. */
public class DimService extends AccessibilityService
        implements SharedPreferences.OnSharedPreferenceChangeListener {

    private View overlay;
    private SharedPreferences prefs;

    @Override
    protected void onServiceConnected() {
        prefs = getSharedPreferences("dim", MODE_PRIVATE);
        prefs.registerOnSharedPreferenceChangeListener(this);
        if (overlay == null) {
            overlay = new View(this);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT);
            ((WindowManager) getSystemService(WINDOW_SERVICE)).addView(overlay, p);
        }
        apply();
    }

    private void apply() {
        int level = prefs.getBoolean("on", true) ? prefs.getInt("level", 40) : 0;
        overlay.setBackgroundColor(Color.argb(level * 255 / 100, 0, 0, 0));
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences s, String key) {
        apply();
    }

    @Override
    public void onDestroy() {
        if (overlay != null) {
            prefs.unregisterOnSharedPreferenceChangeListener(this);
            ((WindowManager) getSystemService(WINDOW_SERVICE)).removeView(overlay);
            overlay = null;
        }
        super.onDestroy();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
}
