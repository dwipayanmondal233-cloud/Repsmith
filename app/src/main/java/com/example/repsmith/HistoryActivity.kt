package com.example.repsmith

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : Activity() {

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
        val h = tv(title, 14f, "#00E5FF", true)
        h.setPadding(0, 0, 0, dp(6))
        c.addView(h)
        return c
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessions = History.load(this)

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = tv("HISTORY", 26f, "#00E5FF", true)
        title.gravity = Gravity.CENTER
        title.setPadding(0, 0, 0, dp(12))
        outer.addView(title)

        val scroll = ScrollView(this)
        scroll.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        scroll.addView(list)
        outer.addView(scroll)

        if (sessions.isEmpty()) {
            val c = card("NOTHING YET")
            c.addView(tv("Finish a run to log your first workout.", 14f, "#E6F1F5", false))
            list.addView(c)
        } else {
            val best = LinkedHashMap<String, Int>()
            val cnt = HashMap<String, Int>()
            val hold = HashMap<String, Boolean>()
            for (s in sessions) {
                for (e in s.entries) {
                    best[e.name] = maxOf(best[e.name] ?: 0, e.value)
                    cnt[e.name] = (cnt[e.name] ?: 0) + 1
                    hold[e.name] = e.hold
                }
            }

            val pc = card("PROGRESS (best per exercise)")
            if (best.isEmpty()) {
                pc.addView(tv("No sets logged yet.", 14f, "#E6F1F5", false))
            }
            for (name in best.keys.sorted()) {
                val unit = if (hold[name] == true) "s" else " reps"
                val line = tv(name, 14f, "#E6F1F5", false)
                line.setPadding(0, dp(4), 0, 0)
                pc.addView(line)
                pc.addView(
                    tv("  best ${best[name]}$unit, ${cnt[name]} sets logged", 13f, "#39FF88", false)
                )
            }
            list.addView(pc)

            val fmt = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())
            val shown = sessions.take(30)
            val wc = card("PAST WORKOUTS (last ${shown.size})")
            for (s in shown) {
                val l1 = tv(fmt.format(Date(s.time)), 13f, "#8FA3B0", false)
                l1.setPadding(0, dp(8), 0, 0)
                wc.addView(l1)
                wc.addView(tv("${s.title}, ${s.minutes} min", 14f, "#E6F1F5", true))
                wc.addView(tv("${s.entries.size} sets logged", 13f, "#39FF88", false))
            }
            list.addView(wc)
        }

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(0, dp(12), 0, 0)
        val clear = btn("CLEAR", "#8FA3B0")
        val back = btn("BACK", "#00E5FF")
        row.addView(clear)
        row.addView(back)
        outer.addView(row)

        clear.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear history?")
                .setMessage("This deletes all logged workouts on this phone.")
                .setPositiveButton("Clear") { _, _ ->
                    History.clear(this)
                    recreate()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        back.setOnClickListener { finish() }

        outer.addView(Nav.bar(this, "history"))
        setContentView(outer)
    }
}