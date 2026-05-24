package com.irctc.booking.repository;

import com.irctc.booking.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainRepository extends JpaRepository<Train, Long> {
    Optional<Train> findByTrainNumber(String trainNumber);
    List<Train> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);
    boolean existsByTrainNumber(String trainNumber);
}
