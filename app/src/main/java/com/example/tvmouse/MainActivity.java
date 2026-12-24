package com.example.tvmouse;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 24, 32, 24);
        root.setGravity(Gravity.CENTER);
        TextView title = new TextView(this);
        title.setText("TV Mouse\n\nجهت‌ها: حرکت نشانگر\nOK: کلیک\nنگه‌داشتن OK: خاموش/روشن کردن نشانگر\nBack: خروج از حالت موس");
        title.setTextSize(20);
        root.addView(title);
        Button settings = new Button(this);
        settings.setText("فعال‌سازی سرویس دسترس‌پذیری");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(settings);
        Button help = new Button(this);
        help.setText("راهنمای کنترل");
        help.setOnClickListener(v -> title.setText("ابتدا سرویس TV Mouse را در فهرست Accessibility روشن کن. سپس به صفحه اصلی برگرد.\n\nچهار جهت: حرکت نشانگر؛ OK: کلیک؛ نگه‌داشتن OK: نمایش/پنهان‌کردن نشانگر؛ Back: خروج از حالت موس."));
        root.addView(help);
        setContentView(root);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) return super.onKeyDown(keyCode, event);
        return super.onKeyDown(keyCode, event);
    }
}
