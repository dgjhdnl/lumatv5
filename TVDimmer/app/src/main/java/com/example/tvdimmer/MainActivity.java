package com.example.tvdimmer;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("dim", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        status = new TextView(this);
        status.setTextSize(26);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        add(root, "Darker  (+5)", () -> change(5));
        add(root, "Brighter  (-5)", () -> change(-5));
        add(root, "On / Off", () -> {
            prefs.edit().putBoolean("on", !prefs.getBoolean("on", true)).apply();
            show();
        });
        add(root, "Enable service (one time)", () -> {
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "Open Settings > Accessibility, or use ADB",
                        Toast.LENGTH_LONG).show();
            }
        });
        setContentView(root);
    }

    private void add(LinearLayout root, String text, Runnable action) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setOnClickListener(v -> action.run());
        root.addView(btn, new LinearLayout.LayoutParams(600, -2));
    }

    private void change(int step) {
        // Max 90 so the screen never goes fully black
        int level = Math.max(0, Math.min(90, prefs.getInt("level", 40) + step));
        prefs.edit().putInt("level", level).putBoolean("on", true).apply();
        show();
    }

    private void show() {
        status.setText("Dim level: " + prefs.getInt("level", 40) + "%  ("
                + (prefs.getBoolean("on", true) ? "ON" : "OFF") + ")");
    }

    @Override
    protected void onResume() {
        super.onResume();
        show();
    }
}
