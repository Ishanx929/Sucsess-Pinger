package com.ishansandeepa.zeropinger;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class CircuitBusView extends View {

    private final Paint tracePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint padPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean active = false;

    public CircuitBusView(Context context, AttributeSet attrs) {
        super(context, attrs);
        tracePaint.setStyle(Paint.Style.STROKE);
        tracePaint.setStrokeWidth(3f);
        padPaint.setStyle(Paint.Style.FILL);
    }

    public void setActive(boolean active) {
        this.active = active;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cy = h / 2f;

        int lineColor = active ? Color.parseColor("#FF5252") : Color.parseColor("#4A141E");
        int padColor = active ? Color.parseColor("#FF8A80") : Color.parseColor("#FF1744");

        tracePaint.setColor(lineColor);
        padPaint.setColor(padColor);

        canvas.drawLine(0, cy - 18f, w * 0.22f, cy - 18f, tracePaint);
        canvas.drawLine(w * 0.22f, cy - 18f, w * 0.30f, cy, tracePaint);
        canvas.drawLine(0, cy + 18f, w * 0.25f, cy + 18f, tracePaint);

        canvas.drawLine(w, cy - 18f, w * 0.78f, cy - 18f, tracePaint);
        canvas.drawLine(w * 0.78f, cy - 18f, w * 0.70f, cy, tracePaint);
        canvas.drawLine(w, cy + 18f, w * 0.75f, cy + 18f, tracePaint);

        canvas.drawCircle(w * 0.22f, cy - 18f, 6f, padPaint);
        canvas.drawCircle(w * 0.25f, cy + 18f, 5f, padPaint);
        canvas.drawCircle(w * 0.78f, cy - 18f, 6f, padPaint);
        canvas.drawCircle(w * 0.75f, cy + 18f, 5f, padPaint);
    }
}
