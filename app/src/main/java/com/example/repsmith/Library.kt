package com.example.repsmith

object Library {

    private fun e(
        name: String, section: Section, type: ExType, value: Int,
        perSide: Boolean, equip: Equip, quiet: Boolean, load: Load,
        cue: String, chain: String, level: Int, planche: Boolean = false
    ) = Exercise(name, section, type, value, perSide, equip, quiet, load, cue, chain, level, planche)

    private val R = ExType.REPS
    private val H = ExType.HOLD

private var extra: List<Exercise> = emptyList()
    private var merged: List<Exercise>? = null

    fun setExtra(list: List<Exercise>) {
        extra = list
        merged = null
    }

    val all: List<Exercise>
        get() {
            val m = merged
            if (m != null) return m
            val n = base + extra
            merged = n
            return n
        }

    private val base: List<Exercise> = listOf(

        // ---------- WARM-UP ----------
        e("Ankle circles + calf rocks", Section.WARMUP, H, 60, true, Equip.NONE, true, Load.LOW, "Slow circles, then rock over the toes.", "warmup", 1),
        e("Deep squat hold", Section.WARMUP, H, 30, false, Equip.NONE, true, Load.LOW, "Heels down, chest tall, push knees out.", "warmup", 1),
        e("Hip circles", Section.WARMUP, R, 10, false, Equip.NONE, true, Load.LOW, "Big slow circles. Each way.", "warmup", 1),
        e("Glute bridge", Section.WARMUP, R, 15, false, Equip.NONE, true, Load.LOW, "Squeeze at the top for 1s.", "warmup", 1),
        e("Hollow body hold", Section.WARMUP, H, 30, false, Equip.NONE, true, Load.LOW, "Lower back pressed to floor, ribs down.", "warmup", 1),
        e("Wrist circles and rocks", Section.WARMUP, R, 10, false, Equip.NONE, true, Load.LOW, "Circles, then gentle rocks over the hands.", "warmup", 1),
        e("Shoulder dislocates (towel)", Section.WARMUP, R, 10, false, Equip.NONE, true, Load.LOW, "Wide grip, straight arms, go slow.", "warmup", 1),
        e("Scapular push-ups", Section.WARMUP, R, 10, false, Equip.NONE, true, Load.MEDIUM, "Arms straight. Only move the shoulder blades.", "warmup", 1),
        e("Cat-cow", Section.WARMUP, R, 10, false, Equip.NONE, true, Load.LOW, "Breathe in and out with each move.", "warmup", 1),
        e("Dead bug", Section.WARMUP, R, 10, true, Equip.NONE, true, Load.LOW, "Back flat. Opposite arm and leg.", "warmup", 1),

        // ---------- HANDSTAND CHAIN ----------
        e("Wall handstand (chest-to-wall)", Section.SKILL, H, 20, false, Equip.WALL, false, Load.HIGH, "Push the floor away. Ribs in, body straight.", "handstand", 1),
        e("Wall shoulder taps", Section.SKILL, R, 6, true, Equip.WALL, false, Load.HIGH, "Shift weight slowly, tap, switch.", "handstand", 2),
        e("Free handstand kick-ups", Section.SKILL, R, 8, false, Equip.NONE, false, Load.HIGH, "Aim for 4-5s holds, breathing out slowly before each one.", "handstand", 3),
        e("Negative handstand press", Section.SKILL, R, 4, false, Equip.WALL, false, Load.HIGH, "Kick up, then lower slowly with control.", "handstand", 4),

        // ---------- PLANCHE CHAIN ----------
        e("Planche lean", Section.SKILL, H, 15, false, Equip.NONE, true, Load.HIGH, "Lean forward, arms straight, push tall.", "planche", 1, true),
        e("Frog stand", Section.SKILL, H, 15, false, Equip.NONE, true, Load.MEDIUM, "Knees on upper arms, lean forward.", "planche", 2, true),
        e("Tuck planche", Section.SKILL, H, 6, false, Equip.NONE, true, Load.HIGH, "Round the back, knees tucked, hips level.", "planche", 3, true),

        // ---------- L-SIT CHAIN ----------
        e("Tuck L-sit", Section.CORE, H, 10, false, Equip.PARALLETTES, true, Load.MEDIUM, "Press down tall, knees to chest.", "lsit", 1),
        e("One-leg L-sit", Section.CORE, H, 8, true, Equip.PARALLETTES, true, Load.MEDIUM, "One leg straight, one tucked.", "lsit", 2),
        e("Parallettes L-sit", Section.CORE, H, 12, false, Equip.PARALLETTES, true, Load.MEDIUM, "Legs straight and together, shoulders down.", "lsit", 3),
        e("V-sit attempts", Section.CORE, H, 5, false, Equip.PARALLETTES, true, Load.MEDIUM, "Lift the legs higher than the hips.", "lsit", 4),

        // ---------- PUSH CHAIN ----------
        e("Push-up", Section.STRENGTH, R, 12, false, Equip.NONE, true, Load.MEDIUM, "Straight body line, chest to the floor.", "push", 1),
        e("Slow push-up", Section.STRENGTH, R, 8, false, Equip.NONE, true, Load.MEDIUM, "3s down, 1s pause at the bottom, push up.", "push", 2),
        e("Diamond push-up", Section.STRENGTH, R, 8, false, Equip.NONE, true, Load.MEDIUM, "Hands close, elbows tight to the body.", "push", 3),
        e("Pike push-up", Section.STRENGTH, R, 8, false, Equip.NONE, true, Load.MEDIUM, "Hips high, head moves between the hands.", "push", 4),
        e("Parallettes push-up", Section.STRENGTH, R, 8, false, Equip.PARALLETTES, true, Load.MEDIUM, "Go deep, shoulders stay packed.", "push", 5),
        e("Parallettes dips", Section.STRENGTH, R, 6, false, Equip.PARALLETTES, true, Load.HIGH, "Lean slightly forward, control the way down.", "push", 6),
        e("Pseudo planche push-up", Section.STRENGTH, R, 6, false, Equip.NONE, true, Load.HIGH, "Hands by the hips, lean forward on the way down.", "push", 7, true),
        e("Wall handstand push-up", Section.STRENGTH, R, 3, false, Equip.WALL, false, Load.HIGH, "Lower slowly, press back up tall.", "push", 8),

        // ---------- LEGS CHAIN ----------
        e("Bodyweight squat", Section.STRENGTH, R, 15, false, Equip.NONE, true, Load.LOW, "Heels down, knees follow the toes.", "legs", 1),
        e("Lunge", Section.STRENGTH, R, 10, true, Equip.NONE, true, Load.LOW, "Long step, back knee almost touches.", "legs", 2),
        e("Bulgarian split squat", Section.STRENGTH, R, 10, true, Equip.CHAIR, true, Load.LOW, "3s down, 1s pause at the bottom.", "legs", 3),
        e("Archer squat", Section.STRENGTH, R, 6, true, Equip.NONE, true, Load.LOW, "Wide stance, sink to one side, other leg straight.", "legs", 4),
        e("Negative shrimp", Section.STRENGTH, R, 5, true, Equip.NONE, true, Load.LOW, "Go down in 4s, stand up with help.", "legs", 5),
        e("Shrimp squat", Section.STRENGTH, R, 6, true, Equip.NONE, true, Load.LOW, "Slow, 3s down, 1s pause at the bottom.", "legs", 6),
        e("Elevated shrimp squat", Section.STRENGTH, R, 5, true, Equip.CHAIR, true, Load.LOW, "Stand on a book or step.", "legs", 7),
        e("Pistol squat to a lower chair", Section.STRENGTH, R, 5, true, Equip.CHAIR, true, Load.LOW, "Sit back to the chair, stand without a swing.", "legs", 8),
        e("Single-leg Romanian deadlift", Section.STRENGTH, R, 10, true, Equip.NONE, true, Load.LOW, "Hinge at the hip, back flat.", "legs_extra", 1),
        e("Single-leg calf raise", Section.STRENGTH, R, 15, true, Equip.NONE, true, Load.LOW, "Full range, pause at the top.", "legs_extra", 1),
        e("Single-leg glute bridge", Section.STRENGTH, R, 10, true, Equip.NONE, true, Load.LOW, "Hips level, squeeze at the top.", "legs_extra", 1),
        e("Wall sit", Section.STRENGTH, H, 30, false, Equip.WALL, true, Load.LOW, "Thighs level with the floor, back flat.", "legs_extra", 1),

        // ---------- BALANCE ----------
        e("Single-leg stand, eyes closed", Section.CORE, H, 30, true, Equip.NONE, true, Load.LOW, "Stand near a wall for safety.", "balance", 1),

        // ---------- CORE ----------
        e("Hollow body rock", Section.CORE, R, 12, false, Equip.NONE, true, Load.LOW, "Stay hollow, rock like a boat.", "core", 1),
        e("Leg raises", Section.CORE, R, 10, false, Equip.NONE, true, Load.LOW, "Lower back stays on the floor.", "core", 2),
        e("Side plank", Section.CORE, H, 30, true, Equip.NONE, true, Load.MEDIUM, "Hips high, body in one line.", "core", 3),

        // ---------- FLEXIBILITY ----------
        e("Seated forward fold", Section.FLEX, H, 45, false, Equip.NONE, true, Load.LOW, "Long spine, reach forward, breathe.", "flex", 1),
        e("Couch stretch", Section.FLEX, H, 60, true, Equip.WALL, true, Load.LOW, "Back knee near the wall, tuck the tailbone.", "flex", 1),
        e("Half splits", Section.FLEX, H, 45, true, Equip.NONE, true, Load.LOW, "Hips back, front leg straight.", "flex", 1),
        e("Deep lunge with a 5s hold", Section.FLEX, R, 3, true, Equip.NONE, true, Load.LOW, "Sink low, hold 5s each rep.", "flex", 1),
        e("Pancake stretch", Section.FLEX, H, 45, false, Equip.NONE, true, Load.LOW, "Legs wide, fold forward from the hips.", "flex", 1),
        e("Pike fold", Section.FLEX, H, 45, false, Equip.NONE, true, Load.LOW, "Stand and fold, soft knees.", "flex", 1),
        e("Shoulder opener at wall", Section.FLEX, H, 30, false, Equip.WALL, true, Load.LOW, "Hands on the wall, sink the chest.", "flex", 1),
        e("Wrist stretch", Section.FLEX, H, 30, false, Equip.NONE, true, Load.LOW, "Palms up then down, gentle pull.", "flex", 1),
        e("Thoracic twist", Section.FLEX, R, 8, true, Equip.NONE, true, Load.LOW, "Hand behind the head, rotate the upper back.", "flex", 1),

        // ---------- PULL (needs pull-up bar) ----------
        e("Scapular pull-ups", Section.STRENGTH, R, 8, false, Equip.BAR, true, Load.MEDIUM, "Arms straight, pull the shoulder blades down.", "pull", 1),
        e("Pull-up negatives", Section.STRENGTH, R, 4, false, Equip.BAR, true, Load.MEDIUM, "Jump up, lower in 4s.", "pull", 2),
        e("Pull-ups", Section.STRENGTH, R, 5, false, Equip.BAR, true, Load.MEDIUM, "Chin over the bar, no swinging.", "pull", 3),
        e("Dead hang", Section.STRENGTH, H, 20, false, Equip.BAR, true, Load.MEDIUM, "Shoulders active, grip firm.", "pull", 4)
    )
}