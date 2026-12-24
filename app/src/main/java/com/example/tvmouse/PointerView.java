package com.example.tvmouse;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

public class PointerView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    public PointerView(Context context) { super(context); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float d = getResources().getDisplayMetrics().density;
        Path p = new Path();
        p.moveTo(1*d, 1*d);
        p.lineTo(1*d, 22*d);
        p.lineTo(7*d, 16*d);
        p.lineTo(10*d, 23*d);
        p.lineTo(14*d, 21*d);
        p.lineTo(11*d, 14*d);
        p.lineTo(20*d, 14*d);
        p.close();
        paint.setColor(0xFFFFFFFF); paint.setStyle(Paint.Style.FILL); c.drawPath(p, paint);
        paint.setColor(0xFF111827); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1.3f*d); c.drawPath(p, paint);
    }
    @Override protected void onMeasure(int w, int h) {
        float d = getResources().getDisplayMetrics().density;
        setMeasuredDimension((int)(24*d), (int)(24*d));
    }
}
