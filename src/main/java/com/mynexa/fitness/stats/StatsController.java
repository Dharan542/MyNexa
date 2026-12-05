package com.mynexa.fitness.stats;

import java.time.LocalDate;
import java.util.List;

import com.mynexa.fitness.stats.dto.FitnessSummary;
import com.mynexa.fitness.stats.dto.WeeklyPoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fitness/stats")
@Tag(name = "Fitness - Stats")
public class StatsController {

	private final StatsService service;

	public StatsController(StatsService service) {
		this.service = service;
	}

	@GetMapping("/summary")
	@Operation(summary = "Totals, per-type breakdown, streak and weight change (default: last 30 days)")
	public FitnessSummary summary(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		return service.summary(from, to);
	}

	@GetMapping("/weekly")
	@Operation(summary = "Weekly series for charts: the last N weeks, oldest first, current week last")
	public List<WeeklyPoint> weekly(@RequestParam(defaultValue = "8") @Min(1) @Max(52) int weeks) {
		return service.weekly(weeks);
	}
}
