package com.example.myapplication.analysis.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.util.AttributeSet;
import android.view.View;
import com.google.android.gms.common.internal.Preconditions;
import java.util.ArrayList;
import java.util.List;

public class GraphicOverlay extends View {
  private final Object lock = new Object();
  private final List<Graphic> graphics = new ArrayList<>();
  private final Matrix transformationMatrix = new Matrix();

  private int imageWidth;
  private int imageHeight;
  private float scaleFactor = 1.0f;
  private float postScaleWidthOffset;
  private float postScaleHeightOffset;
  private boolean isImageFlipped;
  private boolean needUpdateTransformation = true;

  public abstract static class Graphic {
    private GraphicOverlay overlay;

    public Graphic(GraphicOverlay overlay) {
      this.overlay = overlay;
    }

    public abstract void draw(Canvas canvas);

    public float scale(float imagePixel) {
      return imagePixel * overlay.scaleFactor;
    }

    public Context getApplicationContext() {
      return overlay.getContext().getApplicationContext();
    }

    public boolean isImageFlipped() {
      return overlay.isImageFlipped;
    }

    public float translateX(float x) {
      if (overlay.isImageFlipped) {
        float scaledX = scale(x) + overlay.postScaleWidthOffset;
        return overlay.getWidth() - scaledX;
      } else {
        return scale(x) + overlay.postScaleWidthOffset;
      }
    }

    public float translateY(float y) {
      return scale(y) + overlay.postScaleHeightOffset;
    }

    public void postInvalidate() {
      overlay.postInvalidate();
    }
  }

  public GraphicOverlay(Context context, AttributeSet attrs) {
    super(context, attrs);
    addOnLayoutChangeListener(
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                    needUpdateTransformation = true);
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
  }

  public void remove(Graphic graphic) {
    synchronized (lock) {
      graphics.remove(graphic);
    }
    postInvalidate();
  }

  public void setImageSourceInfo(int imageWidth, int imageHeight, boolean isFlipped) {
    Preconditions.checkState(imageWidth > 0, "image width must be positive");
    Preconditions.checkState(imageHeight > 0, "image height must be positive");
    synchronized (lock) {
      this.imageWidth = imageWidth;
      this.imageHeight = imageHeight;
      this.isImageFlipped = isFlipped;
      needUpdateTransformation = true;
    }
    postInvalidate();
  }

  // ⭐️ [수정됨] FIT_CENTER 로직
  private void updateTransformationIfNeeded() {
    if (!needUpdateTransformation || imageWidth <= 0 || imageHeight <= 0) {
      return;
    }

    float viewAspectRatio = (float) getWidth() / getHeight();
    float imageAspectRatio = (float) imageWidth / imageHeight;

    postScaleWidthOffset = 0;
    postScaleHeightOffset = 0;

    // FIT_CENTER: 이미지가 화면 안으로 쏙 들어오도록 축소/확대
    if (viewAspectRatio > imageAspectRatio) {
      // View가 더 넓음 -> 높이를 맞춤 (좌우 여백 발생)
      scaleFactor = (float) getHeight() / imageHeight;
      postScaleWidthOffset = ((float) getWidth() - (float) imageWidth * scaleFactor) / 2;
    } else {
      // View가 더 김 -> 너비를 맞춤 (상하 여백 발생)
      scaleFactor = (float) getWidth() / imageWidth;
      postScaleHeightOffset = ((float) getHeight() - (float) imageHeight * scaleFactor) / 2;
    }

    transformationMatrix.reset();
    transformationMatrix.setScale(scaleFactor, scaleFactor);
    transformationMatrix.postTranslate(postScaleWidthOffset, postScaleHeightOffset);

    if (isImageFlipped) {
      transformationMatrix.postScale(-1f, 1f, getWidth() / 2f, getHeight() / 2f);
    }

    needUpdateTransformation = false;
  }

  @Override
  protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);

    synchronized (lock) {
      updateTransformationIfNeeded();

      for (Graphic graphic : graphics) {
        graphic.draw(canvas);
      }
    }
  }
}