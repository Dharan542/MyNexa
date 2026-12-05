package com.mynexa.fitness.goal.dto;

import java.time.LocalDate;

/**
 * Live progress, computed on every read (never stored).
 *
 * @param current     this week's total (weekly goals) or latest weight (TARGET_WEIGHT); null if no data
 * @param target      the goal's target value
 * @param percent     0-100, rounded to one decimal
 * @param achieved    true when percent reached 100
 * @param periodStart first day counted (weekly goals only)
 * @param periodEnd   last day counted (weekly goals only)
 * @param baseline    starting weight the progress is measured from (TARGET_WEIGHT only)
 */
public record GoalProgress(
		Double current,
		double target,
		double percent,
		boolean achieved,
		LocalDate periodStart,
		LocalDate periodEnd,
		Double baseline) {
}
