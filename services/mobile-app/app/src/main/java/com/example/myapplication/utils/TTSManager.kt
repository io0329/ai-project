package com.example.myapplication.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TTSManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        // TTS 엔진 초기화
        tts = TextToSpeech(context, this)
    }

    /** TTS 엔진 초기화 완료 시 호출됨 */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // 1. 한국어 설정
            val result = tts?.setLanguage(Locale.KOREAN)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "한국어를 지원하지 않습니다.")
            } else {
                // 2. 초기화 성공
                isInitialized = true
                Log.i("TTS", "TTS 엔진 초기화 성공")
            }
        } else {
            Log.e("TTS", "TTS 엔진 초기화 실패")
        }
    }

    /**
     * 텍스트를 음성으로 변환하여 출력
     * @param text 음성으로 말할 텍스트
     */
    fun speak(text: String) {
        if (isInitialized) {
            // QUEUE_FLUSH: 이전에 말하던 내용이 있다면 즉시 중단하고 새 텍스트를 말함
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    /**
     * Activity/Fragment가 종료될 때 TTS 리소스 해제
     */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        isInitialized = false
    }
}