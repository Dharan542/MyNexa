package com.mynexa.fitness.metric;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import com.mynexa.fitness.metric.dto.BodyMetricRequest;
import com.mynexa.fitness.metric.dto.BodyMetricResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/fitness/body-metrics")
@Tag(name = "Fitness - Body metrics")
public class BodyMetricController {

	private final BodyMetricService service;

	public BodyMetricController(BodyMetricService service) {
		this.service = service;
	}

	@GetMapping
	@Operation(summary = "List body metrics (oldest first, chart-ready), optionally within a date range")
	public List<BodyMetricResponse> list(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		return service.list(from, to);
	}

	@GetMapping("/latest")
	@Operation(summary = "Most recent entry; 204 No Content when nothing is recorded yet")
	public ResponseEntity<BodyMetricResponse> latest() {
		return service.latest().map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get one body metric entry")
	public BodyMetricResponse get(@PathVariable long id) {
		return service.get(id);
	}

	@PostMapping
	@Operation(summary = "Record weight and/or body fat")
	public ResponseEntity<BodyMetricResponse> create(@Valid @RequestBody BodyMetricRequest request) {
		BodyMetricResponse created = service.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
				.buildAndExpand(created.id()).toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Replace a body metric entry")
	public BodyMetricResponse update(@PathVariable long id, @Valid @RequestBody BodyMetricRequest request) {
		return service.update(id, request);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a body metric entry")
	public ResponseEntity<Void> delete(@PathVariable long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}
}
