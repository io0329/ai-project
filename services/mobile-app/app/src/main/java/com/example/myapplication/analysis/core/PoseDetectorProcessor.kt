package com.example.myapplication.analysis.core

import android.content.Context
import android.util.Log
import com.example.myapplication.analysis.ui.GraphicOverlay
import com.example.myapplication.analysis.ui.PoseGraphic
import com.google.android.gms.tasks.Task
import com.google.android.odml.image.MlImage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseDetectorOptionsBase
import java.util.concurrent.Executor
import java.util.concurrent.Executors

// ⬇️ 1. 이 TypeAlias는 Pose 객체 하나만 반환해야 합니다. (Int 제거)
class PoseDetectorProcessor(
    private val context: Context,
    options: PoseDetectorOptionsBase,
    private val showInFrameLikelihood: Boolean,
    private val visualizeZ: Boolean,
    private val rescaleZForVisualization: Boolean,
    private val runClassification: Boolean,
    private val isStreamMode: Boolean,
  // ⬇️ 2. 생성자에서 콜백 타입을 직접 선언합니다. (인자 1개: Pose)
    private val onPoseDetected: (pose: Pose) -> Unit
) : VisionProcessorBase<PoseDetectorProcessor.PoseWithClassification>(context) {

  private val detector: PoseDetector
  private val classificationExecutor: Executor

  // private var poseClassifierProcessor: PoseClassifierProcessor? = null // ⬅️ 주석 처리

  /** Internal class to hold Pose and classification results. */
  class PoseWithClassification(val pose: Pose, val classificationResult: List<String>)

  init {
    detector = PoseDetection.getClient(options)
    classificationExecutor = Executors.newSingleThreadExecutor()
  }

  override fun stop() {
    super.stop()
    detector.close()
  }

  override fun detectInImage(image: InputImage): Task<PoseWithClassification> {
    return detector
      .process(image)
      .continueWith(
        classificationExecutor,
        { task ->
          val pose = task.getResult()
          val classificationResult: List<String> = ArrayList()
          // ⚠️ 분류 로직 주석 처리
          // if (runClassification) {
          //   if (poseClassifierProcessor == null) {
          //     poseClassifierProcessor = PoseClassifierProcessor(context, isStreamMode)
          //   }
          //   classificationResult = poseClassifierProcessor!!.getPoseResult(pose)
          // }
          PoseWithClassification(pose, classificationResult)
        }
      )
  }

  override fun detectInImage(image: MlImage): Task<PoseWithClassification> {
    return detector
      .process(image)
      .continueWith(
        classificationExecutor,
        { task ->
          val pose = task.getResult()
          val classificationResult: List<String> = ArrayList()
          // ⚠️ 분류 로직 주석 처리
          // if (runClassification) {
          //   if (poseClassifierProcessor == null) {
          //     poseClassifierProcessor = PoseClassifierProcessor(context, isStreamMode)
          //   }
          //   classificationResult = poseClassifierProcessor!!.getPoseResult(pose)
          // }
          PoseWithClassification(pose, classificationResult)
        }
      )
  }

  override fun onSuccess(
    poseWithClassification: PoseWithClassification,
    graphicOverlay: GraphicOverlay
  ) {
    // ⬇️ 3. (Pose) -> Unit 콜백을 정상적으로 호출합니다.
    onPoseDetected(poseWithClassification.pose)

    graphicOverlay.add(
        PoseGraphic(
            graphicOverlay,
            poseWithClassification.pose,
            showInFrameLikelihood,
            visualizeZ,
            rescaleZForVisualization,
            poseWithClassification.classificationResult
        )
    )
  }

  override fun onFailure(e: Exception) {
    Log.e(TAG, "Pose detection failed!", e)
  }

  override fun isMlImageEnabled(context: Context?): Boolean {
    return true
  }

  companion object {
    private val TAG = "PoseDetectorProcessor"
  }
}