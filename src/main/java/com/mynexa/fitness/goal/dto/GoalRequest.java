package com.mynexa.fitness.goal.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mynexa.fitness.goal.GoalType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Body for creating or replacing a goal. Status is changed separately via PATCH /{id}/status. */
public record GoalRequest(
		@NotBlank @Size(max = 100) String title,
		@NotNull GoalType type,
		@NotNull @Positive @DecimalMax("100000") Double targetValue,
		@NotNull LocalDate startDate,
		LocalDate endDate) {

	@JsonIgnore
	@AssertTrue(message = "endDate must be on or after startDate")
	public boolean isDateRangeValid() {
		return startDate == null || endDate == null || !endDate.isBefore(startDate);
	}

	@JsonIgnore
	@AssertTrue(message = "TARGET_WEIGHT targetValue must be between 20 and 500 kg")
	public boolean isTargetWeightValid() {
		return type != GoalType.TARGET_WEIGHT || targetValue == null || (targetValue >= 20 && targetValue <= 500);
	}
}
