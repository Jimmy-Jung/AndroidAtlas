// JunyoungJung · 2026-12-17
package org.androidatlas.focus

import android.app.Activity
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FocusActivity : Activity() {
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private lateinit var request: AudioFocusRequest
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build())
            .setOnAudioFocusChangeListener { status.text = "포커스 변경 · $it" }
            .build()

        val gap = (resources.displayMetrics.density * 16).toInt()
        fun label(value: String, size: Float) = TextView(this).apply {
            text = value
            textSize = size
            gravity = Gravity.CENTER
            setTextColor(0xff132e42.toInt())
            setPadding(0, 0, 0, gap)
        }
        status = label("", 22f)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xffe0f5ed.toInt())
            setPadding(gap, gap, gap, gap)
            addView(label("FocusLab", 32f))
            addView(status)
            addView(label("음악 앱이 재생을 멈추는지 확인하세요.", 16f))
            addView(Button(context).apply {
                text = "포커스 반납하고 닫기"
                setOnClickListener { finish() }
            })
        })
    }

    override fun onResume() {
        super.onResume()
        status.text = if (audio.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            "오디오 포커스 획득" else "요청 거절"
    }

    override fun onPause() {
        audio.abandonAudioFocusRequest(request)
        super.onPause()
    }
}
