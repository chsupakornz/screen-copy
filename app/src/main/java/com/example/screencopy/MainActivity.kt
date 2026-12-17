package com.example.screencopy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private companion object {
        const val REQUEST_POST_NOTIFICATIONS = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "หาแอป \"จับข้อความหน้าจอ\" แล้วเปิดสวิตช์ครับ", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnOverlayPermission).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
            Toast.makeText(this, "อนุญาตให้แสดงทับแอปอื่นครับ", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnStartOverlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "กรุณากดปุ่ม \"เปิดสิทธิ์ปุ่มลอย\" ก่อนครับ", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_POST_NOTIFICATIONS
                )
            }

            startOverlayService()
            Toast.makeText(this, "เปิดปุ่มลอยแล้วครับ", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnStopOverlay).setOnClickListener {
            stopService(Intent(this, OverlayService::class.java))
            Toast.makeText(this, "ปิดปุ่มลอยแล้วครับ", Toast.LENGTH_SHORT).show()
        }

        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val statusText = findViewById<TextView>(R.id.statusText)
        val accessibilityOn = ScreenCopyAccessibilityService.instance != null
        val overlayOn = Settings.canDrawOverlays(this)

        statusText.text = buildString {
            append("สิทธิ์อ่านข้อความ: ")
            append(if (accessibilityOn) "เปิดแล้ว ✅" else "ยังไม่เปิด ❌")
            append("\n")
            append("สิทธิ์ปุ่มลอย: ")
            append(if (overlayOn) "เปิดแล้ว ✅" else "ยังไม่เปิด ❌")
        }
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
