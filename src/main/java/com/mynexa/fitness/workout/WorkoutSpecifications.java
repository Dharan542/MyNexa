package com.mynexa.fitness.workout;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

final class WorkoutSpecifications {

	private WorkoutSpecifications() {
	}

	static Specification<Workout> matching(LocalDate from, LocalDate to, WorkoutType type) {
		return (root, query, cb) -> {
			var predicate = cb.conjunction();
			if (from != null) {
				predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("date"), from));
			}
			if (to != null) {
				predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("date"), to));
			}
			if (type != null) {
				predicate = cb.and(predicate, cb.equal(root.get("type"), type));
			}
			return predicate;
		};
	}
}
