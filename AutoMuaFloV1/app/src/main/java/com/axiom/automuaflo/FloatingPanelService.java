package com.axiom.automuaflo;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingPanelService extends Service {
    private WindowManager wm;
    private LinearLayout panel;
    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onCreate() {
        super.onCreate();
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(12, 8, 12, 8);
        panel.setBackgroundColor(0xEE650000);

        TextView title = new TextView(this);
        title.setText("AUTO FLO • ONE SHOT");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(13);
        panel.addView(title);

        Button start = new Button(this);
        start.setText("START");
        start.setOnClickListener(v -> {
            String steps = getSharedPreferences("macro", MODE_PRIVATE).getString("steps", "");
            if (!MacroAccessibilityService.isReady()) {
                toast("Hãy bật dịch vụ Auto Múa Flo trong cài đặt Trợ năng");
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return;
            }
            if (!MacroAccessibilityService.startMacro(steps))
                toast("Không thể chạy. Kiểm tra cấu hình hoặc macro đang chạy.");
            else toast("Đã bắt đầu — chạy một lần rồi tự dừng");
        });
        panel.addView(start);

        Button stop = new Button(this);
        stop.setText("STOP");
        stop.setOnClickListener(v -> {
            MacroAccessibilityService.stopCurrent();
            toast("Đã gửi lệnh dừng");
        });
        panel.addView(stop);

        Button close = new Button(this);
        close.setText("ĐÓNG BẢNG");
        close.setOnClickListener(v -> stopSelf());
        panel.addView(close);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.x = 18; lp.y = 120;
        wm.addView(panel, lp);
    }
    @Override public void onDestroy() {
        MacroAccessibilityService.stopCurrent();
        if (wm != null && panel != null) try { wm.removeView(panel); } catch (Exception ignored) {}
        super.onDestroy();
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}