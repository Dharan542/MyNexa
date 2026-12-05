package com.mynexa.fitness.goal.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.mynexa.fitness.goal.GoalStatus;
import com.mynexa.fitness.goal.GoalType;

public record GoalResponse(
		Long id,
		String title,
		GoalType type,
		Double targetValue,
		LocalDate startDate,
		LocalDate endDate,
		GoalStatus status,
		GoalProgress progress,
		Instant createdAt,
		Instant updatedAt) {
}
