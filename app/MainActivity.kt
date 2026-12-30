package com.example.voiceai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var tvStatus: TextView
    private val voiceAuth = VoiceAuthManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val btnPermission = Button(this).apply { text = "1. Accessibility ON Karein" }
        val btnEnroll = Button(this).apply { text = "2. Meri Aawaz Save Karein (Enroll)" }
        val btnListen = Button(this).apply { text = "3. Voice Command Dein" }
        tvStatus = TextView(this).apply {
            text = "Status: Locked (Pehle password bolein)"
            textSize = 16f
            setPadding(24, 24, 24, 24)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(btnPermission)
            addView(btnEnroll)
            addView(btnListen)
            addView(tvStatus)
        }
        setContentView(layout)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spokenText = matches?.get(0) ?: ""

                val isOwnerVoice = voiceAuth.verifySpeaker(ShortArray(0))

                val service = VoiceAccessibilityService.instance
                if (service != null) {
                    val reply = service.processSecureCommand(spokenText, isOwnerVoice)
                    tvStatus.text = "Aapne kaha: \"$spokenText\"\n\n$reply"
                } else {
                    Toast.makeText(this@MainActivity, "Pehle Accessibility Service ON karein", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onReadyForSpeech(params: Bundle?) { tvStatus.text = "Sun raha hoon..." }
            override fun onError(error: Int) { tvStatus.text = "Error: Dobara bolein" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        btnPermission.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnEnroll.setOnClickListener {
            voiceAuth.enrollOwnerVoice(ShortArray(0))
            Toast.makeText(this, "Aawaz enroll ho gayi (Demo mode)", Toast.LENGTH_SHORT).show()
        }

        btnListen.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("hi", "IN"))
            }
            speechRecognizer.startListening(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
    }
}
