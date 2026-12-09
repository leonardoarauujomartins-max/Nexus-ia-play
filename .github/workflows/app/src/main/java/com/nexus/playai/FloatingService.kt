
package com.nexus.playai

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatingService : Service() {

    private lateinit var window: WindowManager
    private var bubble: View? = null
    private var panel: LinearLayout? = null
    private var paused = false

    override fun onCreate() {
        super.onCreate()

        val channel = "nexus_channel"

        if (Build.VERSION.SDK_INT >= 26) {
            val notificationChannel = NotificationChannel(
                channel,
                "NEXUS PLAY AI",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(notificationChannel)
        }

        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channel)
                .setContentTitle("NEXUS PLAY AI")
                .setContentText("Controles flutuantes ativos")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()
        } else {
            Notification.Builder(this)
                .setContentTitle("NEXUS PLAY AI")
                .setContentText("Controles ativos")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()
        }

        startForeground(1, notification)

        window = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
    }

    private fun params(): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= 26)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 250
        }
    }

    private fun createBubble() {
        val button = Button(this)
        button.text = "N"
        button.textSize = 22f
        button.setTextColor(Color.WHITE)
        button.setBackgroundColor(Color.rgb(0, 160, 220))

        bubble = button
        window.addView(button, params())

        button.setOnClickListener {
            if (panel == null) {
                showPanel()
            } else {
                closePanel()
            }
        }
    }

    private fun showPanel() {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(18, 18, 18, 18)
        box.setBackgroundColor(Color.rgb(15, 25, 42))

        val title = TextView(this)
        title.text = "NEXUS PLAY AI"
        title.textSize = 18f
        title.setTextColor(Color.CYAN)

        val status = TextView(this)
        status.text = "Assistente ativo"
        status.setTextColor(Color.WHITE)

        val pause = Button(this)
        pause.text = "PAUSAR"

        pause.setOnClickListener {
            paused = !paused
            pause.text = if (paused) "CONTINUAR" else "PAUSAR"
            status.text = if (paused) "Em pausa" else "Assistente ativo"
        }

        val close = Button(this)
        close.text = "FECHAR PAINEL"
        close.setOnClickListener {
            closePanel()
        }

        val stop = Button(this)
        stop.text = "ENCERRAR NEXUS"
        stop.setOnClickListener {
            stopSelf()
        }

        box.addView(title)
        box.addView(status)
        box.addView(pause)
        box.addView(close)
        box.addView(stop)

        panel = box
        window.addView(box, params())
    }

    private fun closePanel() {
        panel?.let {
            window.removeView(it)
        }
        panel = null
    }

    override fun onDestroy() {
        closePanel()
        bubble?.let {
            window.removeView(it)
        }
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
