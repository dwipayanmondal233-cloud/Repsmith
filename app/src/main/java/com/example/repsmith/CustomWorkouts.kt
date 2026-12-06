package com.example.repsmith

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DraftItem(val block: Int, val name: String, val value: Int, val sets: Int)

data class SavedWorkout(
    val name: String,
    val rounds: Int,
    val rest: Int,
    val items: List<DraftItem>
)

object WorkoutStore {

    val blockTitles = listOf(
        "Warm-up", "Skill work", "Strength", "Balance and core", "Flexibility finisher"
    )

    private fun p(c: Context) =
        c.getSharedPreferences("repsmith_workouts", Context.MODE_PRIVATE)

    fun load(c: Context): List<SavedWorkout> {
        val out = ArrayList<SavedWorkout>()
        try {
            val arr = JSONArray(p(c).getString("list", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val its = ArrayList<DraftItem>()
                val ia = o.getJSONArray("i")
                for (j in 0 until ia.length()) {
                    val x = ia.getJSONObject(j)
                    its.add(DraftItem(x.getInt("b"), x.getString("n"), x.getInt("v"), x.getInt("s")))
                }
                out.add(SavedWorkout(o.getString("name"), o.getInt("r"), o.getInt("rest"), its))
            }
        } catch (e: Exception) {
        }
        return out
    }

    private fun save(c: Context, list: List<SavedWorkout>) {
        val arr = JSONArray()
        for (w in list) {
            val o = JSONObject()
            o.put("name", w.name)
            o.put("r", w.rounds)
            o.put("rest", w.rest)
            val ia = JSONArray()
            for (d in w.items) {
                val x = JSONObject()
                x.put("b", d.block)
                x.put("n", d.name)
                x.put("v", d.value)
                x.put("s", d.sets)
                ia.put(x)
            }
            o.put("i", ia)
            arr.put(o)
        }
        p(c).edit().putString("list", arr.toString()).apply()
    }

    fun add(c: Context, w: SavedWorkout) {
        val list = ArrayList(load(c))
        list.add(0, w)
        while (list.size > 50) list.removeAt(list.size - 1)
        save(c, list)
    }

    fun remove(c: Context, index: Int) {
        val list = ArrayList(load(c))
        if (index in 0 until list.size) {
            list.removeAt(index)
            save(c, list)
        }
    }

    fun toWorkout(w: SavedWorkout): Workout {
        val blocks = ArrayList<Block>()
        for (b in 0..4) {
            val its = ArrayList<Item>()
            for (d in w.items) {
                if (d.block != b) continue
                val ex = Library.all.find { it.name == d.name } ?: continue
                its.add(Item(ex, d.value, if (ex.type == ExType.HOLD) d.sets else 1))
            }
            if (its.isEmpty()) continue
            val rounds = if (b == 2) w.rounds else 1
            val rest = if (b == 2 && rounds > 1) w.rest else 0
            var sec = 0
            for (i in its) {
                val side = if (i.ex.perSide) 2 else 1
                sec += if (i.ex.type == ExType.HOLD) {
                    (i.value * side + 10) * i.sets
                } else {
                    i.value * 4 * side + 15
                }
            }
            sec = sec * rounds + rest * (rounds - 1)
            val minutes = maxOf(1, (sec + 59) / 60)
            blocks.add(Block(blockTitles[b], minutes, rounds, rest, its))
        }
        return Workout(w.name, blocks.sumOf { it.minutes }, blocks)
    }
}