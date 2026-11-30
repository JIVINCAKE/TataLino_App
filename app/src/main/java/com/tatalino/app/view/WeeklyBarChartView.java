package com.tatalino.app.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.tatalino.app.R;

import java.text.DateFormatSymbols;

/** Simple custom bar chart: one bar per weekday (Mon-Sun) showing minutes studied. */
public class WeeklyBarChartView extends View {
    private final float[] minutes = new float[7];
    private final String[] labels = new String[7];
    private int todayIndex = -1;

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint todayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public WeeklyBarChartView(Context context) {
        super(context);
        init(context);
    }

    public WeeklyBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        barPaint.setColor(ContextCompat.getColor(context, R.color.tl_dusty_pink));
        todayPaint.setColor(ContextCompat.getColor(context, R.color.tl_primary));
        labelPaint.setColor(ContextCompat.getColor(context, R.color.tl_text_muted));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(sp(12));
        valuePaint.setColor(ContextCompat.getColor(context, R.color.tl_text_primary));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextSize(sp(11));
        valuePaint.setFakeBoldText(true);

        // Monday-first short day names in the device language (index 1 = Sunday).
        String[] names = new DateFormatSymbols().getShortWeekdays();
        int[] order = {2, 3, 4, 5, 6, 7, 1};
        for (int i = 0; i < 7; i++) {
            String n = names[order[i]];
            labels[i] = n.length() > 3 ? n.substring(0, 3) : n;
        }
    }

    /** @param minutesPerDay 7 values, Monday first; @param today index 0-6 to highlight. */
    public void setData(float[] minutesPerDay, int today) {
        System.arraycopy(minutesPerDay, 0, minutes, 0, 7);
        todayIndex = today;
        invalidate();
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float topPad = dp(22);          // room for value text
        float labelH = dp(24);
        float chartH = h - topPad - labelH;
        float slot = w / 7f;
        float barW = slot * 0.5f;
        float radius = barW / 2f;

        float max = 1f;
        for (float m : minutes) max = Math.max(max, m);

        for (int i = 0; i < 7; i++) {
            float cx = slot * i + slot / 2f;
            float barH = minutes[i] <= 0 ? dp(4) : Math.max(dp(8), minutes[i] / max * chartH);
            rect.set(cx - barW / 2f, topPad + chartH - barH, cx + barW / 2f, topPad + chartH);
            canvas.drawRoundRect(rect, radius, radius, i == todayIndex ? todayPaint : barPaint);

            if (minutes[i] >= 1) {
                canvas.drawText(Math.round(minutes[i]) + "m", cx, rect.top - dp(5), valuePaint);
            }
            canvas.drawText(labels[i], cx, h - dp(6), labelPaint);
        }
    }
}
