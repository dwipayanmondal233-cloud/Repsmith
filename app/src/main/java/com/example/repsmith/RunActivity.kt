package com.example.repsmith

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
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

class RingView(c: Context) : View(c) {
    private val track = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arc = Paint(Paint.ANTI_ALIAS_FLAG)
    private val box = RectF()
    private var frac = 1f

    init {
        val w = 14f * c.resources.displayMetrics.density
        track.style = Paint.Style.STROKE
        track.strokeWidth = w
        track.color = Color.parseColor("#1E3A44")
        arc.style = Paint.Style.STROKE
        arc.strokeWidth = w
        arc.strokeCap = Paint.Cap.ROUND
        arc.color = Color.parseColor("#39FF88")
    }

    fun update(f: Float, color: Int) {
        frac = f.coerceIn(0f, 1f)
        arc.color = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val pad = track.strokeWidth
        box.set(pad, pad, width - pad, height - pad)
        canvas.drawOval(box, track)
        if (frac > 0f) canvas.drawArc(box, -90f, 360f * frac, false, arc)
    }
}

class RunActivity : Activity() {

    private val HOLD = 0
    private val REPS = 1
    private val REST = 2

    private val M_IDLE = 0
    private val M_PREP = 1
    private val M_HOLD = 2
    private val M_REST = 3

    private val cCyan = Color.parseColor("#00E5FF")
    private val cGreen = Color.parseColor("#39FF88")
    private val cViolet = Color.parseColor("#B388FF")
    private val cRed = Color.parseColor("#FF5C7A")
    private val cWhite = Color.parseColor("#E6F1F5")

    private val handler = Handler(Looper.getMainLooper())
    private var steps: List<Step> = emptyList()
    private var idx = 0
    private var finished = false
    private var sound = true

    private var mode = M_IDLE
    private var running = false
    private var paused = false
    private var timerEnd = 0L
    private var timerTotal = 1
    private var pausedLeft = 0L
    private var lastShown = -1
    private var gen = 0
    private var shownAt = 0L

    private val logged = ArrayList<LogEntry>()
    private var saved = false
    private var wTitle = ""
    private var wMinutes = 0

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var tone: ToneGenerator? = null
    private var vib: Vibrator? = null

    private val preps = listOf(5, 10, 15, 20)

    private lateinit var progress: TextView
    private lateinit var bar: ProgressBar
    private lateinit var section: TextView
    private lateinit var nameView: TextView
    private lateinit var infoView: TextView
    private lateinit var ring: RingView
    private lateinit var big: TextView
    private lateinit var unit: TextView
    private lateinit var cueView: TextView
    private lateinit var mainBtn: Button
    private lateinit var pauseBtn: Button
    private lateinit var prepBtn: Button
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

