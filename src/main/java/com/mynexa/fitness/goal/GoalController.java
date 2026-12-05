package com.mynexa.fitness.goal;

import java.net.URI;
import java.util.List;

import com.mynexa.fitness.goal.dto.GoalRequest;
import com.mynexa.fitness.goal.dto.GoalResponse;
import com.mynexa.fitness.goal.dto.GoalStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/fitness/goals")
@Tag(name = "Fitness - Goals")
public class GoalController {

	private final GoalService service;

	public GoalController(GoalService service) {
		this.service = service;
	}

	@GetMapping
	@Operation(summary = "List goals (newest first) with live progress, optionally by status")
	public List<GoalResponse> list(@RequestParam(required = false) GoalStatus status) {
		return service.list(status);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get one goal with live progress")
	public GoalResponse get(@PathVariable long id) {
		return service.get(id);
	}

	@PostMapping
	@Operation(summary = "Create a goal (status starts as ACTIVE)")
	public ResponseEntity<GoalResponse> create(@Valid @RequestBody GoalRequest request) {
		GoalResponse created = service.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(created.id()).toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Replace a goal's details (status unchanged)")
	public GoalResponse update(@PathVariable long id, @Valid @RequestBody GoalRequest request) {
		return service.update(id, request);
	}

	@PatchMapping("/{id}/status")
	@Operation(summary = "Change a goal's status (ACTIVE, ACHIEVED, ABANDONED)")
	public GoalResponse updateStatus(@PathVariable long id, @Valid @RequestBody GoalStatusRequest request) {
		return service.updateStatus(id, request.status());
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a goal")
	public ResponseEntity<Void> delete(@PathVariable long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}
}
