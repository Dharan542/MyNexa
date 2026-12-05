package com.mynexa.fitness.workout;

import java.time.LocalDate;
import java.util.List;

import com.mynexa.common.api.PageResponse;
import com.mynexa.common.error.BadRequestException;
import com.mynexa.common.error.ResourceNotFoundException;
import com.mynexa.fitness.workout.dto.ExerciseRequest;
import com.mynexa.fitness.workout.dto.ExerciseResponse;
import com.mynexa.fitness.workout.dto.WorkoutRequest;
import com.mynexa.fitness.workout.dto.WorkoutResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WorkoutService {

	private final WorkoutRepository repository;

	public WorkoutService(WorkoutRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public PageResponse<WorkoutResponse> list(LocalDate from, LocalDate to, WorkoutType type, Pageable pageable) {
		if (from != null && to != null && from.isAfter(to)) {
			throw new BadRequestException("'from' must be on or before 'to'");
		}
		return PageResponse.of(repository.findAll(WorkoutSpecifications.matching(from, to, type), pageable),
				WorkoutService::toResponse);
	}

	@Transactional(readOnly = true)
	public WorkoutResponse get(long id) {
		return toResponse(find(id));
	}

	public WorkoutResponse create(WorkoutRequest request) {
		Workout workout = new Workout();
		apply(workout, request);
		return toResponse(repository.save(workout));
	}

	public WorkoutResponse update(long id, WorkoutRequest request) {
		Workout workout = find(id);
		apply(workout, request);
		return toResponse(repository.saveAndFlush(workout));
	}

	public void delete(long id) {
		repository.delete(find(id));
	}

	private Workout find(long id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workout", id));
	}

	private static void apply(Workout workout, WorkoutRequest request) {
		workout.setDate(request.date());
		workout.setType(request.type());
		workout.setTitle(request.title().trim());
		workout.setDurationMinutes(request.durationMinutes());
		workout.setCaloriesBurned(request.caloriesBurned());
		workout.setNotes(request.notes());
		List<WorkoutExercise> exercises = request.exercisesOrEmpty().stream()
				.map(WorkoutService::toEntity)
				.toList();
		workout.replaceExercises(exercises);
	}

	private static WorkoutExercise toEntity(ExerciseRequest request) {
		WorkoutExercise exercise = new WorkoutExercise();
		exercise.setName(request.name().trim());
		exercise.setSets(request.sets());
		exercise.setReps(request.reps());
		exercise.setWeightKg(request.weightKg());
		exercise.setDistanceKm(request.distanceKm());
		exercise.setDurationMinutes(request.durationMinutes());
		return exercise;
	}

	static WorkoutResponse toResponse(Workout workout) {
		List<ExerciseResponse> exercises = workout.getExercises().stream()
				.map(e -> new ExerciseResponse(e.getId(), e.getName(), e.getSets(), e.getReps(), e.getWeightKg(),
						e.getDistanceKm(), e.getDurationMinutes()))
				.toList();
		return new WorkoutResponse(workout.getId(), workout.getDate(), workout.getType(), workout.getTitle(),
				workout.getDurationMinutes(), workout.getCaloriesBurned(), workout.getNotes(), exercises,
				workout.getCreatedAt(), workout.getUpdatedAt());
	}
}
