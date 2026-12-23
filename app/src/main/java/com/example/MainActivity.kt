package com.example.callassist

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val required = listOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ANSWER_PHONE_CALLS
    )

    private val launcher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (missing().none { it in required }) startAssist()
            else Toast.makeText(this, "Permissions are required", Toast.LENGTH_LONG).show()
        }

    private fun missing(): List<String> {
        val all = if (Build.VERSION.SDK_INT >= 33)
            required + Manifest.permission.POST_NOTIFICATIONS else required
        return all.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = TextView(this).apply {
            text = "When a call rings, say \"answer\" or \"reject\"."
            gravity = Gravity.CENTER
        }
        val start = Button(this).apply {
            text = "Start Call Assistant"
            setOnClickListener {
                val m = missing()
                if (m.isEmpty()) startAssist() else launcher.launch(m.toTypedArray())
            }
        }
        val stop = Button(this).apply {
            text = "Stop"
            setOnClickListener {
                stopService(Intent(this@MainActivity, CallAssistService::class.java))
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            addView(info); addView(start); addView(stop)
        })
    }

    private fun startAssist() {
        ContextCompat.startForegroundService(this, Intent(this, CallAssistService::class.java))
        Toast.makeText(this, "Call Assistant is active", Toast.LENGTH_SHORT).show()
    }
}
