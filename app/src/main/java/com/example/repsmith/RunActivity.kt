package com.example.repsmith

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

object RunState {
    var workout: Workout? = null
    var custom: Workout? = null
}

data class Step(
    val kind: Int,
    val section: String,
    val name: String,
    val info: String,
    val seconds: Int,
    val reps: String,
    val cue: String
)

class RunActivity : Activity() {

    private val HOLD = 0
    private val REPS = 1
    private val REST = 2

    private val handler = Handler(Looper.getMainLooper())
    private var steps: List<Step> = emptyList()
    private var idx = 0
    private var phase = 0
    private var ready = 0
    private var remaining = 0
    private var finished = false
    private var sound = true

    private val logged = ArrayList<LogEntry>()
    private var saved = false
    private var wTitle = ""
    private var wMinutes = 0

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var tone: ToneGenerator? = null
    private var vib: Vibrator? = null

    private lateinit var progress: TextView
    private lateinit var section: TextView
    private lateinit var nameView: TextView
    private lateinit var infoView: TextView
    private lateinit var big: TextView
    private lateinit var unit: TextView
    private lateinit var cueView: TextView
    private lateinit var mainBtn: Button
    private lateinit var soundBtn: Button

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun tv(size: Float, color: String, bold: Boolean): TextView {
        val t = TextView(this)
        t.textSize = size
        t.typeface = if (bold) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
        t.setTextColor(Color.parseColor(color))
        t.gravity = Gravity.CENTER
        return t
    }

