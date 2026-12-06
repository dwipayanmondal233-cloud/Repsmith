package com.example.repsmith

import android.app.Activity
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

class HelpActivity : Activity() {

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun tv(text: String, size: Float, color: String, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
        t.setTextColor(Color.parseColor(color))
        return t
    }

    private fun card(title: String, lines: List<String>): LinearLayout {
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
        for (l in lines) {
            val t = tv(l, 13f, "#E6F1F5", false)
            t.setPadding(0, dp(4), 0, dp(4))
            c.addView(t)
        }
        return c
    }

    private fun btn(text: String, fill: String, textColor: String): Button {
        val b = Button(this)
        b.text = text
        b.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        b.textSize = 15f
        b.setTextColor(Color.parseColor(textColor))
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

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = tv("HELP", 26f, "#00E5FF", true)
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

        list.addView(
            card(
                "READ THIS FIRST",
                listOf(
                    "Repsmith is a rule-based generator. It is not a real coach and not AI.",
                    "It cannot see your form or your pain.",
                    "It gives general fitness lists, not medical advice.",
                    "Stop any exercise that causes sharp pain.",
                    "The lists are only as good as the exercise library and the rules."
                )
            )
        )

        list.addView(
            card(
                "HOW IT WORKS",
                listOf(
                    "1. Pick focus, length and equipment on Home.",
                    "2. Set your levels. The app starts slightly below your best.",
                    "3. Tap FORGE WORKOUT. Tap RE-FORGE for a different list.",
                    "4. Tap START for run mode with timers, beeps and spoken cues.",
                    "5. After a run, answer \"Did you hit every target?\" to raise your levels.",
                    "Quiet mode: no jumping, no kick-ups, no parallettes or bar, no beeps or voice.",
                    "Go easier: one round less and about 20 percent lower targets."
                )
            )
        )

        list.addView(
            card(
                "INSTALL PROBLEMS AND FIXES",
                listOf(
                    "\"App blocked\" by Play Protect: Play Store, profile, Play Protect, gear, turn off scanning, install, turn it back on.",
                    "\"App not installed\" when updating: uninstall the old version first. The debug signature changes.",
                    "Permission popup does not show: overlays from other apps block it. Stop them first.",
                    "Timers get killed in the background: set Battery to Unrestricted for Repsmith."
                )
            )
        )

        list.addView(
            card(
                "HONEST LIMITS",
                listOf(
                    "iPhone is not covered. This is an Android app.",
                    "Spoken cues depend on your phone's text-to-speech voices.",
                    "Everything stays on this phone. No accounts, no uploads, no analytics.",
                    "Section minutes come from a fixed plan, not a real clock. Your session may run a little long or short.",
                    "The app is shared by a GitHub release link, not the Play Store."
                )
            )
        )

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(0, dp(12), 0, 0)
        val check = btn("RULE CHECK", "#1E3A44", "#00E5FF")
        val back = btn("BACK", "#00E5FF", "#0A0F14")
        bar.addView(check)
        bar.addView(back)
        outer.addView(bar)

        check.setOnClickListener {
            startActivity(Intent(this, RuleCheckActivity::class.java))
        }
        back.setOnClickListener { finish() }

       outer.addView(Nav.bar(this, "history"))
        setContentView(outer)
    }
}