package com.example.data

import kotlin.math.min
import kotlin.math.roundToInt

enum class FearReality(val value: String) {
    NONE(""),
    IMAGINATION("imagination"),
    REALITY("reality"),
    BOTH("both");

    companion object {
        fun fromValue(v: String): FearReality = entries.firstOrNull { it.value == v } ?: NONE
    }
}

data class DailyEntry(
    val date: String,
    // LOA (20)
    val loaQ: List<Int> = List(6) { 5 },
    val loaJournal: String = "",
    val loaTouched: Boolean = false,
    // Fear & Overthinking (15)
    val fearWhat: String = "",
    val fearReality: String = "",
    val fearAvoid: String = "",
    val fearUncomf: String = "",
    val fearWorry: String = "",
    val fearRating: Int = 5,
    val fearFaced: String = "",
    val fearTouched: Boolean = false,
    // Mindfulness (20)
    val mindQ: List<Int> = List(5) { 5 },
    val mindRating: Int = 5,
    val mindTouched: Boolean = false,
    // Learning & Achievements (20)
    val learnings: List<String> = emptyList(),
    val achievements: List<String> = emptyList(),
    val learnSkill: String = "",
    val learnTask: String = "",
    val learnBig: String = "",
    val learnMistakeLesson: String = "",
    val learnGoal: String = "",
    // Gratitude (15)
    val grat1: String = "",
    val grat2: String = "",
    val grat3: String = "",
    val gratPerson: String = "",
    val gratGranted: String = "",
    val gratMoment: String = "",
    val gratWhy: String = "",
    // Night Diary (10)
    val diaryHow: String = "",
    val diaryBest: String = "",
    val diarySelf: String = "",
    val diaryIntent: String = "",
    val diaryFree: String = "",
    val diaryUpdatedAt: String = "",
)

data class DayScore(
    val loa: Int,
    val fear: Int,
    val mind: Int,
    val learn: Int,
    val grat: Int,
    val diary: Int,
) {
    val total: Int get() = loa + fear + mind + learn + grat + diary
    val doneCount: Int get() = listOf(loa, fear, mind, learn, grat, diary).count { it > 0 }
}

fun DailyEntry.calculateScore(): DayScore {
    val loaSum = loaQ.take(6).sum()
    val loa = if (loaTouched || loaJournal.isNotBlank()) {
        val raw = (loaSum / 60.0) * 14.0 + if (loaJournal.isNotBlank()) 6.0 else 0.0
        min(20, raw.roundToInt())
    } else 0

    val fCnt = listOf(fearWhat, fearWorry, fearFaced, fearAvoid, fearUncomf).count { it.isNotBlank() }
    val fear = if (fearTouched || fCnt > 0) {
        val raw = (fearRating / 10.0) * 6.0 + min(fCnt, 3) * 3.0
        min(15, raw.roundToInt())
    } else 0

    val mind = if (mindTouched) {
        val raw = ((mindQ.take(5).sum() + mindRating) / 60.0) * 20.0
        min(20, raw.roundToInt())
    } else 0

    val lCnt = learnings.size + achievements.size +
        listOf(learnSkill, learnTask, learnBig, learnMistakeLesson, learnGoal).count { it.isNotBlank() }
    val learn = if (lCnt > 0) min(20, lCnt * 3) else 0

    val gCnt = listOf(grat1, grat2, grat3, gratPerson, gratGranted, gratMoment, gratWhy).count { it.isNotBlank() }
    val grat = if (gCnt > 0) min(15, gCnt * 3) else 0

    val dCnt = listOf(diaryHow, diaryBest, diarySelf, diaryIntent, diaryFree).count { it.isNotBlank() }
    val diary = if (dCnt > 0) min(10, dCnt * 2) else 0

    return DayScore(loa, fear, mind, learn, grat, diary)
}

fun DailyEntry.hasAnyContent(): Boolean = calculateScore().total > 0 || diaryUpdatedAt.isNotBlank()
