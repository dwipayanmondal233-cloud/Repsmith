package com.example.repsmith

import kotlin.random.Random

data class Item(val ex: Exercise, val value: Int, val sets: Int)

data class Block(
    val title: String,
    val minutes: Int,
    val rounds: Int,
    val rest: Int,
    val items: List<Item>
)

data class Workout(val title: String, val minutes: Int, val blocks: List<Block>)

object Generator {

    private val quietStrength = setOf(
        "Slow push-up", "Pike push-up", "Single-leg glute bridge",
        "Wall sit", "Negative shrimp", "Single-leg Romanian deadlift"
    )

    private val tempo = mapOf(
        "Shrimp squat" to "slow, 3s down, 1s pause at the bottom",
        "Elevated shrimp squat" to "stand on a book or step",
        "Bulgarian split squat" to "3s down, 1s pause",
        "Slow push-up" to "3s down, 1s pause at the bottom",
        "Negative shrimp" to "4s down"
    )

    private fun split(focus: Int, total: Int): IntArray {
        return if (focus == 2) {
            when (total) {
                30 -> intArrayOf(6, 8, 6, 3, 7)
                50 -> intArrayOf(8, 13, 11, 5, 13)
                else -> intArrayOf(7, 11, 8, 4, 10)
            }
        } else {
            when (total) {
                30 -> intArrayOf(6, 5, 10, 3, 6)
                50 -> intArrayOf(8, 7, 20, 5, 10)
                else -> intArrayOf(7, 6, 15, 4, 8)
            }
        }
    }

    private fun usable(e: Exercise, s: Settings, quiet: Boolean): Boolean {
        val ok = when (e.equip) {
            Equip.NONE -> true
            Equip.PARALLETTES -> s.parallettes
            Equip.BAR -> s.bar
            Equip.CHAIR -> s.chair
            Equip.WALL -> s.wall
        }
        if (!ok) return false
        if (quiet) {
            if (!e.quietSafe) return false
            if (e.equip == Equip.PARALLETTES || e.equip == Equip.BAR) return false
        }
        return true
    }

    private fun best(chain: String, lv: Levels): Int {
        return when (chain) {
            "handstand" -> if (lv.freeHs >= 8) 4 else if (lv.freeHs >= 3) 3 else if (lv.wallHs >= 15) 2 else 1
            "planche" -> if (lv.planche >= 5) 3 else if (lv.planche >= 2) 2 else 1
            "lsit" -> if (lv.lsit >= 15) 4 else if (lv.lsit >= 10) 3 else if (lv.lsit >= 5) 2 else 1
            "push" -> {
                val p = lv.pushups
                if (p >= 35) 8 else if (p >= 28) 7 else if (p >= 22) 6 else if (p >= 18) 5
                else if (p >= 15) 4 else if (p >= 12) 3 else if (p >= 8) 2 else 1
            }
            "legs" -> {
                if (lv.pistol >= 3) 8 else if (lv.shrimp >= 8) 7 else if (lv.shrimp >= 5) 6
                else if (lv.shrimp >= 3) 5 else if (lv.shrimp >= 1) 4 else 3
            }
            "pull" -> if (lv.pushups >= 20) 4 else if (lv.pushups >= 12) 3 else 2
            else -> 1
        }
    }

    private fun valueFor(e: Exercise, lv: Levels): Int {
        val v = when {
            e.name == "Wall handstand (chest-to-wall)" -> maxOf(5, lv.wallHs * 9 / 10)
            e.name == "Tuck planche" -> maxOf(3, lv.planche * 9 / 10)
            e.name == "Parallettes L-sit" -> maxOf(3, lv.lsit * 9 / 10)
            e.chain == "push" -> minOf(e.defaultValue, maxOf(3, lv.pushups * 3 / 4))
            e.name == "Pistol squat to a lower chair" -> minOf(e.defaultValue, maxOf(2, lv.pistol))
            e.name.contains("shrimp", true) -> minOf(e.defaultValue, maxOf(2, lv.shrimp))
            else -> e.defaultValue
        }
        return if (e.type == ExType.HOLD) v.coerceAtMost(90) else v
    }

    private fun simpleSets(e: Exercise): Int =
        if (e.type == ExType.HOLD && !e.perSide) 2 else 1

    private fun heavySets(e: Exercise): Int =
        if (e.type == ExType.HOLD) 3 else 1

    private fun rank(l: Load): Int = when (l) {
        Load.HIGH -> 2
        Load.MEDIUM -> 1
        Load.LOW -> 0
    }

    private fun choose(
        must: List<Exercise>, pool: List<Exercise>, count: Int, rnd: Random
    ): List<Exercise> {
        val first = must.shuffled(rnd).take(maxOf(0, count - 1))
        val rest = pool.shuffled(rnd)
        return (first + rest).distinct().take(count)
            .sortedBy { Library.all.indexOf(it) }
    }

