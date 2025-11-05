package com.example.myapplication.analysis.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.util.AttributeSet;
import android.view.View;
import com.google.android.gms.common.internal.Preconditions;
import java.util.ArrayList;
import java.util.List;

/**
 * A view which renders a series of custom graphics to be overlayed on top of an associated preview
 * (i.e., the camera preview).
 */
public class GraphicOverlay extends View {
  private final Object lock = new Object();
  private final List<Graphic> graphics = new ArrayList<>();
  private final Matrix transformationMatrix = new Matrix();

  private int imageWidth;
  private int imageHeight;
  private float scaleFactor = 1.0f;
  private float postScaleWidthOffset; // ⬅️ FIT_CENTER의 X축 여백 (레터박스)
  private float postScaleHeightOffset; // ⬅️ FIT_CENTER의 Y축 여백 (레터박스)
  private boolean isImageFlipped;
  private boolean needUpdateTransformation = true;

  /**
   * Base class for a custom graphics object to be rendered within the graphic overlay.
   */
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

    // ⬇️ [핵심 수정] FIT_CENTER 좌표 변환 (오프셋을 뺴는(-) 것이 아니라 더함(+))
    public float translateX(float x) {
      if (overlay.isImageFlipped) {
        // 전면 카메라인 경우:
        // (좌표에 스케일 적용) + (왼쪽 여백)
        float scaledX = scale(x) + overlay.postScaleWidthOffset;
        // (View 전체 너비) - (스케일된 좌표)
        return overlay.getWidth() - scaledX;
      } else {
        // 후면 카메라인 경우: 스케일된 x좌표 + 왼쪽 여백
        return scale(x) + overlay.postScaleWidthOffset;
      }
    }

    /**
     * [기존 FIT_CENTER 유지] FIT_CENTER 스케일링을 적용합니다 (상하 여백 더하기).
     */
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

  // ⬇️ [핵심 수정] FILL_CENTER(잘라내기) 로직을 FIT_CENTER(레터박스) 로직으로 변경
  private void updateTransformationIfNeeded() {
    if (!needUpdateTransformation || imageWidth <= 0 || imageHeight <= 0) {
      return;
    }

    // ⚠️ 사용자님이 추가했던 90도 회전 로직(width/height 교체)은
    // ⚠️ CameraX의 ImageAnalysis가 이미 처리하므로 여기서는 제거했습니다.
    // ⚠️ imageWidth, imageHeight는 ExerciseCameraScreen에서 (640, 480)으로 넘어온 값을 그대로 씁니다.

    float viewAspectRatio = (float) getWidth() / getHeight();
    float imageAspectRatio = (float) imageWidth / imageHeight;

    postScaleWidthOffset = 0;
    postScaleHeightOffset = 0;

    if (viewAspectRatio > imageAspectRatio) {
      // 1. View가 이미지보다 가로로 더 넓음 (이미지를 세로에 꽉 채움)
      scaleFactor = (float) getHeight() / imageHeight;
      // 2. 남는 가로 공간(좌우)을 레터박스(여백)로 계산
      postScaleWidthOffset = ((float) getWidth() - (imageWidth * scaleFactor)) / 2;
    } else {
      // 1. View가 이미지보다 세로로 더 김 (이미지를 가로에 꽉 채움)
      scaleFactor = (float) getWidth() / imageWidth;
      // 2. 남는 세로 공간(상하)을 레터박스(여백)로 계산
      postScaleHeightOffset = ((float) getHeight() - (imageHeight * scaleFactor)) / 2;
    }

    transformationMatrix.reset();
    transformationMatrix.setScale(scaleFactor, scaleFactor);
    // 3. 레터박스(여백)만큼 평행 이동(Translate)하여 이미지를 중앙에 배치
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