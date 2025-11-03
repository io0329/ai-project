package com.example.myapplication.analysis.feedback

/**
 * AI 모델의 최종 평가 결과를 담는 데이터 클래스
 * @param feedbackMessages UI에 표시할 피드백 문자열 리스트
 * @param accuracy (0.0 ~ 1.0 사이의 정확도 값)
 */
data class ClassificationResult(
    val feedbackMessages: List<String>,
    val accuracy: Float // 0.0f (0%) ~ 1.0f (100%)
)