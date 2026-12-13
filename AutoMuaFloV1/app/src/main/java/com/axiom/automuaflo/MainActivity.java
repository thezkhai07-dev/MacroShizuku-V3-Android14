package com.axiom.automuaflo;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText stepsInput;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF650000);
        getWindow().setNavigationBarColor(0xFF260000);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(20), dp(18), dp(20));
        page.setBackgroundColor(0xFF171313);

        TextView title = new TextView(this);
        title.setText("AUTO MÚA FLO V1");
        title.setTextColor(0xFFFF4545);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(16));
        page.addView(title);

        TextView info = new TextView(this);
        info.setText("Macro tọa độ tổng quát • Chạy đúng 1 lần khi bấm START.\\nMỗi dòng: X,Y,độ_trễ_ms. Tọa độ tính bằng pixel từ góc trên bên trái màn hình.");
        info.setTextColor(0xFFE7DADA);
        info.setTextSize(14);
        page.addView(info);

        stepsInput = new EditText(this);
        stepsInput.setTextColor(0xFFFFFFFF);
        stepsInput.setHintTextColor(0xFFBBAAAA);
        stepsInput.setHint("Ví dụ:\\n900,700,250\\n1050,820,400");
        stepsInput.setGravity(Gravity.TOP | Gravity.START);
        stepsInput.setMinLines(7);
        stepsInput.setText("900,700,250\\n1050,820,400\\n900,700,350");
        stepsInput.setBackgroundColor(0xFF302424);
        stepsInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(-1, 0, 1);
        editParams.topMargin = dp(14);
        editParams.bottomMargin = dp(12);
        page.addView(stepsInput, editParams);

        addButton(page, "LƯU CẤU HÌNH", v -> saveSteps());
        addButton(page, "CẤP QUYỀN HIỂN THỊ TRÊN ỨNG DỤNG KHÁC", v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            } else toast("Đã có quyền hiển thị nổi");
        });
        addButton(page, "BẬT DỊCH VỤ TRỢ NĂNG", v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        addButton(page, "MỞ BẢNG NỔI START / STOP", v -> {
            if (!saveSteps()) return;
            if (!Settings.canDrawOverlays(this)) {
                toast("Hãy cấp quyền hiển thị nổi trước");
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                return;
            }
            startService(new Intent(this, FloatingPanelService.class));
        });

        TextView note = new TextView(this);
        note.setText("Lưu ý: Bạn phải tự xác định tọa độ trên màn hình. Android có thể không gửi được thao tác trong một số game/thiết bị. Macro có thể vi phạm điều khoản trò chơi và ảnh hưởng tài khoản.");
        note.setTextColor(0xFFFFB8B8);
        note.setTextSize(12);
        note.setPadding(0, dp(12), 0, 0);
        page.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
        String saved = getSharedPreferences("macro", MODE_PRIVATE).getString("steps", null);
        if (saved != null) stepsInput.setText(saved);
    }

    private boolean saveSteps() {
        String value = stepsInput.getText().toString().trim();
        if (!valid(value)) {
            toast("Sai định dạng. Mỗi dòng phải là X,Y,độ_trễ_ms (độ trễ 50–5000).");
            return false;
        }
        getSharedPreferences("macro", MODE_PRIVATE).edit().putString("steps", value).apply();
        toast("Đã lưu " + value.split("\\n").length + " thao tác");
        return true;
    }
    private boolean valid(String value) {
        if (value.isEmpty()) return false;
        String[] lines = value.split("\\n");
        if (lines.length > 30) return false;
        for (String line : lines) {
            String[] p = line.trim().split(",");
            if (p.length != 3) return false;
            try {
                int x = Integer.parseInt(p[0].trim());
                int y = Integer.parseInt(p[1].trim());
                int delay = Integer.parseInt(p[2].trim());
                if (x < 0 || y < 0 || delay < 50 || delay > 5000) return false;
            } catch (Exception e) { return false; }
        }
        return true;
    }
    private void addButton(LinearLayout parent, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF9D1010));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(5);
        parent.addView(b, lp);
        b.setOnClickListener(action);
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}