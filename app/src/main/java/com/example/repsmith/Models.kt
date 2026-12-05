package com.example.repsmith

enum class Section { WARMUP, SKILL, STRENGTH, CORE, FLEX }

enum class ExType { REPS, HOLD }

enum class Load { LOW, MEDIUM, HIGH }

enum class Equip { NONE, PARALLETTES, BAR, CHAIR, WALL }

data class Exercise(
    val name: String,
    val section: Section,
    val type: ExType,
    val defaultValue: Int,
    val perSide: Boolean,
    val equip: Equip,
    val quietSafe: Boolean,
    val load: Load,
    val cue: String,
    val chain: String,
    val level: Int,
    val planche: Boolean,
    val custom: Boolean = false
)