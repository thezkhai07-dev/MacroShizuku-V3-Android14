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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_SCREENSHOT = 42;
    private EditText stepsInput;
    private ImageView screenshotView;
    private TextView analysisStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF650000);
        getWindow().setNavigationBarColor(0xFF260000);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(22));
        page.setBackgroundColor(0xFF171313);

        TextView title = text("AUTO MÚA FLO V2", 25, 0xFFFF4545, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title, params(-1, -2, 0, 0, 0, 14));

        TextView intro = text("AI COACH • BẢN THỬ NGHIỆM MIỄN PHÍ", 13, 0xFFFFC4C4, true);
        intro.setGravity(Gravity.CENTER);
        page.addView(intro, params(-1, -2, 0, 0, 0, 12));

        TextView explain = text("Nạp ảnh chụp trận đấu để chuẩn bị phân tích giao diện. Bản này đã có bộ nạp ảnh và hướng dẫn combo; mô hình nhận diện riêng Florentino chưa được tích hợp nên không tự nhận nhầm vị trí hoa hoặc tướng.", 14, 0xFFE7DADA, false);
        page.addView(explain, params(-1, -2, 0, 0, 0, 10));

        addButton(page, "CHỌN ẢNH CHỤP MÀN HÌNH TRẬN ĐẤU", v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("image/*");
            startActivityForResult(pick, PICK_SCREENSHOT);
        });

        screenshotView = new ImageView(this);
        screenshotView.setAdjustViewBounds(true);
        screenshotView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        screenshotView.setBackgroundColor(0xFF302424);
        page.addView(screenshotView, params(-1, dp(220), 0, 10, 0, 6));

        analysisStatus = text("Chưa có ảnh. Hãy chọn ảnh khi đang chơi Florentino.", 13, 0xFFFFD0A0, false);
        page.addView(analysisStatus, params(-1, -2, 0, 0, 0, 14));

        TextView comboTitle = text("SỔ TAY COMBO FLO", 18, 0xFFFF6666, true);
        page.addView(comboTitle, params(-1, -2, 0, 4, 0, 6));
        TextView combo = text(
            "• Mở giao tranh: dùng chiêu 1 trúng mục tiêu để tạo hoa.\n" +
            "• Nhặt hoa: di chuyển qua hoa để hồi chiêu 2.\n" +
            "• Liên hoàn: đánh thường xen kẽ chiêu 2 và nhặt hoa.\n" +
            "• Giữ chiêu cuối cho thời điểm có thể áp sát và duy trì chuỗi lướt.\n\n" +
            "Đây là hướng dẫn luyện tập tổng quát, không phải combo tự động theo thời gian thực.",
            14, 0xFFE7DADA, false);
        page.addView(combo, params(-1, -2, 0, 0, 0, 14));

        TextView macroTitle = text("MACRO TỌA ĐỘ (TÙY CHỌN)", 17, 0xFFFF6666, true);
        page.addView(macroTitle, params(-1, -2, 0, 4, 0, 6));
        TextView macroInfo = text("Mỗi dòng: X,Y,độ_trễ_ms. Tọa độ do bạn tự nhập; macro không được AI điều khiển.", 13, 0xFFE7DADA, false);
        page.addView(macroInfo);

        stepsInput = new EditText(this);
        stepsInput.setTextColor(0xFFFFFFFF);
        stepsInput.setHintTextColor(0xFFBBAAAA);
        stepsInput.setHint("900,700,250\n1050,820,400");
        stepsInput.setGravity(Gravity.TOP | Gravity.START);
        stepsInput.setMinLines(4);
        stepsInput.setText("900,700,250\n1050,820,400\n900,700,350");
        stepsInput.setBackgroundColor(0xFF302424);
        stepsInput.setPadding(dp(12), dp(12), dp(12), dp(12));
        page.addView(stepsInput, params(-1, -2, 0, 8, 0, 8));

        addButton(page, "LƯU CẤU HÌNH MACRO", v -> saveSteps());
        addButton(page, "CẤP QUYỀN HIỂN THỊ NỔI", v -> {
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

        TextView disclaimer = text("Giới hạn: hiện chưa có model thị giác máy tính được huấn luyện cho Flo. Ứng dụng không đọc bộ nhớ game, không nhìn xuyên Fog of War và không tự xác định vị trí địch bị che. Macro tự động có thể vi phạm điều khoản game và ảnh hưởng tài khoản.", 12, 0xFFFFB8B8, false);
        page.addView(disclaimer, params(-1, -2, 0, 14, 0, 0));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);

        String saved = getSharedPreferences("macro", MODE_PRIVATE).getString("steps", null);
        if (saved != null) stepsInput.setText(saved);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_SCREENSHOT && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) { }
            screenshotView.setImageURI(uri);
            analysisStatus.setText("Đã nạp ảnh thành công. Bản V2 hiện mới xem ảnh; chưa có model nhận diện hoa/tướng.");
        }
    }

    private boolean saveSteps() {
        String value = stepsInput.getText().toString().trim();
        if (!valid(value)) {
            toast("Sai định dạng. Mỗi dòng X,Y,độ_trễ_ms; độ trễ 50–5000.");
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

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, 1);
        return t;
    }

    private LinearLayout.LayoutParams params(int width, int height, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height);
        p.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return p;
    }

    private void addButton(LinearLayout parent, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF9D1010));
        parent.addView(b, params(-1, -2, 0, 4, 0, 4));
        b.setOnClickListener(action);
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}