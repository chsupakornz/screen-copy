package com.example.screencopy

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ScreenCopyAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: ScreenCopyAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // ไม่ต้องทำอะไรที่นี่ — เราจะอ่านข้อความก็ต่อเมื่อกดปุ่มลอย
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun copyCurrentScreenText() {
        val root = rootInActiveWindow
        val texts = LinkedHashSet<String>()

        if (root != null) {
            collectText(root, texts)
        }

        val copiedText = texts.joinToString("\n").trim()

        if (copiedText.isBlank()) {
            Toast.makeText(this, "ไม่พบข้อความบนหน้าจอ", Toast.LENGTH_SHORT).show()
            return
        }

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ข้อความจากหน้าจอ", copiedText))

        Toast.makeText(
            this,
            "คัดลอกข้อความแล้ว (${copiedText.length} ตัวอักษร)",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun collectText(node: AccessibilityNodeInfo?, out: LinkedHashSet<String>) {
        if (node == null) return

        val text = node.text?.toString()?.trim()
        if (!text.isNullOrBlank()) {
            out.add(text)
        } else {
            val description = node.contentDescription?.toString()?.trim()
            if (!description.isNullOrBlank()) {
                out.add(description)
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            collectText(child, out)
            child?.recycle()
        }
    }
}
