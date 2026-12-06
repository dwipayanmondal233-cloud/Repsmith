package com.example.repsmith

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private val cCyan = "#00E5FF"
    private val cGreen = "#39FF88"
    private val cGrey = "#8FA3B0"
    private val cText = "#E6F1F5"

    private lateinit var focusGroup: RadioGroup
    private lateinit var minutesGroup: RadioGroup
    private lateinit var cbParallettes: CheckBox
    private lateinit var cbBar: CheckBox
    private lateinit var cbChair: CheckBox
    private lateinit var cbWall: CheckBox
    private lateinit var swQuiet: Switch
    private lateinit var swEasier: Switch
    private lateinit var status: TextView
    private val levelFields = ArrayList<EditText>()

    private val focusNames = listOf(
        "Push + handstand", "Legs + balance", "Skills + flexibility",
        "Quiet day", "Full mix"
    )
    private val minuteValues = listOf(30, 40, 50)
    private val levelNames = listOf(
        "Push-ups (reps)", "L-sit (seconds)", "Wall handstand (seconds)",
        "Free handstand (seconds)", "Tuck planche (seconds)",
        "Shrimp squat (reps)", "Pistol squat (reps)"
    )

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun label(text: String, size: Float, color: String, bold: Boolean): TextView {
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
        val h = label(title, 14f, cCyan, true)
        h.setPadding(0, 0, 0, dp(6))
        c.addView(h)
        return c
    }

    private fun radio(text: String, id: Int): RadioButton {
        val r = RadioButton(this)
        r.text = text
        r.id = id
        r.typeface = Typeface.MONOSPACE
        r.textSize = 15f
        r.setTextColor(Color.parseColor(cText))
        r.buttonTintList = ColorStateList.valueOf(Color.parseColor(cCyan))
        return r
    }

    private fun check(text: String): CheckBox {
        val c = CheckBox(this)
        c.text = text
        c.typeface = Typeface.MONOSPACE
        c.textSize = 15f
        c.setTextColor(Color.parseColor(cText))
        c.buttonTintList = ColorStateList.valueOf(Color.parseColor(cGreen))
        return c
    }

    private fun switchView(text: String): Switch {
        val s = Switch(this)
        s.text = text
        s.typeface = Typeface.MONOSPACE
        s.textSize = 15f
        s.setTextColor(Color.parseColor(cText))
        s.setPadding(0, dp(6), 0, dp(6))
        return s
    }

    private fun menuBtn(text: String, fill: String, textColor: String, h: Int, top: Int): Button {
        val b = Button(this)
        b.text = text
        b.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        b.textSize = 16f
        b.setTextColor(Color.parseColor(textColor))
        val g = GradientDrawable()
        g.setColor(Color.parseColor(fill))
        g.cornerRadius = dp(18).toFloat()
        b.background = g
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(h)
        )
        lp.setMargins(0, dp(top), 0, 0)
        b.layoutParams = lp
        return b
    }

    private fun levelRow(name: String, value: Int): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.setPadding(0, dp(4), 0, dp(4))

        val t = label(name, 14f, cText, false)
        t.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val e = EditText(this)
        e.inputType = InputType.TYPE_CLASS_NUMBER
        e.setText(value.toString())
        e.typeface = Typeface.MONOSPACE
        e.textSize = 16f
        e.gravity = Gravity.CENTER
        e.setTextColor(Color.parseColor(cGreen))
        e.setSelectAllOnFocus(true)
        val g = GradientDrawable()
        g.setColor(Color.parseColor("#0A0F14"))
        g.cornerRadius = dp(10).toFloat()
        g.setStroke(dp(1), Color.parseColor("#1E3A44"))
        e.background = g
        e.setPadding(dp(8), dp(6), dp(8), dp(6))
        e.layoutParams = LinearLayout.LayoutParams(dp(80), LinearLayout.LayoutParams.WRAP_CONTENT)

        levelFields.add(e)
        row.addView(t)
        row.addView(e)
        return row
    }

    private fun numberOf(i: Int, fallback: Int): Int {
        val n = levelFields[i].text.toString().toIntOrNull() ?: fallback
        return n.coerceIn(0, 999)
    }

    private fun saveAll() {
        var focus = focusGroup.checkedRadioButtonId - 100
        if (focus < 0) focus = 4
        var mi = minutesGroup.checkedRadioButtonId - 200
        if (mi < 0) mi = 1
        Store.saveSettings(
            this,
            Settings(
                focus, minuteValues[mi],
                cbParallettes.isChecked, cbBar.isChecked,
                cbChair.isChecked, cbWall.isChecked,
                swQuiet.isChecked, swEasier.isChecked
            )
        )
        val old = Store.loadLevels(this)
        Store.saveLevels(
            this,
            Levels(
                numberOf(0, old.pushups), numberOf(1, old.lsit),
                numberOf(2, old.wallHs), numberOf(3, old.freeHs),
                numberOf(4, old.planche), numberOf(5, old.shrimp),
                numberOf(6, old.pistol)
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val st = Store.loadSettings(this)
        val lv = Store.loadLevels(this)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.parseColor("#0A0F14"))

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(14), dp(24), dp(14), dp(30))
        scroll.addView(root)

        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher_foreground)
        val logoLp = LinearLayout.LayoutParams(dp(120), dp(120))
        logoLp.gravity = Gravity.CENTER_HORIZONTAL
        logo.layoutParams = logoLp
        root.addView(logo)

        val title = label("REPSMITH", 30f, cCyan, true)
        title.gravity = Gravity.CENTER
        root.addView(title)
        val kana = label("レプスミス", 14f, cGreen, true)
        kana.gravity = Gravity.CENTER
        root.addView(kana)
        val sub = label("Calisthenics workout maker", 13f, cGrey, false)
        sub.gravity = Gravity.CENTER
        sub.setPadding(0, dp(2), 0, dp(14))
        root.addView(sub)

        // Focus
        val focusCard = card("FOCUS")
        focusGroup = RadioGroup(this)
        focusGroup.orientation = RadioGroup.VERTICAL
        for (i in focusNames.indices) focusGroup.addView(radio(focusNames[i], 100 + i))
        focusGroup.check(100 + st.focus.coerceIn(0, 4))
        focusCard.addView(focusGroup)
        root.addView(focusCard)

        // Length
        val lenCard = card("SESSION LENGTH")
        minutesGroup = RadioGroup(this)
        minutesGroup.orientation = RadioGroup.HORIZONTAL
        for (i in minuteValues.indices) {
            val r = radio("${minuteValues[i]} min", 200 + i)
            r.setPadding(dp(4), 0, dp(14), 0)
            minutesGroup.addView(r)
        }
        val mi = minuteValues.indexOf(st.minutes)
        minutesGroup.check(200 + (if (mi < 0) 1 else mi))
        lenCard.addView(minutesGroup)
        root.addView(lenCard)

        // Equipment
        val eqCard = card("EQUIPMENT")
        cbParallettes = check("Parallettes")
        cbBar = check("Pull-up bar")
        cbChair = check("Chair or step")
        cbWall = check("Wall")
        cbParallettes.isChecked = st.parallettes
        cbBar.isChecked = st.bar
        cbChair.isChecked = st.chair
        cbWall.isChecked = st.wall
        eqCard.addView(cbParallettes)
        eqCard.addView(cbBar)
        eqCard.addView(cbChair)
        eqCard.addView(cbWall)
        root.addView(eqCard)

        // Switches
        val swCard = card("TODAY")
        swQuiet = switchView("Quiet mode (family at home)")
        swEasier = switchView("Go easier today")
        swQuiet.isChecked = st.quiet
        swEasier.isChecked = st.easier
        swCard.addView(swQuiet)
        swCard.addView(swEasier)
        root.addView(swCard)

        // Levels
        val lvCard = card("MY LEVELS (saved on this phone)")
        val vals = listOf(lv.pushups, lv.lsit, lv.wallHs, lv.freeHs, lv.planche, lv.shrimp, lv.pistol)
        for (i in levelNames.indices) lvCard.addView(levelRow(levelNames[i], vals[i]))
        root.addView(lvCard)

        // Forge button
        val btn = menuBtn("FORGE WORKOUT", cGreen, "#0A0F14", 64, 4)
        btn.textSize = 20f
        root.addView(btn)

        val hBtn = menuBtn("HISTORY", cCyan, "#0A0F14", 52, 8)
        root.addView(hBtn)

        val lBtn = menuBtn("LEVELS", cGrey, "#0A0F14", 52, 8)
        root.addView(lBtn)

        val helpBtn = menuBtn("HELP", "#1E3A44", cCyan, 52, 8)
       root.addView(helpBtn)

        val xBtn = menuBtn("MY EXERCISES", "#1E3A44", cCyan, 52, 8)
        root.addView(xBtn)

        val wBtn = menuBtn("MY WORKOUTS", "#1E3A44", cGreen, 52, 8)
        root.addView(wBtn)
        wBtn.setOnClickListener {
            saveAll()
            startActivity(Intent(this@MainActivity, MyWorkoutsActivity::class.java))
        }
        xBtn.setOnClickListener {
            saveAll()
            startActivity(Intent(this@MainActivity, CustomExercisesActivity::class.java))
        }

        status = label("", 15f, cCyan, true)
        status.gravity = Gravity.CENTER
        status.setPadding(0, dp(10), 0, 0)
        root.addView(status)

        val note = label(
            "Repsmith is a rule-based generator. It is not a real coach and not AI. " +
                "It cannot see your form or your pain. It gives general fitness lists, " +
                "not medical advice. Everything stays on this phone.",
            12f, cGrey, false
        )
        note.setPadding(0, dp(16), 0, 0)
        root.addView(note)

        btn.setOnClickListener {
            status.text = "Heating the forge..."
            try {
                saveAll()
                Handler(Looper.getMainLooper()).postDelayed({
                    startActivity(Intent(this@MainActivity, WorkoutActivity::class.java))
                }, 500)
            } catch (e: Exception) {
                status.text = "Forge failed. Blame the exercise library."
            }
        }
        hBtn.setOnClickListener {
            saveAll()
            startActivity(Intent(this@MainActivity, HistoryActivity::class.java))
        }
        lBtn.setOnClickListener {
            saveAll()
            startActivity(Intent(this@MainActivity, LevelsActivity::class.java))
        }
        helpBtn.setOnClickListener {
            saveAll()
            startActivity(Intent(this@MainActivity, HelpActivity::class.java))
        }

        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        status.text = ""
        val lvNow = Store.loadLevels(this)
        val lvVals = listOf(
            lvNow.pushups, lvNow.lsit, lvNow.wallHs, lvNow.freeHs,
            lvNow.planche, lvNow.shrimp, lvNow.pistol
        )
        for (i in lvVals.indices) levelFields[i].setText(lvVals[i].toString())
    }

    override fun onPause() {
        super.onPause()
        saveAll()
    }
}