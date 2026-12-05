package com.mynexa.fitness.workout;

import java.net.URI;
import java.time.LocalDate;

import com.mynexa.common.api.PageResponse;
import com.mynexa.fitness.workout.dto.WorkoutRequest;
import com.mynexa.fitness.workout.dto.WorkoutResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/fitness/workouts")
@Tag(name = "Fitness - Workouts")
public class WorkoutController {

	private final WorkoutService service;

	public WorkoutController(WorkoutService service) {
		this.service = service;
	}

	@GetMapping
	@Operation(summary = "List workouts (newest first), optionally filtered by date range and type")
	public PageResponse<WorkoutResponse> list(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) WorkoutType type,
			@PageableDefault(size = 20)
			@SortDefault.SortDefaults({
					@SortDefault(sort = "date", direction = Sort.Direction.DESC),
					@SortDefault(sort = "id", direction = Sort.Direction.DESC)}) Pageable pageable) {
		return service.list(from, to, type, pageable);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get one workout with its exercises")
	public WorkoutResponse get(@PathVariable long id) {
		return service.get(id);
	}

	@PostMapping
	@Operation(summary = "Log a workout")
	public ResponseEntity<WorkoutResponse> create(@Valid @RequestBody WorkoutRequest request) {
		WorkoutResponse created = service.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(created.id()).toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Replace a workout, including its exercise list")
	public WorkoutResponse update(@PathVariable long id, @Valid @RequestBody WorkoutRequest request) {
		return service.update(id, request);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a workout")
	public ResponseEntity<Void> delete(@PathVariable long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}
}