    fun forge(s: Settings, lv: Levels): Workout {
        val rnd = Random(System.nanoTime())
        val focus = s.focus.coerceIn(0, 4)
        val quiet = s.quiet || focus == 3
        val m = split(focus, s.minutes)
        val used = HashSet<String>()
        var plancheCount = 0
        var highCount = 0
        val maxHigh = maxOf(1, m[2] / 5)

        fun pick(chain: String, bestLevel: Int, spread: Int, strength: Boolean): Exercise? {
            val pool = Library.all.filter {
                it.chain == chain &&
                    it.name !in used &&
                    usable(it, s, quiet) &&
                    !(it.planche && plancheCount >= 3) &&
                    !(strength && it.load == Load.HIGH && highCount >= maxHigh) &&
                    !(strength && quiet && it.name !in quietStrength && !(it.custom && it.quietSafe))
            }.sortedBy { it.level }
            if (pool.isEmpty()) return null
            var c = pool.filter { it.level <= bestLevel }
            if (c.isEmpty()) c = listOf(pool.first())
            val top = c.takeLast(spread)
            val e = top[rnd.nextInt(top.size)]
            used.add(e.name)
            if (e.planche) plancheCount++
            if (strength && e.load == Load.HIGH) highCount++
            return e
        }

        fun mk(e: Exercise, sets: Int, ease: Boolean): Item {
            var v = valueFor(e, lv)
            if (ease && s.easier) v = maxOf(1, (v * 8 + 5) / 10)
            return Item(e, v, sets)
        }

        // ---------- Skill (built first so the planche cap counts it) ----------
        val skillSlots = when (focus) {
            0 -> listOf("handstand", "planche", "handstand", "planche")
            1 -> listOf("handstand")
            2 -> listOf("planche", "handstand", "planche", "handstand")
            3 -> listOf("planche", "planche")
            else -> listOf("handstand", "planche", "handstand")
        }
        val skillCount = (m[1] + 2) / 4
        val skillItems = ArrayList<Item>()
        for (c in skillSlots) {
            if (skillItems.size >= skillCount) break
            val e = pick(c, best(c, lv), 2, false) ?: continue
            skillItems.add(mk(e, heavySets(e), true))
        }
       for (c in listOf("planche", "handstand")) {
            while (skillItems.size < skillCount) {
                val e = pick(c, best(c, lv), 2, false) ?: break
                skillItems.add(mk(e, heavySets(e), true))
            }
        }
        val skillSorted = skillItems.sortedByDescending { it.ex.planche }
        val chains = skillSorted.map { it.ex.chain }.distinct()
        val skillTitle = if (chains.size == 1 && chains[0] == "handstand") "Handstand skill"
        else if (chains.size == 1 && chains[0] == "planche") "Planche skill"
        else "Skill work"

        // ---------- Strength ----------
        val strSlots = when (focus) {
            0 -> listOf("push", "push", "push", "pull", "push", "pull", "legs", "legs_extra")
            1 -> listOf("legs", "legs", "legs", "legs_extra", "legs_extra", "legs", "legs_extra", "legs_extra")
            2 -> listOf("push", "legs", "push", "legs_extra", "pull", "legs", "legs_extra", "push")
            3 -> listOf("push", "push", "legs_extra", "legs", "legs_extra", "push", "legs_extra", "legs")
            else -> listOf("push", "legs", "push", "legs_extra", "pull", "legs", "push", "legs_extra")
        }
        val strCount = maxOf(3, m[2] * 2 / 5)
        val strItems = ArrayList<Item>()
        for (c in strSlots) {
            if (strItems.size >= strCount) break
            val spread = if (c == "legs_extra") 99 else 2
            val e = pick(c, best(c, lv), spread, true) ?: continue
            strItems.add(mk(e, 1, false))
        }
        for (c in listOf("legs_extra", "legs", "push", "pull")) {
            while (strItems.size < strCount) {
                val spread = if (c == "legs_extra") 99 else 2
                val e = pick(c, best(c, lv), spread, true) ?: break
                strItems.add(mk(e, 1, false))
            }
        }
        val strSorted = strItems.sortedByDescending { rank(it.ex.load) }
        val strTitle = when (focus) {
            0 -> "Push strength"
            1 -> "Leg strength"
            2 -> "Strength"
            3 -> "Quiet strength"
            else -> "Full strength"
        }
        val rounds = if (s.easier) 2 else 3

        // ---------- Balance and core ----------
        val coreCount = if (m[3] >= 5) 3 else 2
        val coreItems = ArrayList<Item>()
        val bal = pick("balance", 1, 99, false)
        if (bal != null) coreItems.add(mk(bal, heavySets(bal), true))
        if (coreItems.size < coreCount) {
            val ls = pick("lsit", best("lsit", lv), 2, false)
            if (ls != null) coreItems.add(mk(ls, heavySets(ls), true))
        }
        while (coreItems.size < coreCount) {
            val c = pick("core", 99, 99, false) ?: break
            coreItems.add(mk(c, heavySets(c), true))
        }

        // ---------- Warm-up ----------
        val warmCount = if (m[0] >= 8) 6 else if (m[0] >= 7) 5 else 4
        val warmPool = Library.all.filter { it.section == Section.WARMUP && usable(it, s, quiet) }
        val warmNames = if (focus == 1) {
            listOf("Ankle circles + calf rocks", "Deep squat hold", "Hip circles", "Glute bridge", "Hollow body hold")
        } else {
            listOf("Wrist circles and rocks", "Scapular push-ups", "Deep squat hold",
                "Hollow body hold", "Shoulder dislocates (towel)", "Hip circles")
        }
        val warmPick = choose(warmPool.filter { it.name in warmNames }, warmPool, warmCount, rnd)
        val warmItems = warmPick.map { mk(it, simpleSets(it), true) }

        // ---------- Flexibility ----------
        val flexCount = (m[4] + 2) / 2
        val flexPool = Library.all.filter { it.section == Section.FLEX && usable(it, s, quiet) }
        val flexNames = when (focus) {
            0 -> listOf("Wrist stretch", "Shoulder opener at wall", "Pike fold", "Thoracic twist", "Seated forward fold")
            1 -> listOf("Seated forward fold", "Couch stretch", "Half splits", "Deep lunge with a 5s hold", "Pancake stretch")
            2 -> listOf("Wrist stretch", "Shoulder opener at wall", "Pancake stretch", "Half splits",
                "Couch stretch", "Seated forward fold", "Pike fold")
            3 -> listOf("Seated forward fold", "Half splits", "Pancake stretch", "Couch stretch", "Deep lunge with a 5s hold")
            else -> listOf("Wrist stretch", "Seated forward fold", "Half splits", "Couch stretch", "Shoulder opener at wall")
        }
        val flexPick = choose(flexPool.filter { it.name in flexNames }, flexPool, flexCount, rnd)
        val flexItems = flexPick.map { mk(it, simpleSets(it), true) }

        val title = when (focus) {
            0 -> "Push + handstand day"
            1 -> "Leg strength day"
            2 -> "Skills + flexibility day"
            3 -> "Quiet day"
            else -> "Full mix day"
        }

        val blocks = ArrayList<Block>()
        blocks.add(Block("Warm-up", m[0], 1, 0, warmItems))
        blocks.add(Block(skillTitle, m[1], 1, 0, skillSorted))
        blocks.add(Block(strTitle, m[2], rounds, 60, strSorted))
        blocks.add(Block("Balance and core", m[3], 1, 0, coreItems))
        blocks.add(Block("Flexibility finisher", m[4], 1, 0, flexItems))
        return Workout(title, m.sum(), blocks)
    }

