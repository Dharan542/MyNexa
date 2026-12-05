package com.mynexa.fitness.metric.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** At least one measurement (weight or body fat) is required. */
public record BodyMetricRequest(
		@NotNull LocalDate date,
		@DecimalMin("20") @DecimalMax("500") Double weightKg,
		@DecimalMin("1") @DecimalMax("75") Double bodyFatPercent,
		@Size(max = 1000) String notes) {

	@JsonIgnore
	@AssertTrue(message = "weightKg or bodyFatPercent is required")
	public boolean isMeasurementPresent() {
		return weightKg != null || bodyFatPercent != null;
	}
}
