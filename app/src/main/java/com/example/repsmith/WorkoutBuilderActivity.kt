package com.example.repsmith

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class WorkoutBuilderActivity : Activity() {

    private val drafts = ArrayList<DraftItem>()
    private lateinit var listCard: LinearLayout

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

    private fun renderList() {
        while (listCard.childCount > 1) listCard.removeViewAt(1)
        if (drafts.isEmpty()) {
            listCard.addView(tv("Nothing added yet.", 13f, "#E6F1F5", false))
            return
        }
        for (b in 0..4) {
            var shown = false
            for ((idx, d) in drafts.withIndex()) {
                if (d.block != b) continue
                val ex = Library.all.find { it.name == d.name } ?: continue
                if (!shown) {
                    shown = true
                    val h = tv(WorkoutStore.blockTitles[b], 13f, "#39FF88", true)
                    h.setPadding(0, dp(10), 0, dp(2))
                    listCard.addView(h)
                }
                val sets = if (ex.type == ExType.HOLD) d.sets else 1
                val line = tv("• " + Generator.lineOf(Item(ex, d.value, sets)), 13f, "#E6F1F5", false)
                listCard.addView(line)
                val rm = Button(this)
                rm.text = "REMOVE"
                rm.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                rm.textSize = 11f
                rm.setTextColor(Color.parseColor("#0A0F14"))
                val g = GradientDrawable()
                g.setColor(Color.parseColor("#8FA3B0"))
                g.cornerRadius = dp(10).toFloat()
                rm.background = g
                val lp = LinearLayout.LayoutParams(dp(90), dp(34))
                lp.setMargins(0, dp(4), 0, dp(4))
                rm.layoutParams = lp
                rm.setOnClickListener {
                    drafts.removeAt(idx)
                    renderList()
                }
                listCard.addView(rm)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val allNames = Library.all.map { it.name }.sorted()
        val shown = ArrayList<String>(allNames)

        val outer = LinearLayout(this)
        outer.orientation = LinearLayout.VERTICAL
        outer.setBackgroundColor(Color.parseColor("#0A0F14"))
        outer.setPadding(dp(14), dp(30), dp(14), dp(16))

        val title = tv("NEW WORKOUT", 26f, "#00E5FF", true)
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

        // ---------- Workout info ----------
        val top = card("WORKOUT")
        val nameEt = field("Name, for example Sunday legs", false)
        val roundsSp = spinner(listOf("1 round", "2 rounds", "3 rounds", "4 rounds", "5 rounds"))
        val restEt = field("Rest in seconds", true)
        restEt.setText("60")
        top.addView(label("Name"))
        top.addView(nameEt)
        top.addView(label("Strength block rounds"))
        top.addView(roundsSp)
        top.addView(label("Rest between strength rounds (seconds)"))
        top.addView(restEt)
        list.addView(top)

        // ---------- Add exercise ----------
        val add = card("ADD AN EXERCISE")
        val searchEt = field("Search, for example squat", false)
        val countTv = tv("${shown.size} found", 12f, "#39FF88", false)
        countTv.setPadding(0, dp(4), 0, 0)

        val exAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, shown)
        exAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        val exSp = Spinner(this)
        exSp.adapter = exAdapter

        val blockSp = spinner(WorkoutStore.blockTitles)
        val valueEt = field("Target", true)
        val setsEt = field("Sets (holds only)", true)
        setsEt.setText("1")

        fun fillFrom(pos: Int) {
            if (pos < 0 || pos >= shown.size) return
            val ex = Library.all.find { it.name == shown[pos] } ?: return
            valueEt.setText(ex.defaultValue.toString())
            blockSp.setSelection(
                when (ex.section) {
                    Section.WARMUP -> 0
                    Section.SKILL -> 1
                    Section.STRENGTH -> 2
                    Section.CORE -> 3
                    Section.FLEX -> 4
                }
            )
        }

        exSp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                fillFrom(pos)
            }

            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        searchEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val words = (s?.toString() ?: "").lowercase()
                    .split(" ").filter { it.isNotEmpty() }
                shown.clear()
                for (n in allNames) {
                    val low = n.lowercase()
                    if (words.all { low.contains(it) }) shown.add(n)
                }
                exAdapter.notifyDataSetChanged()
                countTv.text = if (shown.isEmpty()) "Nothing found" else "${shown.size} found"
                if (shown.isNotEmpty()) {
                    exSp.setSelection(0)
                    fillFrom(0)
                }
            }
        })

        add.addView(label("Search"))
        add.addView(searchEt)
        add.addView(countTv)
        add.addView(label("Exercise"))
        add.addView(exSp)
        add.addView(label("Put it in this section"))
        add.addView(blockSp)
        add.addView(label("Target (reps, or seconds for a hold)"))
        add.addView(valueEt)
        add.addView(label("Sets (1 to 5, used for holds only)"))
        add.addView(setsEt)
        val addBtn = btn("ADD TO WORKOUT", "#39FF88", "#0A0F14")
        val alp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(52))
        alp.setMargins(0, dp(14), 0, 0)
        addBtn.layoutParams = alp
        add.addView(addBtn)
        list.addView(add)

        // ---------- Current list ----------
        listCard = card("YOUR LIST")
        list.addView(listCard)
        renderList()

        addBtn.setOnClickListener {
            val pos = exSp.selectedItemPosition
            if (pos < 0 || pos >= shown.size) {
                toast("Pick an exercise first.")
                return@setOnClickListener
            }
            val ex = Library.all.find { it.name == shown[pos] }
            if (ex == null) {
                toast("Exercise not found.")
                return@setOnClickListener
            }
            val maxV = if (ex.type == ExType.HOLD) 300 else 200
            val v = valueEt.text.toString().toIntOrNull() ?: 0
            if (v < 1 || v > maxV) {
                toast("Target must be 1 to $maxV.")
                return@setOnClickListener
            }
            val sets = (setsEt.text.toString().toIntOrNull() ?: 1).coerceIn(1, 5)
            drafts.add(DraftItem(blockSp.selectedItemPosition, ex.name, v, sets))
            renderList()
            toast("Added.")
        }

        // ---------- Bottom bar ----------
        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        bar.setPadding(0, dp(12), 0, 0)
        val saveBtn = btn("SAVE", "#39FF88", "#0A0F14")
        val back = btn("BACK", "#8FA3B0", "#0A0F14")
        bar.addView(saveBtn)
        bar.addView(back)
        outer.addView(bar)

        saveBtn.setOnClickListener {
            val name = nameEt.text.toString().replace(":", " ")
                .replace(Regex("\\s+"), " ").trim()
            if (name.isEmpty()) {
                toast("Type a name.")
                return@setOnClickListener
            }
            if (name.length > 40) {
                toast("Name is too long. Max 40 letters.")
                return@setOnClickListener
            }
            if (drafts.isEmpty()) {
                toast("Add at least one exercise.")
                return@setOnClickListener
            }
            val rounds = roundsSp.selectedItemPosition + 1
            var rest = restEt.text.toString().toIntOrNull() ?: 60
            if (rounds > 1 && (rest < 5 || rest > 300)) {
                toast("Rest must be 5 to 300 seconds.")
                return@setOnClickListener
            }
            if (rounds == 1) rest = 0
            WorkoutStore.add(this, SavedWorkout(name, rounds, rest, ArrayList(drafts)))
            toast("Workout saved.")
            finish()
        }
        back.setOnClickListener { finish() }

        setContentView(outer)
    }
}