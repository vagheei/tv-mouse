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
    private boolean backDown = false;
    private boolean backLongTriggered = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int speedIndex = 1;
    // Normal speed is approximately 3x the previous build's normal speed.
    private final float[] speeds = {42f, 78f, 120f};
    private final String[] speedNames = {"کند", "معمولی", "سریع"};

    private final Runnable exitOnLongBack = () -> {
        if (backDown) {
            backLongTriggered = true;
            Toast.makeText(this, "سرویس موس متوقف شد", Toast.LENGTH_SHORT).show();
            disableSelf();
        }
    };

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
        Toast.makeText(this, "TV Mouse فعال شد", Toast.LENGTH_SHORT).show();
    }

    // Sony TV remote scan codes observed with `adb shell getevent -lt`.
    // Android may expose the MSC_SCAN value as the low 16-bit scan code.
    private boolean isScan(KeyEvent e, int scan) {
        int s = e.getScanCode();
        return s == scan || (s & 0xffff) == scan || s == (0x0c0000 | scan);
    }
    private boolean isUp(KeyEvent e)    { return e.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP || isScan(e, 0x0042); }
    private boolean isDown(KeyEvent e)  { return e.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN || isScan(e, 0x0043); }
    private boolean isLeft(KeyEvent e)  { return e.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT || isScan(e, 0x0044); }
    private boolean isRight(KeyEvent e) { return e.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT || isScan(e, 0x0045); }
    private boolean isOk(KeyEvent e) {
        return e.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER ||
               e.getKeyCode() == KeyEvent.KEYCODE_ENTER || e.getKeyCode() ==KeyEvent.KEYCODE_BUTTON_SELECT || isScan(e, 0x0041);
    }
    private boolean isBack(KeyEvent e) { return e.getKeyCode() == KeyEvent.KEYCODE_BACK || isScan(e, 0x0224); }
    private boolean isMenu(KeyEvent e) { return e.getKeyCode() == KeyEvent.KEYCODE_MENU || e.getKeyCode() == 0x021f || isScan(e, 0x051f); }

    @Override protected boolean onKeyEvent(KeyEvent event) {
        int action = event.getAction();

        if (isBack(event)) {
            if (action == KeyEvent.ACTION_DOWN) {
                if (!backDown) {
                    backDown = true;
                    backLongTriggered = false;
                    handler.postDelayed(exitOnLongBack, 2000);
                }
                return true;
            }
            if (action == KeyEvent.ACTION_UP) {
                backDown = false;
                handler.removeCallbacks(exitOnLongBack);
                if (backLongTriggered) return true;
                return false; // short Back continues to Android/foreground app
            }
            return true;
        }

        if (isMenu(event) && action == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            speedIndex = (speedIndex + 1) % speeds.length;
            Toast.makeText(this, "سرعت موس: " + speedNames[speedIndex], Toast.LENGTH_SHORT).show();
            return true;
        }

        if (isOk(event)) {
            if (action == KeyEvent.ACTION_DOWN) {
                if (!centerDown) centerDown = true;
                return true;
            } else if (action == KeyEvent.ACTION_UP) {
                if (centerDown) {
                    centerDown = false;
                    if (visible) tapAtPointer();
                }
                return true;
            }
        }

        if (action == KeyEvent.ACTION_DOWN && (isUp(event) || isDown(event) || isLeft(event) || isRight(event))) {
            if (!visible) setVisible(true);
            float amount = speeds[speedIndex] * (event.getRepeatCount() > 0 ? 1.35f : 1f);
            if (isUp(event)) y -= amount;
            else if (isDown(event)) y += amount;
            else if (isLeft(event)) x -= amount;
            else if (isRight(event)) x += amount;
            clampPosition();
            updatePosition();
            return true;
        }
        return false;
    }

    private void tapAtPointer() {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, 80)).build();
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
        backDown = false;
        handler.removeCallbacks(exitOnLongBack);
        if (pointer != null && windowManager != null) {
            try { windowManager.removeView(pointer); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }
}
