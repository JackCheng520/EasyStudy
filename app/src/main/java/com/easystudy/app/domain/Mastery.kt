package com.easystudy.app.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

fun resultToMastery(result: ReviewResult): Mastery = when (result) {
    ReviewResult.AGAIN -> 0
    ReviewResult.HARD -> 1
    ReviewResult.GOOD -> 2
}

fun nextReviewDate(
    result: ReviewResult,
    settings: AppSettings,
    from: Instant = Instant.now(),
): String {
    val days = when (result) {
        ReviewResult.AGAIN -> settings.intervalAgainDays
        ReviewResult.HARD -> settings.intervalHardDays
        ReviewResult.GOOD -> settings.intervalGoodDays
    }
    val zone = ZoneId.systemDefault()
    val start = ZonedDateTime.ofInstant(from, zone).toLocalDate().plusDays(days.toLong())
        .atStartOfDay(zone)
    return start.toInstant().toString()
}

fun degradeMastery(current: Mastery): Mastery = if (current <= 0) 0 else current - 1

fun startOfTodayIso(now: Instant = Instant.now()): String {
    val zone = ZoneId.systemDefault()
    return LocalDate.ofInstant(now, zone).atStartOfDay(zone).toInstant().toString()
}

fun endOfTodayIso(now: Instant = Instant.now()): String {
    val zone = ZoneId.systemDefault()
    return LocalDate.ofInstant(now, zone).atTime(23, 59, 59, 999_000_000)
        .atZone(zone).toInstant().toString()
}

fun startOfWeekMondayIso(now: Instant = Instant.now()): String {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.ofInstant(now, zone)
    val monday = today.minusDays(((today.dayOfWeek.value + 6) % 7).toLong())
    return monday.atStartOfDay(zone).toInstant().toString()
}

fun nowIso(): String = Instant.now().toString()
