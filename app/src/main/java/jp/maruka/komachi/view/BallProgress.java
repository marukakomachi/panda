package jp.maruka.komachi.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class BallProgress extends View {

    private final static String STR_ATTR_RADIUS = "radius";
    private final static String STR_ATTR_COLOR = "color";
    private final static String STR_ATTR_BASE_COLOR = "base_color";
    private final static String STR_ATTR_DIRECTION = "direction";

    public final static String DIRECTION_RIGHT = "right";
    public final static String DIRECTION_LEFT = "left";

    private int radius;
    private int color;
    private int max;
    private int baseColor;
    private int progress;
    private String direction;

    public BallProgress(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.max = 5;
        this.color = Color.BLACK;
        this.baseColor = Color.LTGRAY;
        this.radius = 30;
        this.progress = 0;
        this.direction = DIRECTION_RIGHT;

        String temp;
        // 半径
        temp = attrs.getAttributeValue(null, STR_ATTR_RADIUS);
        if (temp != null) {
            try {
                String value = temp.trim();
                if (value.endsWith("dip")) {
                    value = value.substring(0, value.length() - 3);
                } else if (value.endsWith("dp") || value.endsWith("sp")) {
                    value = value.substring(0, value.length() - 2);
                }
                setRadius(Math.round(Float.parseFloat(value.trim())));
            } catch (NumberFormatException e) {
                // Keep default radius
            }
        }

        // 色
        temp = attrs.getAttributeValue(null, STR_ATTR_COLOR);
        if (temp != null) {
            setColor(Color.parseColor(temp));
        }
        temp = attrs.getAttributeValue(null, STR_ATTR_BASE_COLOR);
        if (temp != null) {
            setBaseColor(Color.parseColor(temp));
        }

        // 向き
        temp = attrs.getAttributeValue(null, STR_ATTR_DIRECTION);
        if (temp != null) {
            setDirection(temp);
        }
    }

    /**
     * 最大値の設定
     *
     * @param max
     */
    public void setMax(int max) {
        if (max <= 0) {
            max = 1;
        }
        this.max = max;
    }

    /**
     * ベース色の設定
     *
     * @param color
     */
    public void setBaseColor(int baseColor) {
        this.baseColor = baseColor;
    }

    /**
     * 進捗色の設定
     *
     * @param color
     */
    public void setColor(int color) {
        this.color = color;
    }

    /**
     * 半径の設定(dip)
     *
     * @param radius
     */
    public void setRadius(int radius) {
        float density = getContext().getResources().getDisplayMetrics().density;
        this.radius = (int) (Float.valueOf(radius) * density);
    }

    /**
     * 進捗の設定
     *
     * @param progress
     */
    public void setProgress(int progress) {
        if (progress > max) {
            progress = max;
        }
        this.progress = progress;
    }

    /**
     * 方向の設定
     *
     * @param direction
     */
    public void setDirection(String direction) {
        if (direction.equals(DIRECTION_LEFT) || direction.equals(DIRECTION_RIGHT)) {
            this.direction = direction;
        }
    }

    /**
     * サイズを決定する
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int spec_width = MeasureSpec.getSize(widthMeasureSpec);
        int my_width = radius * 3 * max - 1;
        int width = Math.min(my_width, spec_width);
        int height = radius * 2;
        // サイズ設定
        setMeasuredDimension(width, height);
    }

    /**
     * 描画処理
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        if (direction.equals(DIRECTION_RIGHT)) {
            paint.setColor(color);
            for (int i = 0; i < progress; i++) {
                canvas.drawCircle(radius * (3 * i + 1), radius, radius, paint);
            }
            paint.setColor(baseColor);
            for (int i = progress; i < max; i++) {
                canvas.drawCircle(radius * (3 * i + 1), radius, radius, paint);
            }
        } else {
            paint.setColor(baseColor);
            for (int i = 0; i < max - progress; i++) {
                canvas.drawCircle(radius * (3 * i + 1), radius, radius, paint);
            }
            paint.setColor(color);
            for (int i = max - progress; i < max; i++) {
                canvas.drawCircle(radius * (3 * i + 1), radius, radius, paint);
            }
        }
    }
}
