package com.example.repsmith

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object CustomStore {

    private fun p(c: Context) =
        c.getSharedPreferences("repsmith_custom", Context.MODE_PRIVATE)

    fun load(c: Context): List<Exercise> {
        val out = ArrayList<Exercise>()
        try {
            val arr = JSONArray(p(c).getString("list", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val section = Section.values()[o.getInt("s")]
                val chain = when (section) {
                    Section.WARMUP -> "warmup"
                    Section.CORE -> "core"
                    Section.FLEX -> "flex"
                    else -> "legs_extra"
                }
                out.add(
                    Exercise(
                        o.getString("n"),
                        section,
                        ExType.values()[o.getInt("t")],
                        o.getInt("v"),
                        o.getBoolean("p"),
                        Equip.values()[o.getInt("e")],
                        o.getBoolean("q"),
                        Load.values()[o.getInt("l")],
                        o.getString("c"),
                        chain,
                        1,
                        false,
                        true
                    )
                )
            }
        } catch (e: Exception) {
        }
        return out
    }

    fun save(c: Context, list: List<Exercise>) {
        val arr = JSONArray()
        for (x in list) {
            val o = JSONObject()
            o.put("n", x.name)
            o.put("s", x.section.ordinal)
            o.put("t", x.type.ordinal)
            o.put("v", x.defaultValue)
            o.put("p", x.perSide)
            o.put("e", x.equip.ordinal)
            o.put("q", x.quietSafe)
            o.put("l", x.load.ordinal)
            o.put("c", x.cue)
            arr.put(o)
        }
        p(c).edit().putString("list", arr.toString()).apply()
    }

    fun add(c: Context, ex: Exercise) {
        val list = ArrayList(load(c))
        list.add(ex)
        save(c, list)
    }

    fun remove(c: Context, name: String) {
        save(c, load(c).filter { it.name != name })
    }
}