package com.example.myapplication.analysis.feedback

import android.content.Context
import android.util.Log
import com.google.mlkit.vision.pose.Pose
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class PoseClassifier(
    private val context: Context,
    private val exerciseName: String
) {
    private var interpreter: Interpreter

    // ⬇️ [핵심] 모델 입력 크기 정의 (20 프레임 * 66 특징 = 1320 Floats)
    private val MODEL_INPUT_FRAMES = 20
    private val LANDMARKS_COUNT = 33
    private val FEATURES_PER_LANDMARK = 2 // (x, y 좌표만 사용)
    private val MODEL_INPUT_FLOAT_SIZE = MODEL_INPUT_FRAMES * LANDMARKS_COUNT * FEATURES_PER_LANDMARK

    // 모델의 실제 출력 형태 (예: Y-Exercise의 경우 3개 조건)
    private val MODEL_OUTPUT_CONDITIONS = when (exerciseName) {
        "Y - Exercise" -> 3 // ⬅️ 3개 조건이 맞음
        "스탠딩 니업" -> 4  // ⬅️ 4개 조건이 맞음
        // TODO: 다른 운동에 대한 조건 개수를 여기에 추가해야 합니다.
        else -> 4 // 기본값 4개 조건으로 설정 (안전한 기본값)
    }

    init {
        val modelFile = loadModelFile(exerciseName)

        // TFLite Interpreter 초기화 (이전 단계에서 호환성 문제는 해결되었다고 가정)
        interpreter = Interpreter(modelFile)
        // ⚠️ TFLite Delegate 옵션이 필요한 경우, 이 부분에서 Options()를 생성하여 전달해야 합니다.
    }

    private fun loadModelFile(exerciseName: String): MappedByteBuffer {
        // 운동 이름에 따라 .tflite 파일 이름을 반환합니다.
        val modelFileName = when (exerciseName) {
            "Y - Exercise" -> "Y_Exercise.tflite" // assets 폴더 내 정확한 파일명
            "스탠딩 니업" -> "Standing_Knee_Up.tflite"
            // TODO: 15개 운동에 대한 모델 파일 이름을 여기에 추가해야 합니다.
            else -> throw IllegalArgumentException("No model found for exercise: $exerciseName")
        }

        val assetFileDescriptor = context.assets.openFd(modelFileName)
        val fileInputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = fileInputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    /**
     * 1회 운동 프레임 리스트를 받아 AI 모델로 평가합니다.
     */
    fun classify(frames: List<Pose>): List<String> {
        if (frames.isEmpty()) return emptyList()

        // 1. 프레임 보간 (N개 -> 20개)
        val interpolatedFrames = interpolateFrames(frames, MODEL_INPUT_FRAMES)

        // 2. TFLite 입력 버퍼로 변환 (1320 Floats / 5280 Bytes)
        val inputBuffer = convertFramesToInputBuffer(interpolatedFrames)

        // 3. TFLite 출력 형식 준비 (FloatArray는 output size에 맞춰야 함)
        val outputBuffer = Array(1) { FloatArray(MODEL_OUTPUT_CONDITIONS) }

        // 4. 모델 실행
        interpreter.run(inputBuffer, outputBuffer)

        // 5. 결과 파싱 및 피드백 반환
        return parseOutputToFeedback(outputBuffer[0])
    }

    // --- 데이터 전처리 및 변환 함수 ---

    /**
     * N개의 프레임 리스트를 목표 길이(TARGET_FRAME_COUNT)로 보간합니다.
     * ⚠️ 실제 보간 로직 (scipy.interpolate.interp1d)이 Kotlin에 없으므로,
     * 현재는 가장 가까운 프레임을 샘플링하는 방식으로 임시 구현해야 합니다.
     */
    private fun interpolateFrames(frames: List<Pose>, targetFrameCount: Int): List<Pose> {
        if (frames.size == targetFrameCount) return frames
        if (frames.size < 2) return frames // 보간 불가능

        val output = mutableListOf<Pose>()
        val totalLength = frames.size - 1

        for (i in 0 until targetFrameCount) {
            val position = i.toDouble() * totalLength / (targetFrameCount - 1)
            val lowerIndex = position.toInt()
            val upperIndex = Math.min(lowerIndex + 1, totalLength)

            // 단순하게 가장 가까운 프레임을 샘플링
            output.add(frames[lowerIndex])
        }
        return output
    }

    /**
     * TFLite 모델이 요구하는 5280 Bytes 버퍼로 데이터를 변환합니다.
     * (20 프레임 * 33 랜드마크 * (x, y) = 1320 Floats)
     */
    private fun convertFramesToInputBuffer(frames: List<Pose>): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(MODEL_INPUT_FLOAT_SIZE * 4)
        byteBuffer.order(ByteOrder.nativeOrder())

        // 1. 20개 프레임을 순회합니다. (보간되었으므로 항상 20개)
        for (pose in frames) {
            // 2. 33개 랜드마크를 순회합니다.
            for (landmarkIndex in 0 until LANDMARKS_COUNT) {
                val landmark = pose.allPoseLandmarks.getOrNull(landmarkIndex)

                if (landmark != null) {
                    // 3. x, y 좌표만 추출하여 버퍼에 넣습니다.
                    byteBuffer.putFloat(landmark.position.x)
                    byteBuffer.putFloat(landmark.position.y)
                } else {
                    // 랜드마크가 누락되면 0으로 채워 모델 입력 크기를 유지합니다.
                    byteBuffer.putFloat(0f)
                    byteBuffer.putFloat(0f)
                }
            }
        }

        byteBuffer.rewind() // 버퍼 읽기 시작점으로 이동
        return byteBuffer
    }

    /**
     * TFLite 출력 -> 피드백 문자열 변환 로직 (JSON 파일 conditions 기반)
     */
    private fun parseOutputToFeedback(output: FloatArray): List<String> {
        val feedback = mutableListOf<String>()

        // ⚠️ TODO: 모델의 실제 출력 인덱스와 피드백 항목을 매핑해야 합니다.
        // 이 코드는 Y-Exercise (3개 조건)을 가정합니다.
        when (exerciseName) {
            "Y - Exercise" -> {
                if (output[0] < 0.5) feedback.add("양 팔 높이를 맞춰주세요.") // [0]번째 출력
                if (output[1] < 0.5) feedback.add("고개를 너무 숙였습니다. (경추 중립)") // [1]번째 출력
                if (output[2] < 0.5) feedback.add("엄지손가락을 하늘 방향으로 해주세요.") // [2]번째 출력
            }
            "스탠딩 니업" -> {
                // 스탠딩 니업 JSON conditions: 시선정면(0), 척추중립(1), 무릎충분히(2), 다리긴장(3)
                if (output.getOrNull(0) ?: 0f < 0.5f) feedback.add("시선을 정면을 봐주세요.")
                if (output.getOrNull(1) ?: 0f < 0.5f) feedback.add("허리가 꺾이지 않게 척추를 중립하세요.")
                if (output.getOrNull(2) ?: 0f < 0.5f) feedback.add("무릎을 충분히 더 높이 올려주세요.")
                if (output.getOrNull(3) ?: 0f < 0.5f) feedback.add("내리는 다리의 긴장을 유지하세요.") // ⬅️ 네 번째 조건
            }
            // ... (다른 운동에 대한 피드백 로직 추가) ...
        }

        if(feedback.isEmpty()) feedback.add("완벽한 자세입니다!")

        return feedback
    }
}