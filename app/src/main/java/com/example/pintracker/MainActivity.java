package com.example.pintracker;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(32,32,32,32);
        root.setGravity(Gravity.CENTER); root.setBackgroundColor(0xff182337);
        TextView info = new TextView(this);
        info.setText("PIN Tracker\n\nManually record tested 4-digit PINs. This app does not enter codes into other apps.\n\nGrant overlay permission, then start the floating panel.");
        info.setTextColor(-1); info.setTextSize(20); root.addView(info);
        Button permission = new Button(this); permission.setText("1. Allow overlay"); root.addView(permission);
        permission.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        Button start = new Button(this); start.setText("2. Start floating tracker"); root.addView(start);
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) { info.setText("Please grant overlay permission first."); return; }
            startService(new Intent(this, OverlayService.class));
            info.setText("Tracker opened. Press Home to switch apps.");
        });
        Button stop = new Button(this); stop.setText("Stop tracker"); root.addView(stop);
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        setContentView(root);
    }
}
