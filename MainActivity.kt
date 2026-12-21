package com.example.jarvisai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var status: TextView
    private lateinit var orb: TextView
    private lateinit var toggle: Button
    private var listening = false
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(4, 8, 16)
        window.navigationBarColor = Color.rgb(4, 8, 16)
        tts = TextToSpeech(this, this)
        buildInterface()

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Reconhecimento de voz indisponível neste aparelho."
        } else {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(listener)
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 100)
        }
    }

    private fun buildInterface() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(4, 8, 16))
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 28f
            letterSpacing = 0.22f
            setTextColor(Color.rgb(105, 210, 255))
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        page.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "JUST A RATHER VERY INTELLIGENT SYSTEM"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(105, 139, 165))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 38)
        }
        page.addView(subtitle, matchWrap())

        orb = TextView(this).apply {
            text = "J"
            textSize = 58f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(35, 178, 255), Color.rgb(7, 44, 110), Color.rgb(5, 15, 40))
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(3, Color.rgb(88, 205, 255))
            }
                setShadowLayer(28f, 0f, 0f, Color.rgb(0, 130, 255))
        }
        val orbHolder = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(orb, LinearLayout.LayoutParams(230, 230))
        }
        page.addView(orbHolder, LinearLayout.LayoutParams(-1, 260))

        status = TextView(this).apply {
            text = "Toque em INICIAR e diga “JARVIS”."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(190, 215, 235))
            setPadding(12, 24, 12, 28)
        }
        page.addView(status, matchWrap())

        toggle = Button(this).apply {
            text = "INICIAR"
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.rgb(0, 105, 190))
                cornerRadius = 24f
            }
            setOnClickListener {
                if (listening) stopListening() else startListening()
            }
        }
        page.addView(toggle, LinearLayout.LayoutParams(-1, 58))

        val note = TextView(this).apply {
            text = "Protótipo de voz • A escuta funciona enquanto o app estiver aberto"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(105, 130, 150))
            setPadding(8, 24, 8, 0)
        }
        page.addView(note, matchWrap())
        setContentView(page)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 100)
            return
        }
        listening = true
        toggle.text = "PARAR"
        status.text = "Estou ouvindo. Diga “JARVIS”..."
        listenOnce()
    }

    private fun stopListening() {
        listening = false
        recognizer?.cancel()
        toggle.text = "INICIAR"
        status.text = "Em espera. Toque em INICIAR para ativar."
        orb.alpha = 1f
    }

    private fun listenOnce() {
        if (!listening) return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try {
            recognizer?.startListening(intent)
            orb.alpha = 0.85f
        } catch (_: Exception) {
            status.text = "Não consegui iniciar o microfone. Tente novamente."
            listening = false
            toggle.text = "INICIAR"
        }
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            status.text = "Estou ouvindo. Diga “JARVIS”..."
        }
        override fun onBeginningOfSpeech() { orb.alpha = 1f }
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onError(error: Int) {
            if (listening) orb.postDelayed({ listenOnce() }, 450)
        }
        override fun onResults(results: Bundle?) {
            val said = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull().orEmpty()
            handleSpeech(said)
            if (listening) orb.postDelayed({ listenOnce() }, 700)
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    private fun handleSpeech(raw: String) {
        val text = raw.lowercase(Locale("pt", "BR")).trim()
        if (text.isBlank()) return
        if (text.contains("jarvis")) {
            val command = text.substringAfter("jarvis").trim(' ', ',', '.', '!', '?')
            speak("Às suas ordens, senhor.")
            status.text = if (command.isBlank()) {
                "Às suas ordens, senhor. Pode falar."
            } else {
                "Você: $raw\n\nJARVIS: Às suas ordens, senhor. (Conecte uma API de IA para respostas abertas.)"
            }
        } else if (status.text.contains("Pode falar")) {
            status.text = "Você: $raw\n\nAinda preciso ser conectado a um serviço de inteligência artificial para responder perguntas livremente."
            speak("Ainda preciso ser conectado a um serviço de inteligência artificial para responder a essa pergunta.")
        }
    }

    private fun speak(message: String) {
        if (ttsReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val locale = Locale("pt", "BR")
            val available = tts?.setLanguage(locale) ?: TextToSpeech.LANG_MISSING_DATA
            ttsReady = available != TextToSpeech.LANG_MISSING_DATA &&
                    available != TextToSpeech.LANG_NOT_SUPPORTED
            if (ttsReady) tts?.setSpeechRate(0.92f)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            status.text = "Permissão concedida. Toque em INICIAR."
        } else if (requestCode == 100) {
            status.text = "A permissão do microfone é necessária para usar a voz."
        }
    }

    override fun onDestroy() {
        listening = false
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
