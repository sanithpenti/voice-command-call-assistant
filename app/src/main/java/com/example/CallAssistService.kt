package com.example.callassist

import android.annotation.SuppressLint
import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.*
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.telecom.TelecomManager
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import kotlin.math.abs
import kotlin.math.sqrt

@Suppress("DEPRECATION")
@SuppressLint("MissingPermission")
class CallAssistService : Service(), SensorEventListener {
    private val tag = "CallAssist"
    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var ringing = false
    private var lastMoved = 0L

    private val answerCommands = setOf(
        "answer", "answer the call", "pick up", "pick up the call",
        "accept", "accept the call"
    )
    private val rejectCommands = setOf(
        "reject", "reject the call", "decline", "decline the call",
        "cut the call", "hang up"
    )

    private val phone = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, number: String?) {
            if (state == TelephonyManager.CALL_STATE_RINGING) {
                if (!ringing) { ringing = true; startSensor(); main.postDelayed({ listen() }, 1500) }
            } else stopAll()
        }
    }

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("call", "Call Assistant", NotificationManager.IMPORTANCE_LOW)
        )
        val note = Notification.Builder(this, "call")
            .setContentTitle("Call Assistant active")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
        if (Build.VERSION.SDK_INT >= 30)
            startForeground(1, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        else startForeground(1, note)
        getSystemService(TelephonyManager::class.java)
            .listen(phone, PhoneStateListener.LISTEN_CALL_STATE)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_NOT_STICKY
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        getSystemService(TelephonyManager::class.java)
            .listen(phone, PhoneStateListener.LISTEN_NONE)
        stopAll()
        super.onDestroy()
    }

    private fun startSensor() {
        val sm = getSystemService(SensorManager::class.java)
        sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sm.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onSensorChanged(e: SensorEvent) {
        val (x, y, z) = e.values
        if (abs(sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH) > 1.5f)
        {
            lastMoved = SystemClock.elapsedRealtime()
            if (ringing && recognizer != null) {
                Log.d(tag, "Moving: mic off")
                recognizer?.destroy()
                recognizer = null
                retry()
            }
        }
    }

    private fun isStill() = SystemClock.elapsedRealtime() - lastMoved > 2000

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun listen() {
        if (!ringing || !SpeechRecognizer.isRecognitionAvailable(this)) return
        if (!isStill()) { retry(); return }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(speech)
            startListening(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            )
        }
    }

    private fun stopAll() {
        ringing = false
        main.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
        getSystemService(SensorManager::class.java).unregisterListener(this)
    }

    private fun retry() {
        main.removeCallbacksAndMessages(null)
        main.postDelayed({ listen() }, 500)
    }

    private val speech = object : RecognitionListener {
        override fun onResults(b: Bundle?) {
            if (!ringing) return
            val heard = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()?.lowercase()?.trim()
            val telecom = getSystemService(TelecomManager::class.java)
            val still = isStill()
            Log.d(tag, "Heard: $heard, still: $still")
            when {
                heard in answerCommands && still -> { telecom.acceptRingingCall(); stopAll() }
                heard in rejectCommands && Build.VERSION.SDK_INT >= 28 -> {
                    telecom.endCall(); stopAll()
                }
                else -> retry()
            }
        }
        override fun onError(error: Int) { Log.d(tag, "Speech error $error"); retry() }
        override fun onReadyForSpeech(p: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rms: Float) {}
        override fun onBufferReceived(buf: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(b: Bundle?) {}
        override fun onEvent(type: Int, p: Bundle?) {}
    }
}