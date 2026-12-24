package com.Astrology.calender.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Draws the lit part of the Moon for a given Sun-Moon elongation. */
public class MoonPhaseView extends View {
    private final Paint dark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lit = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF disc = new RectF(), terminator = new RectF();
    private float elongation;

    public MoonPhaseView(Context context, AttributeSet attrs) {
        super(context, attrs);
        dark.setColor(0xFF3A2D52);
        lit.setColor(0xFFE9E4F2);
    }

    public void setElongation(double degrees) {
        elongation = (float) degrees;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float r = Math.min(getWidth(), getHeight()) / 2f, cx = getWidth() / 2f, cy = getHeight() / 2f;
        disc.set(cx - r, cy - r, cx + r, cy + r);
        canvas.drawOval(disc, dark);

        boolean waxing = elongation < 180;
        float k = (float) Math.cos(Math.toRadians(elongation)); // 1 = new, -1 = full
        float w = r * Math.abs(k);
        terminator.set(cx - w, cy - r, cx + w, cy + r);
        path.reset();
        // lit limb: right half while waxing, left half while waning (Northern Hemisphere)
        path.arcTo(disc, -90, waxing ? 180 : -180, true);
        // terminator back to the top, bulging toward the lit limb for a crescent
        boolean towardLimb = k > 0;
        path.arcTo(terminator, 90, (waxing == towardLimb) ? -180 : 180, false);
        path.close();
        canvas.drawPath(path, lit);
    }
}
