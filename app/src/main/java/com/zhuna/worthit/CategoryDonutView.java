package com.zhuna.worthit;


import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class CategoryDonutView extends View {
    public static final int[] SLICE_COLORS = {
            0xFFBA5210, // 焦糖橙
            0xFFE0911F, // 暖琥珀
            0xFF2A7B52, // 松针绿
            0xFFD4745E, // 陶土红
            0xFF8C7A6B  // 暖石棕
    };

    private double[] values = new double[0];
    private double total = 0;

    private Paint ringPaint;
    private Paint titlePaint;
    private Paint amountPaint;
    private RectF rectF;

    public CategoryDonutView(Context context) {
        super(context);
        init();
    }

    public CategoryDonutView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CategoryDonutView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);

        titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(0xFF6B615A);
        titlePaint.setTextAlign(Paint.Align.CENTER);

        amountPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        amountPaint.setColor(0xFF221D1A);
        amountPaint.setTextAlign(Paint.Align.CENTER);
        amountPaint.setFakeBoldText(true);

        rectF = new RectF();
    }

    // 外部传入各类别的金额数组，触发重画
    public void setData(double[] newValues) {
        if (newValues == null) {
            this.values = new double[0];
            this.total = 0;
        } else {
            this.values = newValues;
            double sum = 0;
            for (double v : newValues) {
                if (v > 0) {
                    sum += v;
                }
            }
            this.total = sum;
        }
        invalidate(); // 通知系统重新调用 onDraw
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float size = Math.min(getWidth(), getHeight());
        if (size <= 0) {
            return;
        }

        float strokeWidth = size * 0.18f;
        float pad = strokeWidth / 2f + 8f;
        float left = (getWidth() - size) / 2f + pad;
        float top = (getHeight() - size) / 2f + pad;
        float right = (getWidth() + size) / 2f - pad;
        float bottom = (getHeight() + size) / 2f - pad;
        rectF.set(left, top, right, bottom);

        ringPaint.setStrokeWidth(strokeWidth);

        if (total <= 0) {
            // 没有数据时画一圈浅米色空环
            ringPaint.setColor(0xFFE4DDD3);
            canvas.drawArc(rectF, 0, 360, false, ringPaint);
        } else {
            // 从 12 点钟方向（-90度）开始顺时针画每一段圆弧
            float startAngle = -90f;
            for (int i = 0; i < values.length; i++) {
                if (values[i] <= 0) {
                    continue;
                }
                float sweepAngle = (float) (values[i] / total * 360.0);
                ringPaint.setColor(SLICE_COLORS[i % SLICE_COLORS.length]);
                canvas.drawArc(rectF, startAngle, sweepAngle, false, ringPaint);
                startAngle += sweepAngle;
            }
        }

        // 在圆环正中间画文字
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        titlePaint.setTextSize(size * 0.09f);
        amountPaint.setTextSize(size * 0.13f);

        if (total <= 0) {
            canvas.drawText("暂无资产", cx, cy + size * 0.04f, titlePaint);
        } else {
            canvas.drawText("总投入", cx, cy - size * 0.03f, titlePaint);
            canvas.drawText(String.format("¥%.0f", total), cx, cy + size * 0.11f, amountPaint);
        }
    }
}
