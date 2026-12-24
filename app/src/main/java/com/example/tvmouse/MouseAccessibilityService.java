package com.example.tvmouse;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class MouseAccessibilityService extends AccessibilityService {
    private WindowManager windowManager;
    private PointerView pointer;
    private WindowManager.LayoutParams params;
    private float x = 300, y = 220;
    private boolean visible = true;
    private boolean centerDown = false;
    private long centerDownAt = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int speedIndex = 1;
    private final float[] speeds = {12f, 26f, 48f};
    private final String[] speedNames = {"کند", "معمولی", "سریع"};

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        AccessibilityServiceInfo info = getServiceInfo();
        info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        setServiceInfo(info);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        pointer = new PointerView(this);
        updatePosition();
        if (visible) windowManager.addView(pointer, params);
        Toast.makeText(this, "TV Mouse فعال شد؛ سرعت: معمولی", Toast.LENGTH_SHORT).show();
    }

    @Override protected boolean onKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (code == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && visible) setVisible(false);
            return false; // Back همچنان به خود تلویزیون می‌رسد
        }

        // کلید Menu سرعت را بین سه حالت عوض می‌کند.
        if (code == KeyEvent.KEYCODE_MENU && event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            speedIndex = (speedIndex + 1) % speeds.length;
            Toast.makeText(this, "سرعت موس: " + speedNames[speedIndex], Toast.LENGTH_SHORT).show();
            return true;
        }

        if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (!centerDown) {
                    centerDown = true;
                    centerDownAt = System.currentTimeMillis();
                }
                return true;
            } else if (event.getAction() == KeyEvent.ACTION_UP) {
                if (centerDown) {
                    long held = System.currentTimeMillis() - centerDownAt;
                    centerDown = false;
                    if (visible) {
                        if (held < 600) tapAtPointer();
                        else longPressAtPointer(); // شبیه‌سازی لمس طولانی؛ کلیک راست واقعی تضمین نیست
                    }
                }
                return true;
            }
        }

        if (event.getAction() == KeyEvent.ACTION_DOWN &&
            (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN ||
             code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT)) {
            if (!visible) setVisible(true);
            float amount = speeds[speedIndex] * (event.getRepeatCount() > 0 ? 1.7f : 1f);
            switch (code) {
                case KeyEvent.KEYCODE_DPAD_UP: y -= amount; break;
                case KeyEvent.KEYCODE_DPAD_DOWN: y += amount; break;
                case KeyEvent.KEYCODE_DPAD_LEFT: x -= amount; break;
                case KeyEvent.KEYCODE_DPAD_RIGHT: x += amount; break;
            }
            clampPosition();
            updatePosition();
            return true;
        }
        return false;
    }

    private void tapAtPointer() { dispatchPointerGesture(90); }
    private void longPressAtPointer() { dispatchPointerGesture(750); }

    private void dispatchPointerGesture(long durationMs) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, durationMs)).build();
        dispatchGesture(gesture, null, null);
    }

    private void setVisible(boolean show) {
        if (pointer == null || windowManager == null || show == visible) return;
        visible = show;
        if (show) {
            try { windowManager.addView(pointer, params); } catch (Exception ignored) {}
        } else {
            try { windowManager.removeView(pointer); } catch (Exception ignored) {}
        }
    }

    private void clampPosition() {
        int w = getResources().getDisplayMetrics().widthPixels;
        int h = getResources().getDisplayMetrics().heightPixels;
        x = Math.max(8, Math.min(w - 8, x));
        y = Math.max(8, Math.min(h - 8, y));
    }

    private void updatePosition() {
        if (pointer == null || params == null || windowManager == null) return;
        params.x = (int)x;
        params.y = (int)y;
        try { windowManager.updateViewLayout(pointer, params); } catch (Exception ignored) {}
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() {
        if (pointer != null && windowManager != null) {
            try { windowManager.removeView(pointer); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }
}
