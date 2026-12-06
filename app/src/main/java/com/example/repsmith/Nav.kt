package com.example.repsmith

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

object Nav {

    private val keys = listOf("home", "workouts", "exercises", "history", "help")
    private val names = listOf("HOME", "WORKOUTS", "EXERCISES", "HISTORY", "HELP")

    private fun target(k: String): Class<*> = when (k) {
        "workouts" -> MyWorkoutsActivity::class.java
        "exercises" -> CustomExercisesActivity::class.java
        "history" -> HistoryActivity::class.java
        "help" -> HelpActivity::class.java
        else -> MainActivity::class.java
    }

    fun bar(a: Activity, current: String): View {
        val d = a.resources.displayMetrics.density

        val row = LinearLayout(a)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding((4 * d).toInt(), (4 * d).toInt(), (4 * d).toInt(), (4 * d).toInt())
        val bg = GradientDrawable()
        bg.setColor(Color.parseColor("#121A22"))
        bg.cornerRadius = 18 * d
        bg.setStroke((1 * d).toInt(), Color.parseColor("#1E3A44"))
        row.background = bg
        val rlp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        rlp.setMargins(0, (8 * d).toInt(), 0, 0)
        row.layoutParams = rlp

        for (i in keys.indices) {
            val k = keys[i]
            val active = k == current
            val t = TextView(a)
            t.text = names[i]
            t.textSize = 10f
            t.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            t.gravity = Gravity.CENTER
            t.setPadding(0, (12 * d).toInt(), 0, (12 * d).toInt())
            t.setTextColor(Color.parseColor(if (active) "#00E5FF" else "#8FA3B0"))
            if (active) {
                val g = GradientDrawable()
                g.setColor(Color.parseColor("#1E3A44"))
                g.cornerRadius = 14 * d
                t.background = g
            }
            t.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            t.setOnClickListener {
                if (k != current) {
                    if (k == "home") {
                        a.finish()
                    } else {
                        a.startActivity(Intent(a, target(k)))
                        if (current != "home") a.finish()
                    }
                }
            }
            row.addView(t)
        }
        return row
    }
}