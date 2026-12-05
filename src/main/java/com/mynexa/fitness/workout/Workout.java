package com.mynexa.fitness.workout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.mynexa.common.persistence.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "fitness_workout", indexes = @Index(name = "idx_workout_date", columnList = "workoutDate"))
public class Workout extends BaseEntity {

	@Column(name = "workoutDate", nullable = false)
	private LocalDate date;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private WorkoutType type;

	@Column(nullable = false, length = 100)
	private String title;

	@Column(nullable = false)
	private Integer durationMinutes;

	private Integer caloriesBurned;

	@Column(length = 1000)
	private String notes;

	@OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("position ASC")
	@BatchSize(size = 100)
	private List<WorkoutExercise> exercises = new ArrayList<>();

	/** Replaces all exercises, keeping the JPA collection instance so orphan removal works. */
	public void replaceExercises(List<WorkoutExercise> newExercises) {
		exercises.clear();
		for (int i = 0; i < newExercises.size(); i++) {
			WorkoutExercise exercise = newExercises.get(i);
			exercise.setWorkout(this);
			exercise.setPosition(i);
			exercises.add(exercise);
		}
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public WorkoutType getType() {
		return type;
	}

	public void setType(WorkoutType type) {
		this.type = type;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Integer getDurationMinutes() {
		return durationMinutes;
	}

	public void setDurationMinutes(Integer durationMinutes) {
		this.durationMinutes = durationMinutes;
	}

	public Integer getCaloriesBurned() {
		return caloriesBurned;
	}

	public void setCaloriesBurned(Integer caloriesBurned) {
		this.caloriesBurned = caloriesBurned;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public List<WorkoutExercise> getExercises() {
		return exercises;
	}
}
