package com.mynexa.fitness.workout.dto;

import java.time.LocalDate;
import java.util.List;

import com.mynexa.fitness.workout.WorkoutType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Body for creating or fully replacing a workout (PUT replaces the exercise list too). */
public record WorkoutRequest(
		@NotNull LocalDate date,
		@NotNull WorkoutType type,
		@NotBlank @Size(max = 100) String title,
		@NotNull @Min(1) @Max(1440) Integer durationMinutes,
		@PositiveOrZero @Max(20000) Integer caloriesBurned,
		@Size(max = 1000) String notes,
		@Size(max = 50) List<@Valid @NotNull ExerciseRequest> exercises) {

	public List<ExerciseRequest> exercisesOrEmpty() {
		return exercises == null ? List.of() : exercises;
	}
}
