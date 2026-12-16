package com.kripa.lifelinememory;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class HeartRoadView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public HeartRoadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();

        if (w <= 0 || h <= 0) return;

        canvas.save();
        canvas.translate((w - h) / 2f, 0);

        float size = Math.min(w, h);
        canvas.scale(size / 400f, size / 400f);

        // Circular emblem background
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(Color.rgb(255, 75, 30));
        canvas.drawCircle(200, 200, 198, paint);

        // Sunrise glow
        paint.setShader(new android.graphics.LinearGradient(
                200, 55, 200, 255,
                new int[]{Color.rgb(239, 25, 38),
                        Color.rgb(255, 112, 20),
                        Color.rgb(255, 210, 45)},
                null, android.graphics.Shader.TileMode.CLAMP));
        canvas.drawCircle(200, 200, 197, paint);
        paint.setShader(null);

        // Blue landscape, clipped to the circular emblem
        canvas.save();
        Path circle = new Path();
        circle.addCircle(200, 200, 197, Path.Direction.CW);
        canvas.clipPath(circle);

        Path land = new Path();
        land.moveTo(0, 190);
        land.cubicTo(90, 190, 125, 230, 200, 230);
        land.cubicTo(275, 230, 310, 190, 400, 190);
        land.lineTo(400, 400);
        land.lineTo(0, 400);
        land.close();

        paint.setColor(Color.rgb(18, 103, 177));
        canvas.drawPath(land, paint);

        // Dark blue foreground hills
        Path hills = new Path();
        hills.moveTo(0, 260);
        hills.cubicTo(95, 215, 145, 240, 210, 265);
        hills.cubicTo(285, 295, 325, 225, 400, 225);
        hills.lineTo(400, 400);
        hills.lineTo(0, 400);
        hills.close();

        paint.setColor(Color.rgb(3, 30, 73));
        canvas.drawPath(hills, paint);

        // White winding road
        Path road = new Path();
        road.moveTo(165, 400);
        road.cubicTo(245, 355, 280, 330, 205, 305);
        road.cubicTo(135, 282, 125, 270, 185, 252);
        road.cubicTo(205, 245, 215, 240, 200, 235);

        paint.setColor(Color.rgb(255, 250, 235));
        canvas.drawPath(road, paint);

        // Heart outline framing the sunrise
        Path heart = new Path();
        heart.moveTo(200, 225);
        heart.cubicTo(180, 210, 75, 155, 75, 112);
        heart.cubicTo(75, 60, 145, 55, 200, 112);
        heart.cubicTo(255, 55, 325, 60, 325, 112);
        heart.cubicTo(325, 155, 220, 210, 200, 225);
        heart.close();

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(13);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(Color.rgb(255, 250, 235));
        canvas.drawPath(heart, paint);

        canvas.restore();
        canvas.restore();
    }
}
