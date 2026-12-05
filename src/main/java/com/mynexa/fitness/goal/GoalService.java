package com.mynexa.fitness.goal;

import java.util.List;

import com.mynexa.common.error.ResourceNotFoundException;
import com.mynexa.fitness.goal.dto.GoalRequest;
import com.mynexa.fitness.goal.dto.GoalResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GoalService {

	private final GoalRepository repository;
	private final GoalProgressCalculator calculator;

	public GoalService(GoalRepository repository, GoalProgressCalculator calculator) {
		this.repository = repository;
		this.calculator = calculator;
	}

	@Transactional(readOnly = true)
	public List<GoalResponse> list(GoalStatus status) {
		List<Goal> goals = status == null
				? repository.findAllByOrderByIdDesc()
				: repository.findByStatusOrderByIdDesc(status);
		return goals.stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public GoalResponse get(long id) {
		return toResponse(find(id));
	}

	public GoalResponse create(GoalRequest request) {
		Goal goal = new Goal();
		apply(goal, request);
		return toResponse(repository.save(goal));
	}

	public GoalResponse update(long id, GoalRequest request) {
		Goal goal = find(id);
		apply(goal, request);
		return toResponse(repository.saveAndFlush(goal));
	}

	public GoalResponse updateStatus(long id, GoalStatus status) {
		Goal goal = find(id);
		goal.setStatus(status);
		return toResponse(repository.saveAndFlush(goal));
	}

	public void delete(long id) {
		repository.delete(find(id));
	}

	private Goal find(long id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Goal", id));
	}

	private static void apply(Goal goal, GoalRequest request) {
		goal.setTitle(request.title().trim());
		goal.setType(request.type());
		goal.setTargetValue(request.targetValue());
		goal.setStartDate(request.startDate());
		goal.setEndDate(request.endDate());
	}

	private GoalResponse toResponse(Goal goal) {
		return new GoalResponse(goal.getId(), goal.getTitle(), goal.getType(), goal.getTargetValue(),
				goal.getStartDate(), goal.getEndDate(), goal.getStatus(), calculator.calculate(goal),
				goal.getCreatedAt(), goal.getUpdatedAt());
	}
}
