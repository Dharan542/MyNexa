package com.mynexa.fitness.goal;

public enum GoalType {
	/** Number of workouts in the current Monday-Sunday week. */
	WORKOUTS_PER_WEEK,
	/** Workout minutes in the current week. */
	ACTIVE_MINUTES_PER_WEEK,
	/** Calories burned in the current week. */
	CALORIES_PER_WEEK,
	/** Reach a body weight (kg), up or down from the weight at the goal's start. */
	TARGET_WEIGHT;

	public boolean isWeekly() {
		return this != TARGET_WEIGHT;
	}
}
