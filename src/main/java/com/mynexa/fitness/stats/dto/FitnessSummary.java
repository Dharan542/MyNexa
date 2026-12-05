package com.mynexa.fitness.stats.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Dashboard totals for [from, to].
 *
 * @param activeDays       days in the range with at least one workout
 * @param currentStreakDays consecutive days with a workout ending at {@code to}
 *                         (or the day before, so an unlogged "today" does not break it)
 * @param latestWeightKg   last weight recorded in the range, null if none
 * @param weightChangeKg   last minus first weight in the range, null with fewer than two entries
 */
public record FitnessSummary(
		LocalDate from,
		LocalDate to,
		long totalWorkouts,
		long totalMinutes,
		long totalCalories,
		int activeDays,
		List<TypeTotals> byType,
		int currentStreakDays,
		Double latestWeightKg,
		Double weightChangeKg) {
}
