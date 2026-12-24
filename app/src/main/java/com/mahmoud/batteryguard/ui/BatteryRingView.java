package com.mahmoud.batteryguard.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.mahmoud.batteryguard.R;

public class BatteryRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private static final int START_ANGLE = 135;
    private static final int SWEEP = 270;

    private float fraction = 0f;
    private int percent = -1;
    private String caption = "";
    private boolean charging = false;

    public BatteryRingView(Context c) {
        this(c, null);
    }

    public BatteryRingView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    public BatteryRingView(Context c, AttributeSet a, int style) {
        super(c, a, style);
        init();
    }

    private void init() {
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(ContextCompat.getColor(getContext(), R.color.line));

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(ContextCompat.getColor(getContext(), R.color.brand_green));

        valuePaint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setColor(ContextCompat.getColor(getContext(), R.color.ink));

        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setColor(ContextCompat.getColor(getContext(), R.color.ink_muted));
        labelPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    public void setValue(int percent, boolean charging, String caption) {
        this.percent = percent;
        this.charging = charging;
        this.caption = caption == null ? "" : caption;
        int color;
        if (percent <= 15) {
            color = R.color.danger;
        } else if (percent <= 35) {
            color = R.color.warn;
        } else {
            color = R.color.brand_green;
        }
        arcPaint.setColor(ContextCompat.getColor(getContext(), color));
        float target = Math.max(0f, Math.min(1f, percent / 100f));
        ValueAnimator animator = ValueAnimator.ofFloat(fraction, target);
        animator.setDuration(650);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                fraction = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float size = Math.min(w, h);
        float stroke = size * 0.085f;

        trackPaint.setStrokeWidth(stroke);
        arcPaint.setStrokeWidth(stroke);

        float pad = stroke / 2f + size * 0.03f;
        oval.set(pad, pad, w - pad, h - pad);
        canvas.drawArc(oval, START_ANGLE, SWEEP, false, trackPaint);
        if (fraction > 0.001f) {
            canvas.drawArc(oval, START_ANGLE, SWEEP * fraction, false, arcPaint);
        }

        valuePaint.setTextSize(size * 0.26f);
        String text = percent < 0 ? "—" : String.valueOf(percent);
        float cx = w / 2f;
        float cy = h / 2f + valuePaint.getTextSize() * 0.22f;
        canvas.drawText(text, cx, cy, valuePaint);

        labelPaint.setTextSize(size * 0.10f);
        canvas.drawText("%", cx, cy + labelPaint.getTextSize() * 0.95f, labelPaint);

        if (caption.length() > 0) {
            labelPaint.setTextSize(size * 0.072f);
            canvas.drawText(caption, cx, h * 0.30f, labelPaint);
        }

        if (charging) {
            labelPaint.setTextSize(size * 0.075f);
            canvas.drawText("⚡", cx, h * 0.78f, labelPaint);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int w = getMeasuredWidth();
        int h = getMeasuredHeight();
        int size = Math.min(w, h);
        setMeasuredDimension(size, size);
    }
}
