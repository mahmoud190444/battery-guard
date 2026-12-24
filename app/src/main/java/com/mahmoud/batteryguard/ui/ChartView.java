package com.mahmoud.batteryguard.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.mahmoud.batteryguard.R;
import com.mahmoud.batteryguard.data.Sample;

import java.util.ArrayList;
import java.util.List;

public class ChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<Sample> data = new ArrayList<>();
    private boolean tempMode = false;

    public ChartView(Context c) {
        this(c, null);
    }

    public ChartView(Context c, AttributeSet a) {
        super(c, a);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(ContextCompat.getColor(c, R.color.line));
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(dp(2.2f));
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setColor(ContextCompat.getColor(c, R.color.brand_green));
        fillPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextSize(dp(10));
        textPaint.setColor(ContextCompat.getColor(c, R.color.ink_muted));
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    public void setData(List<Sample> samples, boolean tempMode) {
        this.data = samples == null ? new ArrayList<>() : samples;
        this.tempMode = tempMode;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float left = dp(6);
        float right = w - dp(30);
        float top = dp(10);
        float bottom = h - dp(18);

        for (int i = 0; i <= 3; i++) {
            float y = top + (bottom - top) * i / 3f;
            canvas.drawLine(left, y, right, y, gridPaint);
        }

        if (data.size() < 2) {
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("—", w / 2f, h / 2f, textPaint);
            return;
        }

        long from = data.get(0).ts;
        long to = data.get(data.size() - 1).ts;
        if (to <= from) {
            to = from + 1;
        }

        float minY;
        float maxY;
        if (tempMode) {
            minY = 20f;
            maxY = 50f;
            for (Sample s : data) {
                if (s.temp < minY) {
                    minY = Math.max(0f, s.temp - 2f);
                }
                if (s.temp > maxY) {
                    maxY = s.temp + 2f;
                }
            }
        } else {
            minY = 0f;
            maxY = 100f;
        }

        Path path = new Path();
        boolean started = false;
        float lastX = left;
        float lastY = bottom;
        for (Sample s : data) {
            float x = left + (right - left) * ((s.ts - from) / (float) (to - from));
            float value = tempMode ? s.temp : s.level;
            float ratio = (value - minY) / (maxY - minY);
            ratio = Math.max(0f, Math.min(1f, ratio));
            float y = bottom - (bottom - top) * ratio;
            if (!started) {
                path.moveTo(x, y);
                started = true;
            } else {
                path.lineTo(x, y);
            }
            lastX = x;
            lastY = y;
        }
        canvas.drawPath(path, linePaint);

        Path area = new Path(path);
        area.lineTo(lastX, bottom);
        area.lineTo(left, bottom);
        area.close();
        fillPaint.setShader(new LinearGradient(0, top, 0, bottom,
                new int[]{0x3322A47C, 0x0022A47C}, null, Shader.TileMode.CLAMP));
        canvas.drawPath(area, fillPaint);
        fillPaint.setShader(null);

        textPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(tempMode ? String.valueOf((int) maxY) : "100", w - dp(4), top + dp(4), textPaint);
        canvas.drawText(tempMode ? String.valueOf((int) minY) : "0", w - dp(4), bottom, textPaint);
    }
}
