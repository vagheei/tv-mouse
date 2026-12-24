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
        p.moveTo(2*d, 2*d);
        p.lineTo(2*d,  thirty(d));
        p.lineTo(10*d, 23*d);
        p.lineTo(14*d, 33*d);
        p.lineTo(19*d, 31*d);
        p.lineTo(15*d, 21*d);
        p.lineTo(27*d, 21*d);
        p.close();
        paint.setColor(0xFFFFFFFF); paint.setStyle(Paint.Style.FILL); c.drawPath(p, paint);
        paint.setColor(0xFF111827); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2*d); c.drawPath(p, paint);
    }
    private float thirty(float d) { return 30*d; }\n    @Override protected void onMeasure(int w, int h) { setMeasuredDimension((int)(32*getResources().getDisplayMetrics().density), (int)(38*getResources().getDisplayMetrics().density)); }
}
