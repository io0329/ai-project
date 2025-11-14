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
import kotlin.math.pow
import kotlin.math.sqrt

class PoseClassifier(
    private val context: Context,
    private val exerciseName: String
) {
    private var interpreter: Interpreter

    // ⬇️ [설정 확인] x, y, z 3개 좌표 사용
    private val MODEL_INPUT_FRAMES = 20
    private val LANDMARKS_COUNT = 33
    private val FEATURES_PER_LANDMARK = 3
    private val MODEL_INPUT_FLOAT_SIZE = MODEL_INPUT_FRAMES * LANDMARKS_COUNT * FEATURES_PER_LANDMARK

    // 모델의 실제 출력 개수 (운동별 조건 수)
    private val MODEL_OUTPUT_CONDITIONS = when (exerciseName) {
        "Y - Exercise","굿모닝","바이시클 크런치","크로스 런지","힙쓰러스트" -> 3
        "스탠딩 니업","라잉 레그 레이즈","크런치" -> 4
        "니푸쉬업","사이드 런지","스탠딩 사이드 크런치","스텝 백워드 다이나믹 런지","스텝 포워드 다이나믹 런지","시저크로스","푸시업" -> 5
        else -> 4
    }

    init {
        val modelFile = loadModelFile(exerciseName)
        interpreter = Interpreter(modelFile)
    }

    private fun loadModelFile(exerciseName: String): MappedByteBuffer {
        val modelFileName = when (exerciseName) {
            "Y - Exercise" -> "Y - Exercise.tflite"
            "스탠딩 니업" -> "스탠딩 니업.tflite"
            "굿모닝" -> "굿모닝.tflite"
            "바이시클 크런치" -> "바이시클 크런치.tflite"
            "크로스 런지" -> "크로스 런지.tflite"
            "힙쓰러스트" -> "힙쓰러스트.tflite"
            "라잉 레그 레이즈" -> "라잉 레그 레이즈.tflite"
            "크런치" -> "크런치.tflite"
            "니푸쉬업" -> "니푸쉬업.tflite"
            "사이드 런지" -> "사이드 런지.tflite"
            "스탠딩 사이드 크런치" -> "스탠딩 사이드 크런치.tflite"
            "스텝 백워드 다이나믹 런지" -> "스텝 백워드 다이나믹 런지.tflite"
            "스텝 포워드 다이나믹 런지" -> "스텝 포워드 다이나믹 런지.tflite"
            "시저크로스" -> "시저크로스.tflite"
            "푸시업" -> "푸시업.tflite"
            else -> throw IllegalArgumentException("No model found for exercise: $exerciseName")
        }

        val assetFileDescriptor = context.assets.openFd(modelFileName)
        val fileInputStream = FileInputStream(assetFileDescriptor.fileDescriptor)
        val fileChannel = fileInputStream.channel
        val startOffset = assetFileDescriptor.startOffset
        val declaredLength = assetFileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    fun classify(frames: List<Pose>): ClassificationResult {
        if (frames.isEmpty()) return ClassificationResult(emptyList(), 0f)

        // 1. 프레임 보간 (20개)
        val interpolatedFrames = interpolateFrames(frames, MODEL_INPUT_FRAMES)

        // 2. 입력 버퍼 변환 (여기서 정규화가 수행됨)
        val inputBuffer = convertFramesToInputBuffer(interpolatedFrames)

        // 3. 출력 버퍼 준비
        val outputBuffer = Array(1) { FloatArray(MODEL_OUTPUT_CONDITIONS) }

        // 4. 추론 실행
        interpreter.run(inputBuffer, outputBuffer)

        // 5. 결과 파싱
        return parseOutput(outputBuffer[0])
    }

    private fun interpolateFrames(frames: List<Pose>, targetFrameCount: Int): List<Pose> {
        if (frames.size == targetFrameCount) return frames
        if (frames.size < 2) return frames

        val output = mutableListOf<Pose>()
        val totalLength = frames.size - 1

        for (i in 0 until targetFrameCount) {
            val position = i.toDouble() * totalLength / (targetFrameCount - 1)
            val lowerIndex = position.toInt()
            output.add(frames[lowerIndex])
        }
        return output
    }

    /**
     * 🔥 [새로 추가된 함수] 정규화 로직 (Python 코드와 동일)
     * 1. 엉덩이 중심을 (0,0,0)으로 이동
     * 2. 어깨 너비로 나누어 크기 통일
     */
    /**
     * ⬇️ [수정 완료] position -> position3D로 변경, Float/Double 형변환 추가
     */
    private fun normalizePose(pose: Pose): List<FloatArray> {
        val landmarks = pose.allPoseLandmarks

        val leftHip = landmarks.getOrNull(23)
        val rightHip = landmarks.getOrNull(24)
        val leftShoulder = landmarks.getOrNull(11)
        val rightShoulder = landmarks.getOrNull(12)

        if (leftHip == null || rightHip == null || leftShoulder == null || rightShoulder == null) {
            return List(LANDMARKS_COUNT) { floatArrayOf(0f, 0f, 0f) }
        }

        // 1. 힙 중심점 계산 (position3D 사용)
        val hipCenterX = (leftHip.position3D.x + rightHip.position3D.x) / 2
        val hipCenterY = (leftHip.position3D.y + rightHip.position3D.y) / 2
        val hipCenterZ = (leftHip.position3D.z + rightHip.position3D.z) / 2

        // 2. 어깨 너비 계산 (Double 형변환 후 계산)
        // position 대신 position3D를 사용하고, 계산 시 .toDouble()을 붙여줍니다.
        var shoulderDist = sqrt(
            (leftShoulder.position3D.x - rightShoulder.position3D.x).toDouble().pow(2) +
                    (leftShoulder.position3D.y - rightShoulder.position3D.y).toDouble().pow(2) +
                    (leftShoulder.position3D.z - rightShoulder.position3D.z).toDouble().pow(2)
        ).toFloat() // 마지막에 다시 Float로 변환

        if (shoulderDist < 0.0001f) shoulderDist = 1.0f

        // 3. 정규화 수행
        val normalizedList = ArrayList<FloatArray>()
        for (i in 0 until LANDMARKS_COUNT) {
            val lm = landmarks.getOrNull(i)
            if (lm != null) {
                // 여기도 position3D 사용
                val normX = (lm.position3D.x - hipCenterX) / shoulderDist
                val normY = (lm.position3D.y - hipCenterY) / shoulderDist
                val normZ = (lm.position3D.z - hipCenterZ) / shoulderDist
                normalizedList.add(floatArrayOf(normX, normY, normZ))
            } else {
                normalizedList.add(floatArrayOf(0f, 0f, 0f))
            }
        }
        return normalizedList
    }

    /**
     * 🔥 [수정됨] 정규화된 데이터를 ByteBuffer에 담음
     */
    private fun convertFramesToInputBuffer(frames: List<Pose>): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(MODEL_INPUT_FLOAT_SIZE * 4)
        byteBuffer.order(ByteOrder.nativeOrder())

        for (pose in frames) {
            // 날것의 pose를 정규화된 좌표 리스트로 변환
            val normalizedLandmarks = normalizePose(pose)

            for (point in normalizedLandmarks) {
                byteBuffer.putFloat(point[0]) // Normalized X
                byteBuffer.putFloat(point[1]) // Normalized Y
                byteBuffer.putFloat(point[2]) // Normalized Z
            }
        }

        byteBuffer.rewind()
        return byteBuffer
    }

    private fun parseOutput(output: FloatArray): ClassificationResult {
        val scoreString = output.joinToString(prefix = "[", postfix = "]") { String.format("%.2f", it) }
        Log.d("PoseClassifierScores", "$exerciseName Scores: $scoreString")
        val feedback = mutableListOf<String>()
        var correctConditions = 0
        val totalConditions = output.size

        val THRESHOLD = 0.5f

        when (exerciseName) {
            "Y - Exercise" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("양 팔 높이를 맞춰주세요.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("고개를 너무 숙였습니다. (경추 중립)")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("엄지손가락을 하늘 방향으로 해주세요.")
            }
            "스탠딩 니업" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("시선을 정면을 봐주세요.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("허리가 꺾이지 않게 척추를 중립하세요.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("무릎을 충분히 더 높이 올려주세요.")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("내리는 다리의 긴장을 유지하세요.")
            }
            "굿모닝" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("무릎 구부린채 고정.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("시선을 정면을 봐주세요.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
            }
            "니푸쉬업" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("이완시 팔꿈치 90도.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("가슴의 충분한 이동")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("손의 위치 가슴 중앙 여부.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("고개 젖힘/숙임 여부.")
            }
            "라잉 레그 레이즈" -> {
                if (output.getOrNull(0) ?: 0f >= 0.5f) correctConditions++ else feedback.add("허리 지면 고정.")
                if (output.getOrNull(1) ?: 0f >= 0.5f) correctConditions++ else feedback.add("허벅지와 종아리 각도 고정.")
                if (output.getOrNull(2) ?: 0f >= 0.5f) correctConditions++ else feedback.add("이완 시 다리 긴장유지.")
                if (output.getOrNull(3) ?: 0f >= 0.5f) correctConditions++ else feedback.add("고개 숙임 여부.")
            }
            "바이시클 크런치" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("허리 지면 고정.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("수축시 무릎 엉덩이 지남.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("견갑골이 지면으로부터 충분히올라옴.")
            }
            "사이드 런지" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("앞다리 무릎 각도 90도.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("몸통 발 무릎 방향 일치여부.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("뒤다리 무릎 각도 90도")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("상체의 과조한 숙임/젖힘 여부")
            }
            "스탠딩 사이드 크런치" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("시선 정면 유지.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("수축시 무릎과 팔꿈치가 충분히 가까움")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("무릎이 몸통 측면에서 올라오는지 여부.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("양 손이 머리 뒤에 위치")
            }
            "스텝 백워드 다이나믹 런지" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("앞다리 무릎 각도 90도.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("몸통 발 무릎 방향 일치여부.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("뒤다리 무릎 각도 90도")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("상체의 과조한 숙임/젖힘 여부")
            }
            "스텝 포워드 다이나믹 런지" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("앞다리 무릎 각도 90도.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("몸통 발 무릎 방향 일치여부.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("뒤다리 무릎 각도 90도")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("상체의 과조한 숙임/젖힘 여부")
            }
            "시저크로스" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("허리 지면 고정")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("수축 시 양무릎 교차")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("시선 배꼽 고정")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("다리와 지면 사이 적당한 거리.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("무릎 너무 굽히지 않음")
            }
            "크런치" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("허리 지면 고정")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("견갑골이 지면으로부터 충분히 올라옴")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("어깨반동 없음")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("이완시 긴장 유지.")
            }
            "크로스 런지" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("앞다리 무릎 각도 90도")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("몸통 앞발 앞무릎 방향 일치여부")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("상체 정면 균형잡기")
            }
            "푸쉬업" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("척추의 중립.")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("이완시 팔꿈치 90도.")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("가슴의 충분한 이동")
                if (output.getOrNull(3) ?: 0f >= 0.3f) correctConditions++ else feedback.add("손의 위치 가슴 중앙 여부.")
                if (output.getOrNull(4) ?: 0f >= 0.3f) correctConditions++ else feedback.add("고개 젖힘/숙임 여부.")
            }
            "힙쓰러스트" -> {
                if (output.getOrNull(0) ?: 0f >= 0.3f) correctConditions++ else feedback.add("수축시 무릎부터 어깨까지 일자")
                if (output.getOrNull(1) ?: 0f >= 0.3f) correctConditions++ else feedback.add("이완 시 긴장 유지")
                if (output.getOrNull(2) ?: 0f >= 0.3f) correctConditions++ else feedback.add("고개 들지 않기")
            }
        }

        val accuracy = if (totalConditions > 0) {
            correctConditions.toFloat() / totalConditions.toFloat()
        } else {
            0f
        }

        if(feedback.isEmpty()) {
            feedback.add("완벽한 자세입니다!")
        }

        return ClassificationResult(feedback, accuracy)
    }
}