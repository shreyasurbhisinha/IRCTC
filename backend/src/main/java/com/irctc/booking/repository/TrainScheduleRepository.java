package com.irctc.booking.repository;

import com.irctc.booking.entity.TrainSchedule;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface TrainScheduleRepository extends JpaRepository<TrainSchedule, Long> {

    Optional<TrainSchedule> findByTrainIdAndJourneyDate(Long trainId, LocalDate journeyDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM TrainSchedule s WHERE s.train.id = :trainId AND s.journeyDate = :journeyDate")
    Optional<TrainSchedule> findByTrainIdAndJourneyDateForUpdate(
            @Param("trainId") Long trainId,
            @Param("journeyDate") LocalDate journeyDate);
}
