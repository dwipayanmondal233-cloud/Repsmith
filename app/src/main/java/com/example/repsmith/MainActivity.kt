package com.example.repsmith

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setBackgroundColor(Color.parseColor("#0A0F14"))

        val title = TextView(this)
        title.text = "REPSMITH"
        title.textSize = 32f
        title.typeface = Typeface.MONOSPACE
        title.setTextColor(Color.parseColor("#00E5FF"))
        title.gravity = Gravity.CENTER

        val sub = TextView(this)
        sub.text = "Heating the forge..."
        sub.textSize = 16f
        sub.typeface = Typeface.MONOSPACE
        sub.setTextColor(Color.parseColor("#39FF88"))
        sub.gravity = Gravity.CENTER

        root.addView(title)
        root.addView(sub)
        setContentView(root)
    }
}