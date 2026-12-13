
package com.velorail.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.velorail.model.Schedule;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByJourneyDate(LocalDate journeyDate);

    List<Schedule> findByTrain_Id(Long trainId);

    boolean existsByTrain_IdAndJourneyDate(Long trainId, LocalDate journeyDate);
}
