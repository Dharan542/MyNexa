package com.mynexa.fitness.workout.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ExerciseRequest(
		@NotBlank @Size(max = 100) String name,
		@Min(1) @Max(100) Integer sets,
		@Min(1) @Max(1000) Integer reps,
		@PositiveOrZero @DecimalMax("1000") Double weightKg,
		@PositiveOrZero @DecimalMax("1000") Double distanceKm,
		@Min(0) @Max(1440) Integer durationMinutes) {
}