    private fun btn(text: String, fill: String, h: Int): Button {
        val b = Button(this)
        b.text = text
        b.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        b.textSize = 16f
        b.setTextColor(Color.parseColor("#0A0F14"))
        val g = GradientDrawable()
        g.setColor(Color.parseColor(fill))
        g.cornerRadius = dp(18).toFloat()
        b.background = g
        b.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(h)
        )
        return b
    }

    private fun build(w: Workout): List<Step> {
        val out = ArrayList<Step>()
        for (b in w.blocks) {
            for (r in 1..b.rounds) {
                val sec = if (b.rounds > 1) "${b.title} - round $r of ${b.rounds}" else b.title
                for (item in b.items) {
                    val e = item.ex
                    for (n in 1..item.sets) {
                        if (e.type == ExType.HOLD) {
                            val sides = if (e.perSide) 2 else 1
                            for (sd in 1..sides) {
                                val parts = ArrayList<String>()
                                if (item.sets > 1) parts.add("Set $n of ${item.sets}")
                                if (e.perSide) parts.add("Side $sd of 2")
                                out.add(Step(HOLD, sec, e.name, parts.joinToString(" - "), item.value, "", e.cue))
                                if (sd < sides) out.add(Step(REST, sec, "Switch sides", "", 5, "", ""))
                            }
                        } else {
                            val label = Generator.lineOf(item).substringAfter(": ")
                            out.add(Step(REPS, sec, e.name, "", 0, label, e.cue))
                        }
                        if (n < item.sets) out.add(Step(REST, sec, "Short rest", "", 15, "", ""))
                    }
                }
                if (r < b.rounds && b.rest > 0) {
                    out.add(Step(REST, sec, "Rest", "", b.rest, "", ""))
                }
            }
        }
        return out
    }

    private fun speak(text: String) {
        if (!sound || !ttsReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "repsmith")
    }

    private fun beep(ms: Int) {
        if (!sound) return
        try {
            tone?.startTone(ToneGenerator.TONE_PROP_BEEP, ms)
        } catch (e: Exception) {
        }
    }

    private fun vibrate(ms: Long) {
        try {
            vib?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) {
        }
    }

    private val tick = object : Runnable {
        override fun run() {
            if (idx >= steps.size) return
            val s = steps[idx]
            if (phase == 1) {
                ready--
                if (ready > 0) {
                    big.text = ready.toString()
                    beep(120)
                    handler.postDelayed(this, 1000)
                } else {
                    phase = 2
                    remaining = s.seconds
                    big.text = remaining.toString()
                    unit.text = "hold"
                    beep(500)
                    vibrate(150)
                    speak("Go")
                    handler.postDelayed(this, 1000)
                }
            } else if (phase == 2) {
                remaining--
                if (remaining > 0) {
                    big.text = remaining.toString()
                    if (remaining <= 3) beep(120)
                    handler.postDelayed(this, 1000)
                } else {
                    beep(500)
                    vibrate(300)
                    if (s.kind == HOLD) {
                        logged.add(LogEntry(s.name, s.seconds, true))
                    }
                    next()
                }
            }
        }
    }

    private fun next() {
        show(idx + 1)
    }

    private fun saveSession() {
        if (saved) return
        saved = true
        try {
            History.add(
                this,
                Session(System.currentTimeMillis(), wTitle, wMinutes, ArrayList(logged))
            )
        } catch (e: Exception) {
        }
    }

    private fun show(i: Int) {
        handler.removeCallbacks(tick)
        idx = i
        phase = 0
        if (i >= steps.size) {
            finished = true
            saveSession()
            progress.text = "All done"
            section.text = ""
            nameView.text = "Sweat logged."
            infoView.text = "${logged.size} sets saved to History."
            big.textSize = 56f
            big.text = "DONE"
            unit.text = ""
            cueView.text = "Nice work. Stop any exercise that causes sharp pain."
            mainBtn.text = "FINISH"
           speak("Sweat logged.")
            askRaise()
            vibrate(500)
            return
        }
        val s = steps[i]
        progress.text = "Step ${i + 1} of ${steps.size}"
        section.text = s.section
        nameView.text = s.name
        infoView.text = s.info
        cueView.text = s.cue
        when (s.kind) {
            HOLD -> {
                big.textSize = 80f
                big.text = s.seconds.toString()
                unit.text = "seconds"
                mainBtn.text = "START"
                speak("${s.name}. ${s.seconds} seconds. ${s.info}")
            }
            REPS -> {
                big.textSize = 44f
                big.text = s.reps.substringBefore(". ")
                unit.text = "reps"
                mainBtn.text = "LOG SET"
                speak("${s.name}. ${s.reps.substringBefore(". ")}")
            }
            else -> {
                var nextName = ""
                for (k in i + 1 until steps.size) {
                    if (steps[k].kind != REST) {
                        nextName = steps[k].name
                        break
                    }
                }
                infoView.text = if (nextName.isEmpty()) "" else "Next: $nextName"
                big.textSize = 80f
                remaining = s.seconds
                big.text = remaining.toString()
                unit.text = "rest"
                mainBtn.text = "SKIP REST"
                phase = 2
                speak("${s.name}. ${if (nextName.isEmpty()) "" else "Next, $nextName"}")
                handler.postDelayed(tick, 1000)
            }
        }
    }

