package com.axiom.automuaflo;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class MacroAccessibilityService extends AccessibilityService {
    private static MacroAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running = false;
    private int runToken = 0;

    @Override protected void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() { stopMacro(); }
    @Override public void onDestroy() {
        stopMacro();
        if (instance == this) instance = null;
        super.onDestroy();
    }
    public static boolean isReady() { return instance != null; }
    public static boolean startMacro(String raw) {
        if (instance == null || raw == null) return false;
        return instance.begin(raw);
    }
    public static void stopCurrent() { if (instance != null) instance.stopMacro(); }

    private boolean begin(String raw) {
        if (running || raw.trim().isEmpty()) return false;
        String[] lines = raw.trim().split("\\n");
        if (lines.length > 30) return false;
        int[][] steps = new int[lines.length][3];
        try {
            for (int i = 0; i < lines.length; i++) {
                String[] p = lines[i].trim().split(",");
                if (p.length != 3) return false;
                steps[i][0] = Integer.parseInt(p[0].trim());
                steps[i][1] = Integer.parseInt(p[1].trim());
                steps[i][2] = Integer.parseInt(p[2].trim());
                if (steps[i][0] < 0 || steps[i][1] < 0 || steps[i][2] < 50 || steps[i][2] > 5000) return false;
            }
        } catch (Exception e) { return false; }
        running = true;
        int token = ++runToken;
        perform(steps, 0, token);
        return true;
    }
    private void perform(int[][] steps, int index, int token) {
        if (!running || token != runToken) return;
        if (index >= steps.length) {
            running = false;
            Toast.makeText(this, "Đã chạy xong một lần", Toast.LENGTH_SHORT).show();
            return;
        }
        Path path = new Path();
        path.moveTo(steps[index][0], steps[index][1]);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, 45)).build();
        boolean accepted = dispatchGesture(gesture, new GestureResultCallback() {
            @Override public void onCompleted(GestureDescription g) {
                if (running && token == runToken)
                    handler.postDelayed(() -> perform(steps, index + 1, token), steps[index][2]);
            }
            @Override public void onCancelled(GestureDescription g) {
                if (token == runToken) running = false;
            }
        }, handler);
        if (!accepted) running = false;
    }
    private void stopMacro() {
        running = false;
        runToken++;
        handler.removeCallbacksAndMessages(null);
    }
}