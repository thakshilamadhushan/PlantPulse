package com.example.plantpulse;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class HistoryChartView extends View {

    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final int GREEN = Color.parseColor("#279900");
    private final int ORANGE = Color.parseColor("#FF851B");
    private final int GRID = Color.parseColor("#E0E5E0");
    private final int TEXT = Color.parseColor("#425048");

    private float[] moisture = {
            65, 70, 80, 52, 62, 56, 60
    };

    private float[] temperature = {
            27, 26, 28, 26, 27, 28, 27
    };

    private String[] dates = {
            "20", "21", "22", "23", "24", "25", "26"
    };

    public HistoryChartView(Context context) {
        super(context);
    }

    public HistoryChartView(Context context,
                            AttributeSet attrs) {
        super(context, attrs);
    }

    public HistoryChartView(Context context,
                            AttributeSet attrs,
                            int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float left = dp(30);
        float right = getWidth() - dp(23);
        float top = dp(10);
        float bottom = getHeight() - dp(30);

        if (right <= left || bottom <= top) return;

        float chartWidth = right - left;
        float chartHeight = bottom - top;

        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(dp(9));
        paint.setStrokeWidth(dp(0.8f));

        // Grid lines and vertical axes

        for (int i = 0; i <= 4; i++) {

            float y = bottom - (chartHeight / 4) * i;

            paint.setColor(GRID);
            canvas.drawLine(left, y, right, y, paint);

            paint.setColor(TEXT);
            paint.setTextAlign(Paint.Align.RIGHT);

            canvas.drawText(
                    (i * 25) + "%",
                    left - dp(5),
                    y + dp(3),
                    paint
            );

            paint.setColor(ORANGE);
            paint.setTextAlign(Paint.Align.LEFT);

            canvas.drawText(
                    String.valueOf(i * 10),
                    right + dp(5),
                    y + dp(3),
                    paint
            );
        }

        // Date labels

        paint.setColor(TEXT);
        paint.setTextAlign(Paint.Align.CENTER);

        for (int i = 0; i < dates.length; i++) {

            float x = left
                    + chartWidth * i / (dates.length - 1);

            canvas.drawText(
                    dates[i],
                    x,
                    bottom + dp(16),
                    paint
            );
        }

        // Month and temperature unit

        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(
                "Nov",
                dp(2),
                getHeight() - dp(2),
                paint
        );

        paint.setColor(ORANGE);
        paint.setTextAlign(Paint.Align.RIGHT);

        canvas.drawText(
                "°C",
                getWidth() - dp(2),
                getHeight() - dp(2),
                paint
        );

        // Draw moisture and temperature lines

        drawSeries(
                canvas, moisture, 100,
                GREEN, left, top,
                chartWidth, chartHeight
        );

        drawSeries(
                canvas, temperature, 40,
                ORANGE, left, top,
                chartWidth, chartHeight
        );
    }

    private void drawSeries(
            Canvas canvas,
            float[] values,
            float maximum,
            int color,
            float left,
            float top,
            float width,
            float height) {

        Path path = new Path();

        for (int i = 0; i < values.length; i++) {

            float x = left
                    + width * i / (values.length - 1);

            float y = top + height
                    - (values[i] / maximum) * height;

            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }

        paint.setColor(color);
        paint.setStrokeWidth(dp(2));
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.STROKE);

        canvas.drawPath(path, paint);

        // Data point circles

        for (int i = 0; i < values.length; i++) {

            float x = left
                    + width * i / (values.length - 1);

            float y = top + height
                    - (values[i] / maximum) * height;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);

            canvas.drawCircle(x, y, dp(3), paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(color);
            paint.setStrokeWidth(dp(1.5f));

            canvas.drawCircle(x, y, dp(3), paint);
        }

        paint.setStyle(Paint.Style.FILL);
    }

    public void setData(float[] moisture,
                        float[] temperature,
                        String[] dates) {

        if (moisture == null || temperature == null
                || dates == null || dates.length < 2
                || moisture.length != dates.length
                || temperature.length != dates.length) {
            return;
        }

        this.moisture = moisture.clone();
        this.temperature = temperature.clone();
        this.dates = dates.clone();

        invalidate();
    }

    private float dp(float value) {
        return value *
                getResources().getDisplayMetrics().density;
    }
}
