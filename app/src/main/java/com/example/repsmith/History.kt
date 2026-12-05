package com.example.repsmith

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class LogEntry(val name: String, val value: Int, val hold: Boolean)

data class Session(
    val time: Long,
    val title: String,
    val minutes: Int,
    val entries: List<LogEntry>
)

object History {

    private fun p(c: Context) =
        c.getSharedPreferences("repsmith_history", Context.MODE_PRIVATE)

    fun load(c: Context): List<Session> {
        val out = ArrayList<Session>()
        try {
            val arr = JSONArray(p(c).getString("list", "[]"))
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val es = ArrayList<LogEntry>()
                val ea = o.getJSONArray("e")
                for (j in 0 until ea.length()) {
                    val x = ea.getJSONObject(j)
                    es.add(LogEntry(x.getString("n"), x.getInt("v"), x.getBoolean("h")))
                }
                out.add(Session(o.getLong("t"), o.getString("title"), o.getInt("m"), es))
            }
        } catch (e: Exception) {
        }
        return out
    }

    fun add(c: Context, s: Session) {
        val list = ArrayList(load(c))
        list.add(0, s)
        while (list.size > 100) list.removeAt(list.size - 1)
        val arr = JSONArray()
        for (x in list) {
            val o = JSONObject()
            o.put("t", x.time)
            o.put("title", x.title)
            o.put("m", x.minutes)
            val ea = JSONArray()
            for (e in x.entries) {
                val eo = JSONObject()
                eo.put("n", e.name)
                eo.put("v", e.value)
                eo.put("h", e.hold)
                ea.put(eo)
            }
            o.put("e", ea)
            arr.put(o)
        }
        p(c).edit().putString("list", arr.toString()).apply()
    }

    fun clear(c: Context) {
        p(c).edit().remove("list").apply()
    }
}