private fun askRaise() {
        val lv = Store.loadLevels(this)
        var pu = lv.pushups
        var ls = lv.lsit
        var wh = lv.wallHs
        var fh = lv.freeHs
        var pl = lv.planche
        var sh = lv.shrimp
        var pi = lv.pistol
        var puDone = false
        var shDone = false
        val lines = ArrayList<String>()

        fun hold(v: Int): Int = minOf(999, if (v <= 15) v + 2 else v + 5)

        val names = logged.map { it.name }.toSet()
        for (n in names) {
            val ex = Library.all.find { it.name == n } ?: continue
            if (n == "Wall handstand (chest-to-wall)") {
                val nv = hold(wh)
                lines.add("Wall handstand: ${wh}s to ${nv}s")
                wh = nv
            } else if (n == "Free handstand kick-ups") {
                val nv = hold(fh)
                lines.add("Free handstand: ${fh}s to ${nv}s")
                fh = nv
            } else if (n == "Tuck planche") {
                val nv = hold(pl)
                lines.add("Tuck planche: ${pl}s to ${nv}s")
                pl = nv
            } else if (n == "Parallettes L-sit") {
                val nv = hold(ls)
                lines.add("L-sit: ${ls}s to ${nv}s")
                ls = nv
            } else if (n == "Pistol squat to a lower chair") {
                lines.add("Pistol squat: $pi to ${minOf(999, pi + 1)} reps")
                pi = minOf(999, pi + 1)
            } else if ((n == "Shrimp squat" || n == "Elevated shrimp squat") && !shDone) {
                shDone = true
                lines.add("Shrimp squat: $sh to ${minOf(999, sh + 1)} reps")
                sh = minOf(999, sh + 1)
            } else if (ex.chain == "push" && !puDone) {
                puDone = true
                lines.add("Push-ups: $pu to ${minOf(999, pu + 1)} reps")
                pu = minOf(999, pu + 1)
            }
        }
        if (lines.isEmpty()) return

        android.app.AlertDialog.Builder(this)
            .setTitle("Did you hit every target?")
            .setMessage("If yes, raise your levels:\n\n" + lines.joinToString("\n"))
            .setPositiveButton("Yes, raise") { _, _ ->
                Store.saveLevels(this, Levels(pu, ls, wh, fh, pl, sh, pi))
            }
            .setNegativeButton("No, keep", null)
            .show()
    }

    private fun onMain() {
        if (finished) {
            finish()
            return
        }
        val s = steps[idx]
        if (s.kind == HOLD && phase == 0) {
            phase = 1
            ready = 3
            big.text = "3"
            unit.text = "get ready"
            mainBtn.text = "SKIP"
            beep(120)
            handler.postDelayed(tick, 1000)
        } else {
            if (s.kind == REPS) {
                val n = s.reps.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
                logged.add(LogEntry(s.name, n, false))
            }
            next()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val w = RunState.workout
        if (w == null) {
            finish()
            return
        }
        wTitle = w.title
        wMinutes = w.minutes
        steps = build(w)
        sound = !Store.loadSettings(this).quiet

        try {
            tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            tone = null
        }
        vib = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setLanguage(Locale.US)
                ttsReady = true
            }
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#0A0F14"))
        root.setPadding(dp(16), dp(30), dp(16), dp(16))

        progress = tv(13f, "#8FA3B0", false)
        section = tv(14f, "#00E5FF", true)
        section.setPadding(0, dp(6), 0, dp(10))
        nameView = tv(22f, "#39FF88", true)
        infoView = tv(15f, "#8FA3B0", false)
        infoView.setPadding(0, dp(6), 0, 0)

        root.addView(progress)
        root.addView(section)
        root.addView(nameView)
        root.addView(infoView)

        val mid = LinearLayout(this)
        mid.orientation = LinearLayout.VERTICAL
        mid.gravity = Gravity.CENTER
        mid.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        big = tv(80f, "#E6F1F5", true)
        unit = tv(16f, "#8FA3B0", false)
        cueView = tv(14f, "#8FA3B0", false)
        cueView.setPadding(dp(8), dp(16), dp(8), 0)
        mid.addView(big)
        mid.addView(unit)
        mid.addView(cueView)
        root.addView(mid)

        mainBtn = btn("START", "#39FF88", 72)
        root.addView(mainBtn)

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(0, dp(10), 0, 0)
        soundBtn = btn(if (sound) "SOUND: ON" else "SOUND: OFF", "#00E5FF", 48)
        soundBtn.layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f)
        val quit = btn("QUIT", "#8FA3B0", 48)
        quit.layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f)
        (soundBtn.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(6), 0)
        (quit.layoutParams as LinearLayout.LayoutParams).setMargins(dp(6), 0, 0, 0)
        row.addView(soundBtn)
        row.addView(quit)
        root.addView(row)

        mainBtn.setOnClickListener { onMain() }
        soundBtn.setOnClickListener {
            sound = !sound
            soundBtn.text = if (sound) "SOUND: ON" else "SOUND: OFF"
            if (!sound) tts?.stop()
        }
        quit.setOnClickListener { finish() }

        setContentView(root)
        show(0)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tick)
        tts?.stop()
        tts?.shutdown()
        tone?.release()
    }
}