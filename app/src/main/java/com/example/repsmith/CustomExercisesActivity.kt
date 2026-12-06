package com.example.repsmith

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class CustomExercisesActivity : Activity() {

    private val sectionNames = listOf("Warm-up", "Strength", "Core", "Flexibility")
    private val sectionVals = listOf(Section.WARMUP, Section.STRENGTH, Section.CORE, Section.FLEX)
    private val equipNames = listOf("None", "Parallettes", "Pull-up bar", "Chair or step", "Wall")
    private val equipVals = listOf(Equip.NONE, Equip.PARALLETTES, Equip.BAR, Equip.CHAIR, Equip.WALL)
    private val loadNames = listOf("Low", "Medium", "High")
    private val loadVals = listOf(Load.LOW, Load.MEDIUM, Load.HIGH)
    private val typeNames = listOf("Reps", "Hold (seconds)")

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun tv(text: String, size: Float, color: String, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
        t.setTextColor(Color.parseColor(color))
        return t
    }

    private fun label(text: String): TextView {
        val t = tv(text, 12f, "#8FA3B0", false)
        t.setPadding(0, dp(10), 0, dp(2))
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
        h.setPadding(0, 0, 0, dp(2))
        c.addView(h)
        return c
    }

    private fun field(hint: String, number: Boolean): EditText {
        val e = EditText(this)
        e.inputType = if (number) InputType.TYPE_CLASS_NUMBER
        else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        e.hint = hint
        e.setHintTextColor(Color.parseColor("#4F6572"))
        e.typeface = Typeface.MONOSPACE
        e.textSize = 15f
        e.setTextColor(Color.parseColor("#39FF88"))
        val g = GradientDrawable()
        g.setColor(Color.parseColor("#0A0F14"))
        g.cornerRadius = dp(10).toFloat()
        g.setStroke(dp(1), Color.parseColor("#1E3A44"))
        e.background = g
        e.setPadding(dp(10), dp(8), dp(10), dp(8))
        return e
    }

    private fun spinner(items: List<String>): Spinner {
        val s = Spinner(this)
        val a = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        s.adapter = a
        return s
    }

    private fun check(text: String, on: Boolean): CheckBox {
        val c = CheckBox(this)
        c.text = text
        c.typeface = Typeface.MONOSPACE
        c.textSize = 14f
        c.setTextColor(Color.parseColor("#E6F1F5"))
        c.buttonTintList = ColorStateList.valueOf(Color.parseColor("#39FF88"))
        c.isChecked = on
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

    private fun toast(t: String) {
        Toast.makeText(this, t, Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mine = CustomStore.load(this)
        Library.setExtra(mine)

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = tv("MY EXERCISES", 26f, "#00E5FF", true)
        title.gravity = Gravity.CENTER
        outer.addView(title)

        val sub = tv("Add your own. Forge mixes them into your workouts.", 12f, "#8FA3B0", false)
        sub.gravity = Gravity.CENTER
        sub.setPadding(0, dp(2), 0, dp(12))
        outer.addView(sub)

        val scroll = ScrollView(this)
        scroll.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        scroll.addView(list)
        outer.addView(scroll)

        // ---------- Form ----------
        val form = card("ADD AN EXERCISE")
        val nameEt = field("Name, for example Hanging knee raise", false)
        val secSp = spinner(sectionNames)
        secSp.setSelection(1)
        val typeSp = spinner(typeNames)
        val valueEt = field("Target, for example 10", true)
        val sideCb = check("Per side (each side or each leg)", false)
        val eqSp = spinner(equipNames)
        val loadSp = spinner(loadNames)
        val quietCb = check("Quiet-safe (no jumping, no noise)", true)
        val cueEt = field("Short cue (optional)", false)

        form.addView(label("Name"))
        form.addView(nameEt)
        form.addView(label("Section"))
        form.addView(secSp)
        form.addView(label("Type"))
        form.addView(typeSp)
        form.addView(label("Target (reps, or seconds for a hold)"))
        form.addView(valueEt)
        form.addView(sideCb)
        form.addView(label("Equipment needed"))
        form.addView(eqSp)
        form.addView(label("Wrist and shoulder load"))
        form.addView(loadSp)
        form.addView(quietCb)
        form.addView(label("Cue"))
        form.addView(cueEt)

        val addBtn = btn("ADD EXERCISE", "#39FF88", "#0A0F14")
        val alp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
        )
        alp.setMargins(0, dp(14), 0, 0)
        addBtn.layoutParams = alp
        form.addView(addBtn)
        list.addView(form)

        addBtn.setOnClickListener {
            val name = nameEt.text.toString().replace(":", " ")
                .replace(Regex("\\s+"), " ").trim()
            val isHold = typeSp.selectedItemPosition == 1
            val v = valueEt.text.toString().toIntOrNull() ?: 0
            val maxV = if (isHold) 90 else 200

            if (name.isEmpty()) {
                toast("Type a name.")
                return@setOnClickListener
            }
            if (name.length > 40) {
                toast("Name is too long. Max 40 letters.")
                return@setOnClickListener
            }
            if (Library.all.any { it.name.equals(name, true) }) {
                toast("That name already exists.")
                return@setOnClickListener
            }
            if (v < 1 || v > maxV) {
                toast("Target must be 1 to $maxV.")
                return@setOnClickListener
            }
            var cue = cueEt.text.toString().replace(":", " ").trim()
            if (cue.isEmpty()) cue = "Move slowly and stay in control."

            val ex = Exercise(
                name,
                sectionVals[secSp.selectedItemPosition],
                if (isHold) ExType.HOLD else ExType.REPS,
                v,
                sideCb.isChecked,
                equipVals[eqSp.selectedItemPosition],
                quietCb.isChecked,
                loadVals[loadSp.selectedItemPosition],
                cue,
                "legs_extra",
                1,
                false,
                true
            )
            CustomStore.add(this, ex)
            Library.setExtra(CustomStore.load(this))
            toast("Exercise added.")
            recreate()
        }

        // ---------- Saved list ----------
        val saved = card("MY EXERCISES (${mine.size})")
        if (mine.isEmpty()) {
            saved.addView(tv("None yet. Add your first one above.", 13f, "#E6F1F5", false))
        }
        for (ex in mine) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(0, dp(8), 0, dp(8))

            val unit = if (ex.type == ExType.HOLD) "s" else " reps"
            val side = if (ex.perSide) " each side" else ""
            val info = sectionNames[sectionVals.indexOf(ex.section).coerceAtLeast(0)] +
                ", " + ex.defaultValue + unit + side + ", " +
                equipNames[equipVals.indexOf(ex.equip).coerceAtLeast(0)]

            val col = LinearLayout(this)
            col.orientation = LinearLayout.VERTICAL
            col.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            col.addView(tv(ex.name, 14f, "#E6F1F5", true))
            col.addView(tv(info, 12f, "#39FF88", false))

            val del = Button(this)
            del.text = "DELETE"
            del.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            del.textSize = 12f
            del.setTextColor(Color.parseColor("#0A0F14"))
            val dg = GradientDrawable()
            dg.setColor(Color.parseColor("#8FA3B0"))
            dg.cornerRadius = dp(12).toFloat()
            del.background = dg
            del.layoutParams = LinearLayout.LayoutParams(dp(84), dp(40))

            del.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Delete exercise?")
                    .setMessage(ex.name)
                    .setPositiveButton("Delete") { _, _ ->
                        CustomStore.remove(this, ex.name)
                        Library.setExtra(CustomStore.load(this))
                        recreate()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            row.addView(col)
            row.addView(del)
            saved.addView(row)
        }
        list.addView(saved)

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(0, dp(12), 0, 0)
        val back = btn("BACK", "#00E5FF", "#0A0F14")
        bar.addView(back)
        outer.addView(bar)
        back.setOnClickListener { finish() }

       outer.addView(Nav.bar(this, "history"))
        setContentView(outer)
    }
}