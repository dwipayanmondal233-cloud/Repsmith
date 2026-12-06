package com.example.repsmith

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class WorkoutActivity : Activity() {

    private lateinit var head: TextView
    private lateinit var body: TextView
    private var currentText = ""
    private var current: Workout? = null

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun button(text: String, fill: String): Button {
        val b = Button(this)
        b.text = text
        b.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        b.textSize = 15f
        b.setTextColor(Color.parseColor("#0A0F14"))
        val g = GradientDrawable()
        g.setColor(Color.parseColor(fill))
        g.cornerRadius = dp(16).toFloat()
        b.background = g
        val lp = LinearLayout.LayoutParams(0, dp(52), 1f)
        lp.setMargins(dp(4), 0, dp(4), 0)
        b.layoutParams = lp
        return b
    }

    private fun buttonRow(top: Int): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(0, dp(top), 0, 0)
        return row
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#0A0F14"))
        root.setPadding(dp(14), dp(30), dp(14), dp(16))

        head = TextView(this)
        head.textSize = 16f
        head.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        head.setTextColor(Color.parseColor("#39FF88"))
        head.gravity = Gravity.CENTER
        head.setPadding(0, 0, 0, dp(10))
        root.addView(head)

        val scroll = ScrollView(this)
        scroll.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(dp(14), dp(14), dp(14), dp(14))
        val g = GradientDrawable()
        g.setColor(Color.parseColor("#121A22"))
        g.cornerRadius = dp(16).toFloat()
        g.setStroke(dp(1), Color.parseColor("#1E3A44"))
        card.background = g

        body = TextView(this)
        body.textSize = 14f
        body.typeface = Typeface.MONOSPACE
        body.setTextColor(Color.parseColor("#E6F1F5"))
        body.setLineSpacing(0f, 1.1f)
        card.addView(body)
        scroll.addView(card)
        root.addView(scroll)

        val row0 = buttonRow(12)
        val start = button("START", "#39FF88")
        row0.addView(start)
        root.addView(row0)

        val row1 = buttonRow(8)
        val copy = button("COPY TEXT", "#00E5FF")
        val share = button("SHARE", "#00E5FF")
        row1.addView(copy)
        row1.addView(share)
        root.addView(row1)

        val row2 = buttonRow(8)
        val reforge = button("RE-FORGE", "#39FF88")
        val back = button("BACK", "#8FA3B0")
        row2.addView(reforge)
        row2.addView(back)
        root.addView(row2)

        start.setOnClickListener { startRun() }
        copy.setOnClickListener { copyText() }
        share.setOnClickListener { shareText() }
        reforge.setOnClickListener { forge() }
        back.setOnClickListener { finish() }

        setContentView(root)
        forge()
    }

    private fun startRun() {
        val w = current ?: return
        RunState.workout = w
        startActivity(Intent(this, RunActivity::class.java))
    }

    private fun copyText() {
        if (currentText.isEmpty()) return
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Repsmith workout", currentText))
        Toast.makeText(this, "Copied.", Toast.LENGTH_SHORT).show()
    }

    private fun shareText() {
        if (currentText.isEmpty()) return
        val i = Intent(Intent.ACTION_SEND)
        i.type = "text/plain"
        i.putExtra(Intent.EXTRA_SUBJECT, "My Repsmith workout")
        i.putExtra(Intent.EXTRA_TEXT, currentText)
        startActivity(Intent.createChooser(i, "Share workout"))
    }

    private fun forge() {
        head.text = "Heating the forge..."
        try {
            val cw = RunState.custom
            val w = if (intent.getBooleanExtra("custom", false) && cw != null) cw
            else Generator.forge(Store.loadSettings(this), Store.loadLevels(this))
            current = w
            currentText = w.toText()
            body.text = currentText
            head.text = "Workout forged."
        } catch (e: Exception) {
            current = null
            currentText = ""
            body.text = ""
            head.text = "Forge failed. Blame the exercise library."
        }
    }
}