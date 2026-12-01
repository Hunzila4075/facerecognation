package com.my.first.facerecognation.camera;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/**
 * A view which renders a series of custom graphics to be overlaid on top of an associated preview
 * (i.e., the camera preview). The colors and characteristics of the graphics are determined by the
 * individual {@link Graphic} instances.
 */
public class GraphicOverlay extends View {
    private final Object lock = new Object();
    private final List<Graphic> graphics = new ArrayList<>();
    private float scaleFactor = 1.0f;
    private float postScaleWidthOffset;
    private float postScaleHeightOffset;
    private boolean isFrontCamera = true;

    /**
     * Base class for a custom graphic object to be rendered within the graphic overlay. Subclasses
     * should implement the {@link Graphic#draw(Canvas)} method to define the graphics element.
     */
    public abstract static class Graphic {
        private final GraphicOverlay overlay;

        public Graphic(GraphicOverlay overlay) {
            this.overlay = overlay;
        }

        public abstract void draw(Canvas canvas);

        public float scale(float imagePixel) {
            return imagePixel * overlay.scaleFactor;
        }

        public float translateX(float x) {
            if (overlay.isFrontCamera) {
                return overlay.getWidth() - (scale(x) - overlay.postScaleWidthOffset);
            } else {
                return scale(x) - overlay.postScaleWidthOffset;
            }
        }

        public float translateY(float y) {
            return scale(y) - overlay.postScaleHeightOffset;
        }

        public void postInvalidate() {
            overlay.postInvalidate();
        }
    }

    public GraphicOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void clear() {
        synchronized (lock) {
            graphics.clear();
        }
        postInvalidate();
    }

    public void add(Graphic graphic) {
        synchronized (lock) {
            graphics.add(graphic);
        }
        postInvalidate();
    }

    public void remove(Graphic graphic) {
        synchronized (lock) {
            graphics.remove(graphic);
        }
        postInvalidate();
    }

    public void setCameraInfo(int imageWidth, int imageHeight, boolean isFrontCamera) {
        synchronized (lock) {
            this.isFrontCamera = isFrontCamera;
            if (getWidth() == 0 || getHeight() == 0 || imageWidth <= 0 || imageHeight <= 0) {
                return;
            }
            float viewAspectRatio = (float) getWidth() / getHeight();
            float imageAspectRatio = (float) imageWidth / imageHeight;
            
            if (viewAspectRatio > imageAspectRatio) {
                scaleFactor = (float) getWidth() / imageWidth;
                postScaleHeightOffset = (scaleFactor * imageHeight - getHeight()) / 2;
                postScaleWidthOffset = 0;
            } else {
                scaleFactor = (float) getHeight() / imageHeight;
                postScaleWidthOffset = (scaleFactor * imageWidth - getWidth()) / 2;
                postScaleHeightOffset = 0;
            }
        }
        postInvalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        synchronized (lock) {
            for (Graphic graphic : graphics) {
                graphic.draw(canvas);
            }
        }
    }
}
