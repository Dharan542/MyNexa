package com.mynexa.fitness.workout.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.mynexa.fitness.workout.WorkoutType;

public record WorkoutResponse(
		Long id,
		LocalDate date,
		WorkoutType type,
		String title,
		Integer durationMinutes,
		Integer caloriesBurned,
		String notes,
		List<ExerciseResponse> exercises,
		Instant createdAt,
		Instant updatedAt) {
}
