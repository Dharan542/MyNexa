package com.mynexa.fitness.metric;

import java.time.LocalDate;

import com.mynexa.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "fitness_body_metric", indexes = @Index(name = "idx_body_metric_date", columnList = "metricDate"))
public class BodyMetric extends BaseEntity {

	@Column(name = "metricDate", nullable = false)
	private LocalDate date;

	private Double weightKg;

	private Double bodyFatPercent;

	@Column(length = 1000)
	private String notes;

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public Double getWeightKg() {
		return weightKg;
	}

	public void setWeightKg(Double weightKg) {
		this.weightKg = weightKg;
	}

	public Double getBodyFatPercent() {
		return bodyFatPercent;
	}

	public void setBodyFatPercent(Double bodyFatPercent) {
		this.bodyFatPercent = bodyFatPercent;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
}
