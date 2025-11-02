package com.example.myapplication.analysis.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.mlkit.vision.pose.Pose

@Composable
fun PoseOverlay(
    modifier: Modifier = Modifier,
    pose: Pose,
    imageWidth: Int,    // ⬅️ 카메라 프레임의 실제 너비
    imageHeight: Int,   // ⬅️ 카메라 프레임의 실제 높이
    isFlipped: Boolean  // ⬅️ 전면(true) / 후면(false) 카메라 여부
) {
    val context = LocalContext.current

    // GraphicOverlay 인스턴스를 한 번만 생성
    val graphicOverlay = remember { GraphicOverlay(context, null) }

    // Pose 객체 또는 카메라 정보가 업데이트될 때마다 GraphicOverlay 업데이트
    LaunchedEffect(pose, imageWidth, imageHeight, isFlipped) {
        graphicOverlay.clear()

        // ⬇️ 좌표 변환을 위해 실제 이미지 크기와 플립 여부 설정 (필수)
        graphicOverlay.setImageSourceInfo(
            imageWidth,
            imageHeight,
            isFlipped
        )

        // PoseGraphic을 생성하여 GraphicOverlay에 추가 (실제 뼈대 그리기)
        graphicOverlay.add(
            PoseGraphic(
                graphicOverlay,
                pose,
                showInFrameLikelihood = false,
                visualizeZ = false,
                rescaleZForVisualization = false,
                poseClassification = emptyList() // ⬅️ 분류 기능 껐음
            )
        )
        graphicOverlay.postInvalidate() // 다시 그리도록 요청
    }

    // Compose 화면에 GraphicOverlay 표시
    AndroidView(
        factory = { graphicOverlay },
        modifier = modifier.fillMaxSize()
    )
}