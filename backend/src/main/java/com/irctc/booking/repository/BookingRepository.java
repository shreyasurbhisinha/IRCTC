package com.irctc.booking.repository;

import com.irctc.booking.entity.Booking;
import com.irctc.booking.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Booking> findByPnr(String pnr);

    boolean existsByPnr(String pnr);

    @Query("SELECT b.seatNumber FROM Booking b WHERE b.train.id = :trainId AND b.journeyDate = :journeyDate AND b.bookingStatus = :status")
    List<Integer> findSeatNumbersByTrainAndDateAndStatus(
            @Param("trainId") Long trainId,
            @Param("journeyDate") LocalDate journeyDate,
            @Param("status") BookingStatus status);
}
