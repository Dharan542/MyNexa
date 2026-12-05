package com.mynexa.fitness.stats.dto;

import com.mynexa.fitness.workout.WorkoutType;

public record TypeTotals(WorkoutType type, long workouts, long minutes, long calories) {
}
