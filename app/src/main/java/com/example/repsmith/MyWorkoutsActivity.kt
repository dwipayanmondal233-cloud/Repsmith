package com.example.repsmith

import android.app.Activity
import android.app.AlertDialog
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

class MyWorkoutsActivity : Activity() {

    private lateinit var list: LinearLayout

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun tv(text: String, size: Float, color: String, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
        t.setTextColor(Color.parseColor(color))
        return t
    }

    private fun card(title: String): LinearLayout {
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.setPadding(dp(14), dp(12), dp(14), dp(14))
        val g = GradientDrawable()
        g.setColor(Color.parseColor("#121A22"))
        g.cornerRadius = dp(16).toFloat()
        g.setStroke(dp(1), Color.parseColor("#1E3A44"))
        c.background = g
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(0, 0, 0, dp(12))
        c.layoutParams = lp
        val h = tv(title, 15f, "#39FF88", true)
        h.setPadding(0, 0, 0, dp(4))
        c.addView(h)
        return c
    }

    private fun btn(text: String, fill: String, textColor: String, h: Int): Button {
        val b = Button(this)
        b.text = text
        b.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        b.textSize = 14f
        b.setTextColor(Color.parseColor(textColor))
        val g = GradientDrawable()
        g.setColor(Color.parseColor(fill))
        g.cornerRadius = dp(14).toFloat()
        b.background = g
        val lp = LinearLayout.LayoutParams(0, dp(h), 1f)
        lp.setMargins(dp(4), 0, dp(4), 0)
        b.layoutParams = lp
        return b
    }

    private fun render() {
        list.removeAllViews()
        val all = WorkoutStore.load(this)
        if (all.isEmpty()) {
            val c = card("NOTHING YET")
            c.addView(tv("Tap NEW WORKOUT to build your first list.", 13f, "#E6F1F5", false))
            list.addView(c)
            return
        }
        for ((idx, sw) in all.withIndex()) {
            val w = WorkoutStore.toWorkout(sw)
            val c = card(sw.name)
            c.addView(tv("${sw.items.size} exercises, about ${w.minutes} min", 12f, "#8FA3B0", false))

            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.setPadding(0, dp(10), 0, 0)
            val open = btn("OPEN", "#39FF88", "#0A0F14", 44)
            val del = btn("DELETE", "#8FA3B0", "#0A0F14", 44)
            row.addView(open)
            row.addView(del)
            c.addView(row)

            open.setOnClickListener {
                if (w.blocks.isEmpty()) {
                    Toast.makeText(this, "Its exercises were deleted.", Toast.LENGTH_SHORT).show()
                } else {
                    RunState.custom = w
                    val i = Intent(this, WorkoutActivity::class.java)
                    i.putExtra("custom", true)
                    startActivity(i)
                }
            }
            del.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Delete workout?")
                    .setMessage(sw.name)
                    .setPositiveButton("Delete") { _, _ ->
                        WorkoutStore.remove(this, idx)
                        render()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            list.addView(c)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = tv("MY WORKOUTS", 26f, "#00E5FF", true)
        title.gravity = Gravity.CENTER
        title.setPadding(0, 0, 0, dp(12))
        outer.addView(title)

        val scroll = ScrollView(this)
        scroll.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        scroll.addView(list)
        outer.addView(scroll)

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(0, dp(12), 0, 0)
        val newBtn = btn("NEW WORKOUT", "#39FF88", "#0A0F14", 52)
        val back = btn("BACK", "#00E5FF", "#0A0F14", 52)
        bar.addView(newBtn)
        bar.addView(back)
        outer.addView(bar)

        newBtn.setOnClickListener {
            startActivity(Intent(this, WorkoutBuilderActivity::class.java))
        }
        back.setOnClickListener { finish() }

        outer.addView(Nav.bar(this, "history"))
        setContentView(outer)
    }

    override fun onResume() {
        super.onResume()
        render()
    }
}