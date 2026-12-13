package com.axiom.automuaflo;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FloatingPanelService extends Service {
    private WindowManager manager;
    private View panel;
    private TextView cue;
    private int index = 0;
    private final String[] steps = {
        "1 / 4 • CHỌN HOA",
        "2 / 4 • ĐÁNH THƯỜNG",
        "3 / 4 • LƯỚT ĐẾN HOA",
        "4 / 4 • LẶP NHỊP / QUAN SÁT"
    };

    @Override public void onCreate() {
        super.onCreate();
        manager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createPanel();
    }

    private void createPanel() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(14, 10, 14, 12);
        root.setBackgroundColor(0xEE17171B);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = new TextView(this);
        label.setText("FLO • MANUAL");
        label.setTextColor(Color.WHITE);
        label.setTextSize(14);
        label.setTypeface(null, Typeface.BOLD);
        header.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        Button close = makeButton("×");
        close.setOnClickListener(v -> stopSelf());
        header.addView(close);
        root.addView(header);

        cue = new TextView(this);
        cue.setText(steps[index]);
        cue.setTextColor(0xFFFF6972);
        cue.setTextSize(15);
        cue.setTypeface(null, Typeface.BOLD);
        cue.setPadding(4, 12, 4, 12);
        root.addView(cue);

        Button next = makeButton("BƯỚC TIẾP");
        next.setOnClickListener(v -> { index = (index + 1) % steps.length; cue.setText(steps[index]); });
        root.addView(next);

        Button reset = makeButton("ĐẶT LẠI CHUỖI");
        reset.setOnClickListener(v -> { index = 0; cue.setText(steps[index]); });
        root.addView(reset);

        TextView hint = new TextView(this);
        hint.setText("Chỉ nhắc thao tác — bạn tự chạm trong game.");
        hint.setTextColor(0xFFBBBBBB);
        hint.setTextSize(10);
        hint.setPadding(4, 8, 4, 0);
        root.addView(hint);

        root.setOnTouchListener(new View.OnTouchListener() {
            int downX, downY, initialX, initialY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                WindowManager.LayoutParams lp = (WindowManager.LayoutParams) panel.getLayoutParams();
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = (int)e.getRawX(); downY = (int)e.getRawY();
                    initialX = lp.x; initialY = lp.y; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    lp.x = initialX + (int)e.getRawX() - downX;
                    lp.y = initialY + (int)e.getRawY() - downY;
                    manager.updateViewLayout(panel, lp); return true;
                }
                return true;
            }
        });

        panel = root;
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(230, -2, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.x = 24; lp.y = 180;
        manager.addView(panel, lp);
    }

    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(11);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFD92332));
        return b;
    }

    @Override public void onDestroy() {
        if (panel != null && panel.isAttachedToWindow()) manager.removeView(panel);
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
