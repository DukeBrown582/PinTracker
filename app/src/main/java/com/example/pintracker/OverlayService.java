package com.example.pintracker;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.HashSet;
import java.util.Set;

public class OverlayService extends Service {
    private WindowManager wm;
    private LinearLayout panel;
    private TextView status;
    private EditText pin;
    private SharedPreferences prefs;
    private Set<String> tested;
    private String found;

    @Override public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("tracker", MODE_PRIVATE);
        tested = new HashSet<>(prefs.getStringSet("tested", new HashSet<String>()));
        found = prefs.getString("found", "");
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18,14,18,14); panel.setBackgroundColor(0xee162238);
        TextView title = new TextView(this); title.setText("PIN Tracker (manual)"); title.setTextColor(-1); title.setTextSize(18); panel.addView(title);
        status = new TextView(this); status.setTextColor(-1); status.setTextSize(15); panel.addView(status);
        pin = new EditText(this); pin.setSingleLine(true); pin.setHint("Enter 4 digits");
        pin.setTextColor(-1); pin.setHintTextColor(0xffbbbbbb);
        pin.setInputType(2); pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        panel.addView(pin);
        Button check = button("Check status"); panel.addView(check);
        check.setOnClickListener(v -> {
            String s = pin.getText().toString();
            if (!valid(s)) { status.setText("Enter exactly four digits."); return; }
            status.setText(tested.contains(s) ? s + " already marked tested." : s + " not yet marked tested.");
        });
        Button mark = button("Mark manually tested"); panel.addView(mark);
        mark.setOnClickListener(v -> {
            String s = pin.getText().toString();
            if (!valid(s)) { status.setText("Enter exactly four digits."); return; }
            tested.add(s); save(); refresh();
        });
        Button success = button("Mark found"); panel.addView(success);
        success.setOnClickListener(v -> {
            String s = pin.getText().toString();
            if (!valid(s)) { status.setText("Enter exactly four digits."); return; }
            found = s; save(); refresh();
        });
        Button close = button("Close overlay"); panel.addView(close);
        close.setOnClickListener(v -> stopSelf());
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(340, WindowManager.LayoutParams.WRAP_CONTENT, type,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = 12; p.y = 60;
        wm.addView(panel, p); refresh();
    }
    private Button button(String label) { Button b = new Button(this); b.setText(label); b.setAllCaps(false); return b; }
    private boolean valid(String s) { return s.matches("[0-9]{4}"); }
    private void save() { prefs.edit().putStringSet("tested", new HashSet<>(tested)).putString("found", found).apply(); }
    private void refresh() { status.setText("Manually recorded: " + tested.size() + " / 10000" + (found.isEmpty() ? "" : "\nFound: " + found)); }
    @Override public void onDestroy() { if (panel != null) wm.removeView(panel); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
