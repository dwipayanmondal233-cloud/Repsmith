package com.example.repsmith

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class LevelsActivity : Activity() {

    private val fields = ArrayList<EditText>()

    private val names = listOf(
        "Push-ups (reps)", "L-sit (seconds)", "Wall handstand (seconds)",
        "Free handstand (seconds)", "Tuck planche (seconds)",
        "Shrimp squat (reps)", "Pistol squat (reps)"
    )

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun tv(text: String, size: Float, color: String, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
        t.setTextColor(Color.parseColor(color))
        return t
    }

    private fun btn(text: String, fill: String): Button {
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

    private fun row(name: String, value: Int): LinearLayout {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        r.gravity = Gravity.CENTER_VERTICAL
        r.setPadding(0, dp(6), 0, dp(6))

        val t = tv(name, 14f, "#E6F1F5", false)
        t.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val e = EditText(this)
        e.inputType = InputType.TYPE_CLASS_NUMBER
        e.setText(value.toString())
        e.typeface = Typeface.MONOSPACE
        e.textSize = 16f
        e.gravity = Gravity.CENTER
        e.setTextColor(Color.parseColor("#39FF88"))
        e.setSelectAllOnFocus(true)
        val g = GradientDrawable()
        g.setColor(Color.parseColor("#0A0F14"))
        g.cornerRadius = dp(10).toFloat()
        g.setStroke(dp(1), Color.parseColor("#1E3A44"))
        e.background = g
        e.setPadding(dp(8), dp(6), dp(8), dp(6))
        e.layoutParams = LinearLayout.LayoutParams(dp(80), LinearLayout.LayoutParams.WRAP_CONTENT)

        fields.add(e)
        r.addView(t)
        r.addView(e)
        return r
    }

    private fun num(i: Int, fallback: Int): Int {
        val n = fields[i].text.toString().toIntOrNull() ?: fallback
        return n.coerceIn(0, 999)
    }

    private fun save() {
        val old = Store.loadLevels(this)
        Store.saveLevels(
            this,
            Levels(
                num(0, old.pushups), num(1, old.lsit), num(2, old.wallHs),
                num(3, old.freeHs), num(4, old.planche), num(5, old.shrimp),
                num(6, old.pistol)
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lv = Store.loadLevels(this)
        val vals = listOf(lv.pushups, lv.lsit, lv.wallHs, lv.freeHs, lv.planche, lv.shrimp, lv.pistol)

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = tv("MY LEVELS", 26f, "#00E5FF", true)
        title.gravity = Gravity.CENTER
        title.setPadding(0, 0, 0, dp(4))
        outer.addView(title)

        val sub = tv("Your best clean numbers. The generator starts slightly below them.", 12f, "#8FA3B0", false)
        sub.gravity = Gravity.CENTER
        sub.setPadding(0, 0, 0, dp(12))
        outer.addView(sub)

        val scroll = ScrollView(this)
        scroll.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(dp(14), dp(12), dp(14), dp(14))
        val g = GradientDrawable()
        g.setColor(Color.parseColor("#121A22"))
        g.cornerRadius = dp(16).toFloat()
        g.setStroke(dp(1), Color.parseColor("#1E3A44"))
        card.background = g
        for (i in names.indices) card.addView(row(names[i], vals[i]))
        scroll.addView(card)
        outer.addView(scroll)

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(0, dp(12), 0, 0)
        val saveBtn = btn("SAVE", "#39FF88")
        val back = btn("BACK", "#8FA3B0")
        bar.addView(saveBtn)
        bar.addView(back)
        outer.addView(bar)

        saveBtn.setOnClickListener {
            save()
            Toast.makeText(this, "Levels saved.", Toast.LENGTH_SHORT).show()
        }
        back.setOnClickListener {
            save()
            finish()
        }

        setContentView(outer)
    }
}