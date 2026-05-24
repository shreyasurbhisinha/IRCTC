package com.irctc.booking.service;

import com.irctc.booking.dto.request.BookingRequest;
import com.irctc.booking.dto.response.BookingResponse;
import com.irctc.booking.dto.response.CancelBookingResponse;
import com.irctc.booking.entity.*;
import com.irctc.booking.exception.BadRequestException;
import com.irctc.booking.exception.NoSeatsAvailableException;
import com.irctc.booking.exception.ResourceNotFoundException;
import com.irctc.booking.repository.BookingRepository;
import com.irctc.booking.repository.TrainScheduleRepository;
import com.irctc.booking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BookingService {

    private static final String PNR_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BookingRepository bookingRepository;
    private final TrainScheduleRepository trainScheduleRepository;
    private final TrainService trainService;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            TrainScheduleRepository trainScheduleRepository,
            TrainService trainService,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.trainScheduleRepository = trainScheduleRepository;
        this.trainService = trainService;
        this.userRepository = userRepository;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request, Long userId) {
        Train train = trainService.findTrainById(request.getTrainId());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        trainService.getOrCreateSchedule(train, request.getJourneyDate());

        TrainSchedule schedule = trainScheduleRepository
                .findByTrainIdAndJourneyDateForUpdate(train.getId(), request.getJourneyDate())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));

        if (schedule.getAvailableSeats() <= 0) {
            throw new NoSeatsAvailableException("No seats available for this train on the selected date");
        }

        int seatNumber = allocateSeat(train, request.getJourneyDate());

        Booking booking = new Booking();
        booking.setPnr(generateUniquePnr());
        booking.setUser(user);
        booking.setTrain(train);
        booking.setJourneyDate(request.getJourneyDate());
        booking.setSeatNumber(seatNumber);
        booking.setPassengerName(request.getPassengerName());
        booking.setPassengerAge(request.getPassengerAge());
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        schedule.setAvailableSeats(schedule.getAvailableSeats() - 1);
        trainScheduleRepository.save(schedule);

        Booking saved = bookingRepository.save(booking);
        return BookingResponse.fromEntity(saved);
    }

    public List<BookingResponse> getMyBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(BookingResponse::fromEntity)
                .toList();
    }

    @Transactional
    public CancelBookingResponse cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only cancel your own bookings");
        }

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        TrainSchedule schedule = trainScheduleRepository
                .findByTrainIdAndJourneyDateForUpdate(booking.getTrain().getId(), booking.getJourneyDate())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));

        schedule.setAvailableSeats(schedule.getAvailableSeats() + 1);
        trainScheduleRepository.save(schedule);

        return new CancelBookingResponse(
                "Booking cancelled successfully",
                booking.getPnr(),
                BookingStatus.CANCELLED);
    }

    private int allocateSeat(Train train, LocalDate journeyDate) {
        List<Integer> bookedSeats = bookingRepository.findSeatNumbersByTrainAndDateAndStatus(
                train.getId(), journeyDate, BookingStatus.CONFIRMED);
        Set<Integer> bookedSet = new HashSet<>(bookedSeats);

        for (int seat = 1; seat <= train.getTotalSeats(); seat++) {
            if (!bookedSet.contains(seat)) {
                return seat;
            }
        }

        throw new NoSeatsAvailableException("No seats available for this train on the selected date");
    }

    private String generateUniquePnr() {
        String pnr;
        do {
            pnr = "PNR" + randomString(7);
        } while (bookingRepository.existsByPnr(pnr));
        return pnr;
    }

    private String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(PNR_CHARS.charAt(RANDOM.nextInt(PNR_CHARS.length())));
        }
        return sb.toString();
    }
}