    private fun btn(text: String, fill: String, textColor: String, h: Int, size: Float): Button {
        val b = Button(this)
        b.text = text
        b.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        b.textSize = size
        b.setTextColor(Color.parseColor(textColor))
        val g = GradientDrawable()
        g.setColor(Color.parseColor(fill))
        g.cornerRadius = dp(18).toFloat()
        b.background = g
        b.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(h)
        )
        return b
    }

    private fun pair(a: Button, b: Button): LinearLayout {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        r.setPadding(0, dp(8), 0, 0)
        val l1 = LinearLayout.LayoutParams(0, dp(46), 1f)
        l1.setMargins(0, 0, dp(4), 0)
        a.layoutParams = l1
        val l2 = LinearLayout.LayoutParams(0, dp(46), 1f)
        l2.setMargins(dp(4), 0, 0, 0)
        b.layoutParams = l2
        r.addView(a)
        r.addView(b)
        return r
    }

    private fun prefs() = getSharedPreferences("repsmith_run", Context.MODE_PRIVATE)

    private fun prepSec(): Int = prefs().getInt("prep", 10)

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

    // ---------- sound, voice, buzz ----------

    private fun speak(text: String, add: Boolean = false) {
        if (!sound || !ttsReady) return
        val q = if (add) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH
        tts?.speak(text, q, null, "repsmith")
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

    // ---------- timer (phone clock, one id per run) ----------

    private fun launchPoll() {
        handler.removeCallbacksAndMessages(null)
        gen++
        val my = gen
        val r = object : Runnable {
            override fun run() {
                if (my != gen || !running) return
                val left = timerEnd - SystemClock.elapsedRealtime()
                if (left <= 0L) {
                    running = false
                    ring.update(0f, cGreen)
                    onTimerDone()
                    return
                }
                val secs = ((left + 999L) / 1000L).toInt()
                val col = when (mode) {
                    M_PREP -> cCyan
                    M_REST -> cViolet
                    else -> if (secs <= 5) cRed else cGreen
                }
                if (secs != lastShown) {
                    lastShown = secs
                    big.text = secs.toString()
                    big.setTextColor(col)
                    onSecond(secs)
                }
                ring.update(left.toFloat() / (timerTotal * 1000f), col)
                handler.postDelayed(this, 50)
            }
        }
        handler.post(r)
    }

    private fun startTimer(sec: Int, m: Int) {
        mode = m
        timerTotal = maxOf(1, sec)
        timerEnd = SystemClock.elapsedRealtime() + timerTotal * 1000L
        lastShown = -1
        running = true
        paused = false
        pauseBtn.text = "PAUSE"
        launchPoll()
    }

    private fun stopTimer() {
        running = false
        paused = false
        mode = M_IDLE
        gen++
        handler.removeCallbacksAndMessages(null)
        pauseBtn.text = "PAUSE"
    }

    private fun togglePause() {
        if (paused) {
            timerEnd = SystemClock.elapsedRealtime() + pausedLeft
            paused = false
            running = true
            pauseBtn.text = "PAUSE"
            launchPoll()
        } else if (running) {
            pausedLeft = maxOf(0L, timerEnd - SystemClock.elapsedRealtime())
            running = false
            paused = true
            gen++
            handler.removeCallbacksAndMessages(null)
            pauseBtn.text = "RESUME"
            tts?.stop()
        }
    }

    private fun onSecond(secs: Int) {
        when (mode) {
            M_PREP -> if (secs <= 3) beep(120)
            M_HOLD -> {
                if (secs <= 5) {
                    beep(120)
                    if (secs <= 3) vibrate(60)
                }
                if (timerTotal >= 20 && secs == timerTotal / 2) speak("Halfway")
                if (timerTotal >= 25 && secs == 10) speak("Ten seconds")
            }
            M_REST -> if (secs <= 3) beep(120)
        }
    }

    private fun onTimerDone() {
        if (idx >= steps.size) return
        val s = steps[idx]
        when (mode) {
            M_PREP -> beginHold(s)
            M_HOLD -> {
                beep(600)
                vibrate(400)
                logged.add(LogEntry(s.name, s.seconds, true))
                next()
            }
            M_REST -> {
                beep(250)
                next()
            }
        }
    }

    private fun beginPrep() {
        unit.text = "GET READY"
        mainBtn.text = "SKIP PREP"
        speak("Get ready", true)
        startTimer(prepSec(), M_PREP)
    }

    private fun beginHold(s: Step) {
        unit.text = "GO! hold"
        mainBtn.text = "HOLDING"
        beep(500)
        vibrate(150)
        speak("Start")
        startTimer(s.seconds, M_HOLD)
    }

    // ---------- steps ----------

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
        stopTimer()
        idx = i
        shownAt = SystemClock.elapsedRealtime()
        if (i >= steps.size) {
            finished = true
            saveSession()
            bar.progress = bar.max
            progress.text = "All done"
            section.text = ""
            nameView.text = "Sweat logged."
            infoView.text = "${logged.size} sets saved to History."
            big.textSize = 52f
            big.setTextColor(cGreen)
            big.text = "DONE"
            unit.text = ""
            ring.update(1f, cGreen)
            cueView.text = "Nice work. Stop any exercise that causes sharp pain."
            mainBtn.text = "FINISH"
            speak("Sweat logged.")
            vibrate(500)
            askRaise()
            return
        }
        val s = steps[i]
        progress.text = "Step ${i + 1} of ${steps.size}"
        bar.max = steps.size
        bar.progress = i
        section.text = s.section
        nameView.text = s.name
        infoView.text = s.info
        cueView.text = s.cue
        big.setTextColor(cWhite)
        when (s.kind) {
            HOLD -> {
                big.textSize = 72f
                big.text = s.seconds.toString()
                ring.update(1f, cGreen)
                speak("${s.name}. ${s.seconds} seconds. ${s.info}")
                beginPrep()
            }
            REPS -> {
                big.textSize = 38f
                big.text = s.reps.substringBefore(". ")
                unit.text = "reps"
                ring.update(1f, cGreen)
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
                big.textSize = 72f
                unit.text = "rest"
                mainBtn.text = "SKIP REST"
                speak("${s.name}. ${if (nextName.isEmpty()) "" else "Next, $nextName"}")
                startTimer(s.seconds, M_REST)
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
        if (SystemClock.elapsedRealtime() - shownAt < 700L) return
        if (idx >= steps.size) return
        val s = steps[idx]
        if (s.kind == HOLD) {
            if (mode == M_PREP) beginHold(s)
            return
        }
        if (s.kind == REPS) {
            val n = s.reps.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
            logged.add(LogEntry(s.name, n, false))
            next()
        } else {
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
        root.setPadding(dp(16), dp(26), dp(16), dp(14))

        progress = tv(12f, "#8FA3B0", false)
        root.addView(progress)

        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.progressTintList = ColorStateList.valueOf(cGreen)
        bar.progressBackgroundTintList = ColorStateList.valueOf(Color.parseColor("#1E3A44"))
        val blp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(6))
        blp.setMargins(0, dp(6), 0, dp(8))
        bar.layoutParams = blp
        root.addView(bar)

        section = tv(13f, "#00E5FF", true)
        nameView = tv(24f, "#39FF88", true)
        nameView.setPadding(0, dp(6), 0, 0)
        infoView = tv(14f, "#8FA3B0", false)
        infoView.setPadding(0, dp(4), 0, 0)
        root.addView(section)
        root.addView(nameView)
        root.addView(infoView)

        val mid = LinearLayout(this)
        mid.orientation = LinearLayout.VERTICAL
        mid.gravity = Gravity.CENTER
        mid.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )

        val frame = FrameLayout(this)
        frame.layoutParams = LinearLayout.LayoutParams(dp(230), dp(230))
        ring = RingView(this)
        ring.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        )
        frame.addView(ring)

        val inner = LinearLayout(this)
        inner.orientation = LinearLayout.VERTICAL
        inner.gravity = Gravity.CENTER
        inner.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        )
        big = tv(72f, "#E6F1F5", true)
        unit = tv(15f, "#8FA3B0", true)
        inner.addView(big)
        inner.addView(unit)
        frame.addView(inner)
        mid.addView(frame)

        cueView = tv(13f, "#8FA3B0", false)
        cueView.setPadding(dp(8), dp(14), dp(8), 0)
        mid.addView(cueView)
        root.addView(mid)

        mainBtn = btn("START", "#39FF88", "#0A0F14", 70, 18f)
        root.addView(mainBtn)

        pauseBtn = btn("PAUSE", "#1E3A44", "#00E5FF", 46, 13f)
        prepBtn = btn("PREP: ${prepSec()}s", "#1E3A44", "#00E5FF", 46, 13f)
        root.addView(pair(pauseBtn, prepBtn))

        soundBtn = btn(if (sound) "SOUND: ON" else "SOUND: OFF", "#00E5FF", "#0A0F14", 46, 13f)
        val quit = btn("QUIT", "#8FA3B0", "#0A0F14", 46, 13f)
        root.addView(pair(soundBtn, quit))

        mainBtn.setOnClickListener { onMain() }
        pauseBtn.setOnClickListener { togglePause() }
        prepBtn.setOnClickListener {
            val cur = prepSec()
            val ni = preps[(preps.indexOf(cur) + 1) % preps.size]
            prefs().edit().putInt("prep", ni).apply()
            prepBtn.text = "PREP: ${ni}s"
        }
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
        gen++
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        tone?.release()
    }
}