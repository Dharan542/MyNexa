package com.mynexa.fitness.workout.dto;

public record ExerciseResponse(
		Long id,
		String name,
		Integer sets,
		Integer reps,
		Double weightKg,
		Double distanceKm,
		Integer durationMinutes) {
}
