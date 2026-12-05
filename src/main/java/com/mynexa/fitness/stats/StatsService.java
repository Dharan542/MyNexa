package com.mynexa.fitness.stats;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mynexa.common.error.BadRequestException;
import com.mynexa.fitness.metric.BodyMetric;
import com.mynexa.fitness.metric.BodyMetricRepository;
import com.mynexa.fitness.stats.dto.FitnessSummary;
import com.mynexa.fitness.stats.dto.TypeTotals;
import com.mynexa.fitness.stats.dto.WeeklyPoint;
import com.mynexa.fitness.workout.WorkoutRepository;
import com.mynexa.fitness.workout.WorkoutRepository.WorkoutTotals;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StatsService {

	static final int DEFAULT_RANGE_DAYS = 30;
	static final int MAX_RANGE_DAYS = 366;
	private static final int STREAK_LOOKBACK_DAYS = 366;

	private final WorkoutRepository workouts;
	private final BodyMetricRepository metrics;
	private final Clock clock;

	public StatsService(WorkoutRepository workouts, BodyMetricRepository metrics, Clock clock) {
		this.workouts = workouts;
		this.metrics = metrics;
		this.clock = clock;
	}

	/** Defaults: {@code to} = today, {@code from} = 30 days ending at {@code to}. */
	public FitnessSummary summary(LocalDate from, LocalDate to) {
		LocalDate end = to != null ? to : LocalDate.now(clock);
		LocalDate start = from != null ? from : end.minusDays(DEFAULT_RANGE_DAYS - 1L);
		if (start.isAfter(end)) {
			throw new BadRequestException("'from' must be on or before 'to'");
		}
		if (ChronoUnit.DAYS.between(start, end) >= MAX_RANGE_DAYS) {
			throw new BadRequestException("Range must be at most " + MAX_RANGE_DAYS + " days");
		}

		WorkoutTotals totals = workouts.totalsBetween(start, end);
		List<TypeTotals> byType = workouts.totalsByTypeBetween(start, end).stream()
				.map(t -> new TypeTotals(t.getType(), t.getWorkouts(), t.getMinutes(), t.getCalories()))
				.toList();
		int activeDays = workouts.distinctDatesBetween(start, end).size();
		int streak = currentStreak(workouts.distinctDatesBetween(end.minusDays(STREAK_LOOKBACK_DAYS), end), end);

		Optional<BodyMetric> first = metrics.findFirstByWeightKgNotNullAndDateBetweenOrderByDateAscIdAsc(start, end);
		Optional<BodyMetric> last = metrics.findFirstByWeightKgNotNullAndDateBetweenOrderByDateDescIdDesc(start, end);
		Double latestWeight = last.map(BodyMetric::getWeightKg).orElse(null);
		Double weightChange = null;
		if (first.isPresent() && last.isPresent() && !first.get().getId().equals(last.get().getId())) {
			weightChange = round1(last.get().getWeightKg() - first.get().getWeightKg());
		}

		return new FitnessSummary(start, end, totals.getWorkouts(), totals.getMinutes(), totals.getCalories(),
				activeDays, byType, streak, latestWeight, weightChange);
	}

	/** The last {@code weeks} Monday-Sunday weeks (oldest first, current week last), zero-filled. */
	public List<WeeklyPoint> weekly(int weeks) {
		LocalDate currentMonday = LocalDate.now(clock).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate firstMonday = currentMonday.minusWeeks(weeks - 1L);

		Map<LocalDate, long[]> buckets = new LinkedHashMap<>();
		for (int i = 0; i < weeks; i++) {
			buckets.put(firstMonday.plusWeeks(i), new long[3]);
		}
		for (var row : workouts.dayRowsBetween(firstMonday, currentMonday.plusDays(6))) {
			long[] bucket = buckets.get(row.getDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
			bucket[0]++;
			bucket[1] += row.getMinutes() == null ? 0 : row.getMinutes();
			bucket[2] += row.getCalories() == null ? 0 : row.getCalories();
		}

		List<WeeklyPoint> series = new ArrayList<>(weeks);
		buckets.forEach((monday, b) -> series.add(new WeeklyPoint(monday, b[0], b[1], b[2])));
		return series;
	}

	/**
	 * Consecutive days with a workout ending at {@code anchor}; if {@code anchor} itself has none, counting
	 * starts the day before (so a streak is not "broken" until a whole day is missed).
	 */
	static int currentStreak(List<LocalDate> workoutDates, LocalDate anchor) {
		Set<LocalDate> days = new HashSet<>(workoutDates);
		LocalDate day = days.contains(anchor) ? anchor : anchor.minusDays(1);
		int streak = 0;
		while (days.contains(day)) {
			streak++;
			day = day.minusDays(1);
		}
		return streak;
	}

	private static double round1(double value) {
		return Math.round(value * 10.0) / 10.0;
	}
}
