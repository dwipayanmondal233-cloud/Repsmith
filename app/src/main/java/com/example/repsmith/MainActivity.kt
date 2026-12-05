package com.example.repsmith

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private fun line(text: String, size: Float, color: String): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.typeface = Typeface.MONOSPACE
        t.setTextColor(Color.parseColor(color))
        t.gravity = Gravity.CENTER
        return t
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setBackgroundColor(Color.parseColor("#0A0F14"))

        root.addView(line("REPSMITH", 32f, "#00E5FF"))
        root.addView(line("Library loaded: ${Library.all.size} exercises", 16f, "#39FF88"))

        for (s in Section.values()) {
            val n = Library.all.count { it.section == s }
            root.addView(line("${s.name}: $n", 14f, "#8FA3B0"))
        }

        setContentView(root)
    }
}