    private fun durText(name: String, v: Int): String {
        return if (name.startsWith("Ankle") && v >= 60 && v % 60 == 0) "${v / 60} min" else "${v}s"
    }

    fun lineOf(i: Item): String {
        val e = i.ex
        val t = tempo[e.name]
        val name = if (t != null) "${e.name} ($t)" else e.name
        val side = when {
            e.name == "Hip circles" -> " each way"
            !e.perSide -> ""
            e.name.startsWith("Bulgarian") || e.name.startsWith("Single-leg") || e.name == "Lunge" -> " each leg"
            else -> " each side"
        }
        val body = if (e.type == ExType.HOLD) {
            val d = durText(e.name, i.value)
            (if (i.sets > 1) "${i.sets} × $d" else d) + side
        } else if (e.name.contains("kick-ups")) {
            "${i.value} tries. ${e.cue}"
        } else {
            "${i.value}$side"
        }
        return "$name: $body"
    }
}

fun Workout.toText(): String {
    val sb = StringBuilder()
    sb.append(title).append(", ").append(minutes).append(" min:\n\n")
    for (b in blocks) {
        sb.append(b.title).append(" (").append(b.minutes).append(" min)")
        if (b.rest > 0) {
            sb.append(" (").append(b.rounds).append(" rounds, rest ").append(b.rest).append("s)")
        }
        sb.append("\n")
        for (i in b.items) {
            sb.append("• ").append(Generator.lineOf(i)).append("\n")
        }
        sb.append("\n")
    }
    sb.append("Stop any exercise that causes sharp pain.")
    return sb.toString()
}