package com.example.repsmith

import android.content.Context

data class Settings(
    val focus: Int,
    val minutes: Int,
    val parallettes: Boolean,
    val bar: Boolean,
    val chair: Boolean,
    val wall: Boolean,
    val quiet: Boolean,
    val easier: Boolean
)

data class Levels(
    val pushups: Int,
    val lsit: Int,
    val wallHs: Int,
    val freeHs: Int,
    val planche: Int,
    val shrimp: Int,
    val pistol: Int
)

object Store {

    private fun p(c: Context) =
        c.getSharedPreferences("repsmith", Context.MODE_PRIVATE)

    fun loadSettings(c: Context): Settings {
        val s = p(c)
        return Settings(
            s.getInt("focus", 4),
            s.getInt("minutes", 40),
            s.getBoolean("parallettes", true),
            s.getBoolean("bar", false),
            s.getBoolean("chair", true),
            s.getBoolean("wall", true),
            s.getBoolean("quiet", false),
            s.getBoolean("easier", false)
        )
    }

    fun saveSettings(c: Context, v: Settings) {
        p(c).edit()
            .putInt("focus", v.focus)
            .putInt("minutes", v.minutes)
            .putBoolean("parallettes", v.parallettes)
            .putBoolean("bar", v.bar)
            .putBoolean("chair", v.chair)
            .putBoolean("wall", v.wall)
            .putBoolean("quiet", v.quiet)
            .putBoolean("easier", v.easier)
            .apply()
    }

    fun loadLevels(c: Context): Levels {
        val s = p(c)
        return Levels(
            s.getInt("lv_pushups", 10),
            s.getInt("lv_lsit", 8),
            s.getInt("lv_wallHs", 20),
            s.getInt("lv_freeHs", 5),
            s.getInt("lv_planche", 3),
            s.getInt("lv_shrimp", 3),
            s.getInt("lv_pistol", 2)
        )
    }

    fun saveLevels(c: Context, v: Levels) {
        p(c).edit()
            .putInt("lv_pushups", v.pushups)
            .putInt("lv_lsit", v.lsit)
            .putInt("lv_wallHs", v.wallHs)
            .putInt("lv_freeHs", v.freeHs)
            .putInt("lv_planche", v.planche)
            .putInt("lv_shrimp", v.shrimp)
            .putInt("lv_pistol", v.pistol)
            .apply()
    }
}