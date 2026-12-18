package com.harryscamander.tienlen.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Draws a fan of face-down cards, either as a horizontal row (top opponent)
 * or, with the "vertical" tag, rotated 90 degrees for the side opponents.
 */
public class FanCardsView extends View {

    private static final int BACK_COLOR = 0xFF3F5F94;
    private static final int BORDER_COLOR = 0xFF9FB8E8;

    private final Paint backPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final boolean horizontal;
    private int count = 0;

    public FanCardsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        horizontal = !"vertical".equals(getTag());
        backPaint.setColor(BACK_COLOR);
        borderPaint.setColor(BORDER_COLOR);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
    }

    public void setCount(int count) {
        this.count = Math.max(0, count);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (count <= 0) {
            return;
        }
        float w = getWidth();
        float h = getHeight();

        canvas.save();
        if (!horizontal) {
            canvas.translate(w / 2f, h / 2f);
            canvas.rotate(90f);
            canvas.translate(-h / 2f, -w / 2f);
        }

        float spaceW = horizontal ? w : h;
        float spaceH = horizontal ? h : w;
        float cardH = spaceH * 0.88f;
        float cardW = Math.min(cardH * 0.68f, spaceW * 0.5f);
        cardH = cardW / 0.68f;
        float spread = spaceW - cardW;
        float step = count > 1 ? Math.max(0f, Math.min(cardW * 0.30f, spread / (count - 1))) : 0f;
        float startX = Math.max(0f, (spaceW - (cardW + step * (count - 1))) / 2f);

        for (int i = 0; i < count; i++) {
            float left = startX + i * step;
            canvas.save();
            canvas.rotate((i - (count - 1) / 2f) * 1.2f, left + cardW / 2f, spaceH / 2f);
            rect.set(left, (spaceH - cardH) / 2f, left + cardW, (spaceH + cardH) / 2f);
            canvas.drawRoundRect(rect, 8f, 8f, backPaint);
            canvas.drawRoundRect(rect, 8f, 8f, borderPaint);
            canvas.restore();
        }
        canvas.restore();
    }
}
