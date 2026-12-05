package com.mynexa.fitness.metric.dto;

import java.time.Instant;
import java.time.LocalDate;

public record BodyMetricResponse(
		Long id,
		LocalDate date,
		Double weightKg,
		Double bodyFatPercent,
		String notes,
		Instant createdAt,
		Instant updatedAt) {
}
