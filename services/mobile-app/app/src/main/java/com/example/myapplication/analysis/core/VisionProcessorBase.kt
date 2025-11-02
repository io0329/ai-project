package com.example.myapplication.analysis.core

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.annotation.GuardedBy
import androidx.annotation.RequiresApi
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.example.myapplication.analysis.ui.GraphicOverlay
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskExecutors
import com.google.android.gms.tasks.Tasks
import com.google.android.odml.image.MediaMlImageBuilder
import com.google.android.odml.image.MlImage
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.common.InputImage
import java.nio.ByteBuffer
import java.util.Timer
import java.util.TimerTask

/**
 * ML Kit 프레임 프로세서의 추상 기본 클래스
 * (사용자 프로젝트에 맞게 불필요한 의존성 제거됨)
 */
abstract class VisionProcessorBase<T>(context: Context) {

  companion object {
    const val MANUAL_TESTING_LOG = "LogTagForTest"
    private const val TAG = "VisionProcessorBase"
  }

  private val fpsTimer = Timer()
  // ⚠️ ScopedExecutor 대신 기본 Executor 사용
  private val executor = TaskExecutors.MAIN_THREAD

  private var isShutdown = false
  private var numRuns = 0
  private var totalFrameMs = 0L
  private var maxFrameMs = 0L
  private var minFrameMs = Long.MAX_VALUE
  private var totalDetectorMs = 0L
  private var maxDetectorMs = 0L
  private var minDetectorMs = Long.MAX_VALUE
  private var frameProcessedInOneSecondInterval = 0
  private var framesPerSecond = 0

  @GuardedBy("this") private var latestImage: ByteBuffer? = null
  // @GuardedBy("this") private var latestImageMetaData: FrameMetadata? = null // ⬅️ 주석 처리
  @GuardedBy("this") private var processingImage: ByteBuffer? = null
  // @GuardedBy("this") private var processingMetaData: FrameMetadata? = null // ⬅️ 주석 처리

  init {
    fpsTimer.scheduleAtFixedRate(
      object : TimerTask() {
        override fun run() {
          framesPerSecond = frameProcessedInOneSecondInterval
          frameProcessedInOneSecondInterval = 0
        }
      },
      0,
      1000
    )
  }

  // -----------------Code for processing live preview frame from CameraX API-----------------------
  @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
  @ExperimentalGetImage
  open fun processImageProxy(image: ImageProxy, graphicOverlay: GraphicOverlay) {
    val frameStartMs = SystemClock.elapsedRealtime()
    if (isShutdown) {
      image.close() // ⚠️ 이미지를 닫아줘야 합니다.
      return
    }
    var bitmap: Bitmap? = null
    // ⚠️ PreferenceUtils 및 BitmapUtils 관련 코드 주석 처리
    // if (!PreferenceUtils.isCameraLiveViewportEnabled(graphicOverlay.context)) {
    //   bitmap = BitmapUtils.getBitmap(image)
    // }

    if (isMlImageEnabled(graphicOverlay.context)) {
      val mlImage =
        MediaMlImageBuilder(image.image!!).setRotation(image.imageInfo.rotationDegrees).build()
      requestDetectInImage(
        mlImage,
        graphicOverlay,
        /* originalCameraImage= */ bitmap,
        /* shouldShowFps= */ true,
        frameStartMs
      )
        .addOnCompleteListener { image.close() } // ⚠️ 이미지 닫기

      return
    }

    requestDetectInImage(
      InputImage.fromMediaImage(image.image!!, image.imageInfo.rotationDegrees),
      graphicOverlay,
      /* originalCameraImage= */ bitmap,
      /* shouldShowFps= */ true,
      frameStartMs
    )
      .addOnCompleteListener { image.close() } // ⚠️ 이미지 닫기
  }

  // -----------------Common processing logic-------------------------------------------------------
  private fun requestDetectInImage(
      image: InputImage,
      graphicOverlay: GraphicOverlay,
      originalCameraImage: Bitmap?,
      shouldShowFps: Boolean,
      frameStartMs: Long
  ): Task<T> {
    return setUpListener(
      detectInImage(image),
      graphicOverlay,
      originalCameraImage,
      shouldShowFps,
      frameStartMs
    )
  }

  private fun requestDetectInImage(
      image: MlImage,
      graphicOverlay: GraphicOverlay,
      originalCameraImage: Bitmap?,
      shouldShowFps: Boolean,
      frameStartMs: Long
  ): Task<T> {
    return setUpListener(
      detectInImage(image),
      graphicOverlay,
      originalCameraImage,
      shouldShowFps,
      frameStartMs
    )
  }

  private fun setUpListener(
      task: Task<T>,
      graphicOverlay: GraphicOverlay,
      originalCameraImage: Bitmap?,
      shouldShowFps: Boolean,
      frameStartMs: Long
  ): Task<T> {
    val detectorStartMs = SystemClock.elapsedRealtime()
    return task
      .addOnSuccessListener(
        executor,
          OnSuccessListener { results: T ->
              val endMs = SystemClock.elapsedRealtime()
              val currentFrameLatencyMs = endMs - frameStartMs
              val currentDetectorLatencyMs = endMs - detectorStartMs
              // ... (Latency-related code remains) ...

              graphicOverlay.clear()
              // ⚠️ CameraImageGraphic 관련 코드 주석 처리
              // if (originalCameraImage != null) {
              //   graphicOverlay.add(CameraImageGraphic(graphicOverlay, originalCameraImage))
              // }
              this@VisionProcessorBase.onSuccess(results, graphicOverlay)
              // ⚠️ InferenceInfoGraphic 관련 코드 주석 처리
              // if (!PreferenceUtils.shouldHideDetectionInfo(graphicOverlay.context)) {
              //   graphicOverlay.add(
              //     InferenceInfoGraphic(...)
              //   )
              // }
              graphicOverlay.postInvalidate()
          }
      )
      .addOnFailureListener(
        executor,
          OnFailureListener { e: Exception ->
              graphicOverlay.clear()
              graphicOverlay.postInvalidate()
              Log.e(TAG, "Failed to process. Error: " + e.localizedMessage, e)
              this@VisionProcessorBase.onFailure(e)
          }
      )
  }

  open fun stop() {
    isShutdown = true
    resetLatencyStats()
    fpsTimer.cancel()
  }

  private fun resetLatencyStats() {
    numRuns = 0
    totalFrameMs = 0
    maxFrameMs = 0
    minFrameMs = Long.MAX_VALUE
    totalDetectorMs = 0
    maxDetectorMs = 0
    minDetectorMs = Long.MAX_VALUE
  }

  protected abstract fun detectInImage(image: InputImage): Task<T>

  protected open fun detectInImage(image: MlImage): Task<T> {
    return Tasks.forException(
        MlKitException(
            "MlImage is currently not demonstrated for this feature",
            MlKitException.INVALID_ARGUMENT
        )
    )
  }

  protected abstract fun onSuccess(results: T, graphicOverlay: GraphicOverlay)

  protected abstract fun onFailure(e: Exception)

  protected open fun isMlImageEnabled(context: Context?): Boolean {
    // Use MlImage in Pose Detection by default
    return true
  }
}