package com.example.repsmith

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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

object RuleCheck {

    private val rules = listOf(
        "Section order",
        "Minutes add up",
        "Empty section",
        "Equipment ticked",
        "Quiet mode",
        "Max 3 planche",
        "No repeats",
        "High load cap",
        "Go easier rounds",
        "Pain line",
        "Crash"
    )

    fun run(mine: Levels): String {
        val fails = HashMap<String, Int>()
        val sample = HashMap<String, String>()
        var total = 0

        fun bad(rule: String, why: String) {
            fails[rule] = (fails[rule] ?: 0) + 1
            if (!sample.containsKey(rule)) sample[rule] = why
        }

        val levelSets = listOf(
            mine,
            Levels(3, 2, 5, 0, 0, 0, 0),
            Levels(40, 20, 60, 15, 10, 10, 5)
        )

        val equipSets = listOf(
            listOf(true, true, true, true),
            listOf(true, false, true, true),
            listOf(false, false, false, false)
        )

        val list = ArrayList<Settings>()
        for (focus in 0..4) {
            for (min in listOf(30, 40, 50)) {
                for (q in listOf(false, true)) {
                    for (easy in listOf(false, true)) {
                        for (eq in equipSets) {
                            list.add(Settings(focus, min, eq[0], eq[1], eq[2], eq[3], q, easy))
                        }
                    }
                }
            }
        }

        for (lv in levelSets) {
            for (s in list) {
                for (rep in 1..3) {
                    total++
                    val tag = "focus ${s.focus}, ${s.minutes} min, quiet ${s.quiet}, easier ${s.easier}"
                    val quiet = s.quiet || s.focus == 3
                    val w: Workout
                    try {
                        w = Generator.forge(s, lv)
                    } catch (ex: Exception) {
                        bad("Crash", ex.toString() + "; " + tag)
                        continue
                    }

                    if (w.blocks.size != 5 ||
                        w.blocks[0].title != "Warm-up" ||
                        w.blocks[3].title != "Balance and core" ||
                        w.blocks[4].title != "Flexibility finisher"
                    ) {
                        bad("Section order", tag)
                    }

                    if (w.blocks.sumOf { it.minutes } != s.minutes) {
                        bad("Minutes add up", tag)
                    }

                    for (b in w.blocks) {
                        if (b.items.isEmpty()) bad("Empty section", b.title + "; " + tag)
                    }

                    val all = w.blocks.flatMap { it.items }

                    for (i in all) {
                        val e = i.ex
                        val ok = when (e.equip) {
                            Equip.NONE -> true
                            Equip.PARALLETTES -> s.parallettes
                            Equip.BAR -> s.bar
                            Equip.CHAIR -> s.chair
                            Equip.WALL -> s.wall
                        }
                        if (!ok) bad("Equipment ticked", e.name + "; " + tag)

                        if (quiet) {
                            if (!e.quietSafe ||
                                e.equip == Equip.PARALLETTES ||
                                e.equip == Equip.BAR ||
                                e.name.contains("kick-ups")
                            ) {
                                bad("Quiet mode", e.name + "; " + tag)
                            }
                        }
                    }

                    if (all.count { it.ex.planche } > 3) bad("Max 3 planche", tag)

                    if (all.map { it.ex.name }.toSet().size != all.size) bad("No repeats", tag)

                    if (w.blocks.size == 5) {
                        val st = w.blocks[2]
                        val high = st.items.count { it.ex.load == Load.HIGH }
                        if (high > maxOf(1, st.minutes / 5)) {
                            bad("High load cap", "$high high in ${st.minutes} min; $tag")
                        }
                        val wantRounds = if (s.easier) 2 else 3
                        if (st.rounds != wantRounds) bad("Go easier rounds", tag)
                    }

                    if (!w.toText().endsWith("Stop any exercise that causes sharp pain.")) {
                        bad("Pain line", tag)
                    }
                }
            }
        }

        val sb = StringBuilder()
        sb.append("Checked ").append(total).append(" workouts.\n\n")
        var failed = 0
        for (r in rules) {
            val n = fails[r] ?: 0
            if (n == 0) {
                sb.append("PASS  ").append(r).append("\n")
            } else {
                failed++
                sb.append("FAIL  ").append(r).append(" (").append(n).append("x)\n")
                sb.append("      e.g. ").append(sample[r]).append("\n")
            }
        }
        sb.append("\n")
        if (failed == 0) {
            sb.append("All rules hold.")
        } else {
            sb.append("$failed rule(s) broke. Copy this and paste it to me.")
        }
        return sb.toString()
    }
}

class RuleCheckActivity : Activity() {

    private var result = ""

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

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

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = TextView(this)
        title.text = "RULE CHECK"
        title.textSize = 26f
        title.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        title.setTextColor(Color.parseColor("#00E5FF"))
        title.gravity = Gravity.CENTER
        title.setPadding(0, 0, 0, dp(12))
        outer.addView(title)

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

        val body = TextView(this)
        body.textSize = 13f
        body.typeface = Typeface.MONOSPACE
        body.setTextColor(Color.parseColor("#E6F1F5"))
        card.addView(body)
        scroll.addView(card)
        outer.addView(scroll)

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(0, dp(12), 0, 0)
        val copy = btn("COPY", "#00E5FF")
        val back = btn("BACK", "#8FA3B0")
        bar.addView(copy)
        bar.addView(back)
        outer.addView(bar)

        copy.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Rule check", result))
            Toast.makeText(this, "Copied.", Toast.LENGTH_SHORT).show()
        }
        back.setOnClickListener { finish() }

        setContentView(outer)

        body.text = "Heating the forge..."
        try {
            result = RuleCheck.run(Store.loadLevels(this))
            body.text = result
        } catch (e: Exception) {
            result = "Forge failed. Blame the exercise library.\n" + e.toString()
            body.text = result
        }
    }
}