package com.axiom.automuaflo;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int red = Color.rgb(220, 35, 45);
    private final int dark = Color.rgb(22, 22, 26);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 42, 28, 28);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setBackgroundColor(dark);

        TextView title = new TextView(this);
        title.setText("AUTO MÚA FLO V1");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        page.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView sub = new TextView(this);
        sub.setText("MANUAL MODE • RED EDITION");
        sub.setTextColor(0xFFFF737B);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 12, 0, 28);
        page.addView(sub, new LinearLayout.LayoutParams(-1, -2));

        TextView note = new TextView(this);
        note.setText("Bảng nổi nhắc nhịp combo Florentino. Ứng dụng không đọc bộ nhớ, sửa dữ liệu Liên Quân hoặc tự gửi thao tác chạm. Bạn tự thực hiện từng bước trong game.");
        note.setTextColor(0xFFE0E0E0);
        note.setTextSize(16);
        page.addView(note, new LinearLayout.LayoutParams(-1, -2));

        Button grant = button("CẤP QUYỀN HIỂN THỊ TRÊN ỨNG DỤNG KHÁC");
        grant.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            }
        });
        page.addView(grant, params());

        Button launch = button("MỞ BẢNG NỔI");
        launch.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) { grant.performClick(); return; }
            startService(new Intent(this, FloatingPanelService.class));
            finish();
        });
        page.addView(launch, params());
        setContentView(page);
    }

    private LinearLayout.LayoutParams params() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 16;
        return p;
    }
    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));
        return b;
    }
}
