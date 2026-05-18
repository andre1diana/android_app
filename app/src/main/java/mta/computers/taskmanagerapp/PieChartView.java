package mta.computers.taskmanagerapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class PieChartView extends View {

    private int fakeCount = 0;
    private int realCount = 0;

    private final Paint fakePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint realPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint legendPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    public PieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        fakePaint.setColor(Color.parseColor("#EF5350"));
        realPaint.setColor(Color.parseColor("#4CAF50"));
        centerPaint.setColor(Color.parseColor("#FAFAFA"));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.parseColor("#424242"));
        legendPaint.setTextAlign(Paint.Align.LEFT);
    }

    public void setData(int fakeCount, int realCount) {
        this.fakeCount = fakeCount;
        this.realCount = realCount;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int total = fakeCount + realCount;
        float cx = getWidth() / 2f;
        float cy = getHeight() * 0.40f; // Moved chart slightly up
        float radius = Math.min(getWidth(), getHeight()) * 0.32f; // Slightly smaller radius to give more space

        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);

        if (total == 0) {
            Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            emptyPaint.setColor(Color.parseColor("#E0E0E0"));
            canvas.drawArc(oval, 0, 360, true, emptyPaint);
        } else {
            float fakeSweep = (fakeCount / (float) total) * 360f;
            float realSweep = 360f - fakeSweep;
            canvas.drawArc(oval, -90, fakeSweep, true, fakePaint);
            canvas.drawArc(oval, -90 + fakeSweep, realSweep, true, realPaint);
        }

        // Donut hole
        centerPaint.setColor(isDarkTheme() ? Color.parseColor("#121212") : Color.WHITE);
        canvas.drawCircle(cx, cy, radius * 0.52f, centerPaint);

        // Center label
        textPaint.setTextSize(radius * 0.28f);
        textPaint.setColor(isDarkTheme() ? Color.WHITE : Color.parseColor("#424242"));
        canvas.drawText(String.valueOf(total), cx, cy - radius * 0.05f, textPaint);
        textPaint.setTextSize(radius * 0.18f);
        canvas.drawText("total", cx, cy + radius * 0.2f, textPaint);

        // Legend
        float legendY = cy + radius + radius * 0.45f; // More vertical distance from chart
        float dotR = radius * 0.09f;
        float legendTextSize = radius * 0.18f;
        legendPaint.setTextSize(legendTextSize);
        legendPaint.setColor(isDarkTheme() ? Color.WHITE : Color.parseColor("#424242"));

        // FAKE legend
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);

        String fakeText = "FAKE: " + fakeCount;
        String realText = "REAL: " + realCount;

        float spacing = 80f; // distanța dintre cele două elemente

        float fakeTextWidth = legendPaint.measureText(fakeText);

        // poziție FAKE
        float fakeX = cx - radius * 0.9f;

        dot.setColor(Color.parseColor("#EF5350"));
        canvas.drawCircle(fakeX, legendY, dotR, dot);

        float fakeTextX = fakeX + dotR * 2.5f;
        canvas.drawText(fakeText, fakeTextX, legendY + dotR, legendPaint);

        // poziție REAL calculată dinamic
        float realX = fakeTextX + fakeTextWidth + spacing;

        dot.setColor(Color.parseColor("#4CAF50"));
        canvas.drawCircle(realX, legendY, dotR, dot);

        canvas.drawText(realText, realX + dotR * 2.5f, legendY + dotR, legendPaint);
    }

    private boolean isDarkTheme() {
        int nightMode = getContext().getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }
}
