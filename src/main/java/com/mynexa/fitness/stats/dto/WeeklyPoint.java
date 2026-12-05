package com.mynexa.fitness.stats.dto;

import java.time.LocalDate;

/** One Monday-Sunday bucket of the weekly series. */
public record WeeklyPoint(LocalDate weekStart, long workouts, long minutes, long calories) {
}
