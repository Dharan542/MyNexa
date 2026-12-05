package com.mynexa.fitness.goal;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import com.mynexa.fitness.goal.dto.GoalProgress;
import com.mynexa.fitness.metric.BodyMetric;
import com.mynexa.fitness.metric.BodyMetricRepository;
import com.mynexa.fitness.workout.WorkoutRepository;
import com.mynexa.fitness.workout.WorkoutRepository.WorkoutTotals;
import org.springframework.stereotype.Component;

/**
 * Computes goal progress from workouts (weekly goals) or body metrics (weight goals).
 */
@Component
public class GoalProgressCalculator {

	private static final double WEIGHT_TOLERANCE_KG = 0.05;

	private final WorkoutRepository workouts;
	private final BodyMetricRepository metrics;
	private final Clock clock;

	public GoalProgressCalculator(WorkoutRepository workouts, BodyMetricRepository metrics, Clock clock) {
		this.workouts = workouts;
		this.metrics = metrics;
		this.clock = clock;
	}

	public GoalProgress calculate(Goal goal) {
		return goal.getType().isWeekly() ? weekly(goal) : targetWeight(goal);
	}

	/** Counts this Monday-Sunday week, clipped to the goal's own start/end dates. */
	private GoalProgress weekly(Goal goal) {
		LocalDate today = LocalDate.now(clock);
		LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate weekEnd = weekStart.plusDays(6);
		LocalDate from = max(weekStart, goal.getStartDate());
		LocalDate to = goal.getEndDate() == null ? weekEnd : min(weekEnd, goal.getEndDate());

		double target = goal.getTargetValue();
		if (from.isAfter(to)) {
			return new GoalProgress(0.0, target, 0.0, false, from, to, null);
		}
		WorkoutTotals totals = workouts.totalsBetween(from, to);
		double current = switch (goal.getType()) {
			case WORKOUTS_PER_WEEK -> totals.getWorkouts();
			case ACTIVE_MINUTES_PER_WEEK -> totals.getMinutes();
			case CALORIES_PER_WEEK -> totals.getCalories();
			case TARGET_WEIGHT -> throw new IllegalStateException("not a weekly goal");
		};
		double percent = round1(Math.min(100.0, current / target * 100.0));
		return new GoalProgress(current, target, percent, percent >= 100.0, from, to, null);
	}

	/**
	 * Progress = share of the distance covered from the baseline weight (the last entry on/before the goal's
	 * start, else the first entry after it) to the target, using the latest weight up to today.
	 */
	private GoalProgress targetWeight(Goal goal) {
		LocalDate today = LocalDate.now(clock);
		double target = goal.getTargetValue();
		Double current = metrics.findFirstByWeightKgNotNullAndDateLessThanEqualOrderByDateDescIdDesc(today)
				.map(BodyMetric::getWeightKg)
				.orElse(null);
		if (current == null) {
			return new GoalProgress(null, target, 0.0, false, null, null, null);
		}
		Double baseline = metrics
				.findFirstByWeightKgNotNullAndDateLessThanEqualOrderByDateDescIdDesc(goal.getStartDate())
				.or(() -> metrics.findFirstByWeightKgNotNullAndDateGreaterThanEqualOrderByDateAscIdAsc(
						goal.getStartDate()))
				.map(BodyMetric::getWeightKg)
				.orElse(current);

		double percent;
		double distance = baseline - target;
		if (Math.abs(distance) < WEIGHT_TOLERANCE_KG) {
			percent = Math.abs(current - target) < WEIGHT_TOLERANCE_KG ? 100.0 : 0.0;
		} else {
			percent = (baseline - current) / distance * 100.0;
		}
		percent = round1(Math.max(0.0, Math.min(100.0, percent)));
		return new GoalProgress(current, target, percent, percent >= 100.0, null, null, baseline);
	}

	private static LocalDate max(LocalDate a, LocalDate b) {
		return a.isAfter(b) ? a : b;
	}

	private static LocalDate min(LocalDate a, LocalDate b) {
		return a.isBefore(b) ? a : b;
	}

	private static double round1(double value) {
		return Math.round(value * 10.0) / 10.0;
	}
}
