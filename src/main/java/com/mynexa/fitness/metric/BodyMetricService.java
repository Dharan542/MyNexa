package com.mynexa.fitness.metric;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.mynexa.common.error.BadRequestException;
import com.mynexa.common.error.ResourceNotFoundException;
import com.mynexa.fitness.metric.dto.BodyMetricRequest;
import com.mynexa.fitness.metric.dto.BodyMetricResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BodyMetricService {

	private final BodyMetricRepository repository;

	public BodyMetricService(BodyMetricRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public List<BodyMetricResponse> list(LocalDate from, LocalDate to) {
		List<BodyMetric> metrics;
		if (from != null && to != null) {
			if (from.isAfter(to)) {
				throw new BadRequestException("'from' must be on or before 'to'");
			}
			metrics = repository.findByDateBetweenOrderByDateAscIdAsc(from, to);
		} else if (from != null) {
			metrics = repository.findByDateGreaterThanEqualOrderByDateAscIdAsc(from);
		} else if (to != null) {
			metrics = repository.findByDateLessThanEqualOrderByDateAscIdAsc(to);
		} else {
			metrics = repository.findAllByOrderByDateAscIdAsc();
		}
		return metrics.stream().map(BodyMetricService::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public Optional<BodyMetricResponse> latest() {
		return repository.findFirstByOrderByDateDescIdDesc().map(BodyMetricService::toResponse);
	}

	@Transactional(readOnly = true)
	public BodyMetricResponse get(long id) {
		return toResponse(find(id));
	}

	public BodyMetricResponse create(BodyMetricRequest request) {
		BodyMetric metric = new BodyMetric();
		apply(metric, request);
		return toResponse(repository.save(metric));
	}

	public BodyMetricResponse update(long id, BodyMetricRequest request) {
		BodyMetric metric = find(id);
		apply(metric, request);
		return toResponse(repository.saveAndFlush(metric));
	}

	public void delete(long id) {
		repository.delete(find(id));
	}

	private BodyMetric find(long id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Body metric", id));
	}

	private static void apply(BodyMetric metric, BodyMetricRequest request) {
		metric.setDate(request.date());
		metric.setWeightKg(request.weightKg());
		metric.setBodyFatPercent(request.bodyFatPercent());
		metric.setNotes(request.notes());
	}

	static BodyMetricResponse toResponse(BodyMetric metric) {
		return new BodyMetricResponse(metric.getId(), metric.getDate(), metric.getWeightKg(),
				metric.getBodyFatPercent(), metric.getNotes(), metric.getCreatedAt(), metric.getUpdatedAt());
	}
}
