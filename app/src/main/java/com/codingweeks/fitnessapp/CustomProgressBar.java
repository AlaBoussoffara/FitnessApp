package com.codingweeks.fitnessapp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class CustomProgressBar extends View {

    private Paint segmentPaint;
    private Paint backgroundPaint;
    private Paint overflowPaint; // Paint for overflow segments
    private Paint textPaint;
    private RectF circleBounds;

    private int progress = 0; // Current progress (0-maxProgress)
    private int maxProgress = 100; // Maximum progress, can be greater than 100
    private int segmentCount = 250; // Initial number of segments

    private float segmentGapAngle = 0f; // Gap angle between segments
    private float segmentWidth = 25f; // Segment width
    private int gradientType = 5;
    private int overflowColor = 0xFFFF0000;
    private int textColor = 0xFF000000;
    private String unit="Kcal";


    public CustomProgressBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Paint for the background (inactive segments)
        backgroundPaint = new Paint();
        backgroundPaint.setColor(0xFFCCCCCC); // Light gray for inactive segments
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setStrokeWidth(segmentWidth); // Segment thickness
        backgroundPaint.setAntiAlias(true);

        // Paint for active segments (progress)
        segmentPaint = new Paint();
        segmentPaint.setStyle(Paint.Style.STROKE);
        segmentPaint.setStrokeWidth(segmentWidth); // Segment thickness
        segmentPaint.setAntiAlias(true);
        segmentPaint.setStrokeCap(Paint.Cap.ROUND); // Smooth edges for segments

        // Paint for overflow segments (excess progress)
        overflowPaint = new Paint();
        overflowPaint.setColor(0xFFFF0000); // Red color for overflow
        overflowPaint.setStyle(Paint.Style.STROKE);
        overflowPaint.setStrokeWidth(segmentWidth); // Segment thickness
        overflowPaint.setAntiAlias(true);
        overflowPaint.setStrokeCap(Paint.Cap.ROUND);

        // Paint for the text in the center
        textPaint = new Paint();
        textPaint.setColor(textColor); // Black text
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);

        // Circle bounds for the segments
        circleBounds = new RectF();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height); // Ensures a square shape
        float radius = size / 2f - segmentWidth; // Leaves space for the stroke

        // Calculate circle bounds
        circleBounds.set(
                width / 2f - radius,
                height / 2f - radius,
                width / 2f + radius,
                height / 2f + radius
        );

        // Calculate the angle per segment
        float totalAngle = 360f;
        float segmentAngle = (totalAngle - segmentCount * segmentGapAngle) / segmentCount;

        // Determine the number of segments to be filled based on current progress
        int filledSegments = Math.min(segmentCount, Math.round(progress * segmentCount / (float) maxProgress));
        int overflowSegments = 0;

        // Calculate overflow if progress exceeds maxProgress
        if (progress > maxProgress) {
            int overflowProgress = progress - maxProgress;
            overflowSegments = Math.round(overflowProgress * segmentCount / (float) maxProgress);
        }

        // Draw the background (inactive segments)
        for (int i = 0; i < segmentCount; i++) {
            float startAngle = -90f + i * (segmentAngle + segmentGapAngle);
            if (i < filledSegments) {
                // Active segments with gradient color
                float progressRatio = (float) i / segmentCount;
                segmentPaint.setColor(getGradientColor(progressRatio));
                canvas.drawArc(circleBounds, startAngle, segmentAngle, false, segmentPaint);
            } else {
                // Inactive segments
                canvas.drawArc(circleBounds, startAngle, segmentAngle, false, backgroundPaint);
            }
        }

        // Draw the overflow segments in red
        for (int i = 0; i < overflowSegments; i++) {
            float startAngle = -90f + (filledSegments + i) * (segmentAngle + segmentGapAngle);
            canvas.drawArc(circleBounds, startAngle, segmentAngle, false, overflowPaint);
        }

        // Draw the progress text in the center
        String progressText = progress + "/" + maxProgress+" "+unit;
        float textSize = size / 8f; // Adjust the divisor to control the text size relative to view size
        textPaint.setTextSize(textSize);
        canvas.drawText(progressText, width / 2f, height / 2f + textSize, textPaint);
    }

    public void setProgress(int progress) {
        this.progress = progress; // Update the progress
        invalidate(); // Redraw the view
    }
    public int getProgress() {
        return progress;
    }

    public void setMaxProgress(int maxProgress) {
        this.maxProgress = maxProgress; // Set the max progress dynamically
        invalidate(); // Redraw the view with the updated max progress
    }
    public void setTextColor(int color) {
        textColor = color;
        textPaint.setColor(textColor);
        invalidate();
    }

    public void setGradientType(int gradientType) {
        this.gradientType = gradientType; // Set the gradient type (0, 1, or 2)
        invalidate(); // Redraw the view
    }
    public void setOverflowColor(int option) {
        switch (option) {
            case 1:
                overflowColor = 0xFFFFA500; // Orange
                break;
            case 2:
                overflowColor = 0xFFFFFF00; // Yellow
                break;
            case 0:
                overflowColor = 0xFF00FF00; // Green
                break;
            case 4:
                overflowColor = 0xFF0000FF; // Blue
                break;
            default:
                overflowColor = 0xFFFF0000; // Default to Red
                break;
        }
        overflowPaint.setColor(overflowColor);
        invalidate(); // Redraw the view with the new color
    }
    public void setUnit(String unit) {
        this.unit = unit;
        invalidate();
    }

    private int getGradientColor(float progressRatio) {
        int startColor, endColor;

        switch (gradientType) {
            case 0:
                // Gradient from Green to Green
                startColor = 0xFF00FF00;
                endColor = 0xFF00FF00;
                break;
            case 1:
                // Gradient Orange to Orange
                startColor = 0xFFFFA500;
                endColor = 0xFFFFA500;
                break;
            case 2:
                // Gradient Yellow to Yellow
                startColor = 0xFFFFFF00;
                endColor = 0xFFFFFF00;
                break;
            case 3:
                // Gradient Red to Red
                startColor = 0xFFFF0000;
                endColor = 0xFFFF0000;
                break;
            default:
                // Default gradient from Blue to Green
                startColor = 0xFF00BCD4; // Aqua Blue
                endColor = 0xFF4CAF50; // Green
                break;
        }

        int startRed = (startColor >> 16) & 0xFF;
        int startGreen = (startColor >> 8) & 0xFF;
        int startBlue = startColor & 0xFF;

        int endRed = (endColor >> 16) & 0xFF;
        int endGreen = (endColor >> 8) & 0xFF;
        int endBlue = endColor & 0xFF;

        // Interpolate the color based on the progress ratio
        int red = (int) (startRed + progressRatio * (endRed - startRed));
        int green = (int) (startGreen + progressRatio * (endGreen - startGreen));
        int blue = (int) (startBlue + progressRatio * (endBlue - startBlue));

        return (0xFF << 24) | (red << 16) | (green << 8) | blue; // Combine to ARGB format
    }

    public void animateProgress( int startProgress, int endProgress,long duration) {
        ValueAnimator animator = ValueAnimator.ofInt(startProgress, endProgress);
        animator.setDuration(duration); // Set the animation duration

        animator.addUpdateListener(animation -> {
            int animatedValue = (int) animation.getAnimatedValue();
            setProgress(animatedValue); // Update progress as animation progresses
        });

        // Ensure that at the end of the animation, the progress bar shows the exact value of progress/maxProgress
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                setProgress(endProgress); // Ensures the progress bar shows the exact value
            }
        });

        animator.start(); // Start the animation
    }
}
