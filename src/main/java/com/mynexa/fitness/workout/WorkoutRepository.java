package com.mynexa.fitness.workout;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkoutRepository extends JpaRepository<Workout, Long>, JpaSpecificationExecutor<Workout> {

	/** Totals for workouts dated within [from, to]. */
	@Query("""
			select count(w) as workouts,
			       coalesce(sum(w.durationMinutes), 0) as minutes,
			       coalesce(sum(w.caloriesBurned), 0) as calories
			from Workout w
			where w.date between :from and :to
			""")
	WorkoutTotals totalsBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	/** Per-type totals for workouts dated within [from, to]. */
	@Query("""
			select w.type as type,
			       count(w) as workouts,
			       coalesce(sum(w.durationMinutes), 0) as minutes,
			       coalesce(sum(w.caloriesBurned), 0) as calories
			from Workout w
			where w.date between :from and :to
			group by w.type
			order by count(w) desc
			""")
	List<WorkoutTypeTotals> totalsByTypeBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	/** Distinct workout dates within [from, to], newest first (used for streaks). */
	@Query("select distinct w.date from Workout w where w.date between :from and :to order by w.date desc")
	List<LocalDate> distinctDatesBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	/** Lightweight rows for bucketing into weeks. */
	@Query("""
			select w.date as date, w.durationMinutes as minutes, w.caloriesBurned as calories
			from Workout w
			where w.date between :from and :to
			""")
	List<WorkoutDayRow> dayRowsBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

	interface WorkoutTotals {
		long getWorkouts();

		long getMinutes();

		long getCalories();
	}

	interface WorkoutTypeTotals {
		WorkoutType getType();

		long getWorkouts();

		long getMinutes();

		long getCalories();
	}

	interface WorkoutDayRow {
		LocalDate getDate();

		Integer getMinutes();

		Integer getCalories();
	}
}
