
package com.nexus.playai

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(35, 70, 35, 35)
        layout.setBackgroundColor(0xFF080D18.toInt())

        val title = TextView(this)
        title.text = "NEXUS PLAY AI"
        title.textSize = 28f
        title.setTextColor(0xFF00D9FF.toInt())

        val info = TextView(this)
        info.text = "Sua inteligência artificial para jogos."
        info.textSize = 16f
        info.setTextColor(-1)

        val start = Button(this)
        start.text = "ATIVAR BOLINHA"

        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
                Toast.makeText(
                    this,
                    "Ative Permitir sobre outros apps e volte aqui.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                val service = Intent(this, FloatingService::class.java)
                if (Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(service)
                } else {
                    startService(service)
                }
            }
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(start)

        setContentView(layout)
    }
}
