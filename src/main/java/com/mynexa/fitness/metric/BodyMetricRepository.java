package com.mynexa.fitness.metric;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BodyMetricRepository extends JpaRepository<BodyMetric, Long> {

	List<BodyMetric> findAllByOrderByDateAscIdAsc();

	List<BodyMetric> findByDateGreaterThanEqualOrderByDateAscIdAsc(LocalDate from);

	List<BodyMetric> findByDateLessThanEqualOrderByDateAscIdAsc(LocalDate to);

	List<BodyMetric> findByDateBetweenOrderByDateAscIdAsc(LocalDate from, LocalDate to);

	Optional<BodyMetric> findFirstByOrderByDateDescIdDesc();

	/** Latest weight entry on or before a date. */
	Optional<BodyMetric> findFirstByWeightKgNotNullAndDateLessThanEqualOrderByDateDescIdDesc(LocalDate date);

	/** Earliest weight entry on or after a date. */
	Optional<BodyMetric> findFirstByWeightKgNotNullAndDateGreaterThanEqualOrderByDateAscIdAsc(LocalDate date);

	Optional<BodyMetric> findFirstByWeightKgNotNullAndDateBetweenOrderByDateAscIdAsc(LocalDate from, LocalDate to);

	Optional<BodyMetric> findFirstByWeightKgNotNullAndDateBetweenOrderByDateDescIdDesc(LocalDate from, LocalDate to);
}
