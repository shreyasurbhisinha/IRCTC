package com.irctc.booking.service;

import com.irctc.booking.dto.request.TrainRequest;
import com.irctc.booking.dto.response.AvailabilityResponse;
import com.irctc.booking.dto.response.TrainResponse;
import com.irctc.booking.dto.response.TrainSearchResponse;
import com.irctc.booking.entity.Train;
import com.irctc.booking.entity.TrainSchedule;
import com.irctc.booking.exception.BadRequestException;
import com.irctc.booking.exception.ResourceNotFoundException;
import com.irctc.booking.repository.TrainRepository;
import com.irctc.booking.repository.TrainScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TrainService {

    private final TrainRepository trainRepository;
    private final TrainScheduleRepository trainScheduleRepository;

    public TrainService(TrainRepository trainRepository, TrainScheduleRepository trainScheduleRepository) {
        this.trainRepository = trainRepository;
        this.trainScheduleRepository = trainScheduleRepository;
    }

    public TrainResponse createTrain(TrainRequest request) {
        if (trainRepository.existsByTrainNumber(request.getTrainNumber())) {
            throw new BadRequestException("Train number already exists");
        }
        Train train = mapToEntity(new Train(), request);
        return TrainResponse.fromEntity(trainRepository.save(train));
    }

    public List<TrainResponse> getAllTrains() {
        return trainRepository.findAll().stream()
                .map(TrainResponse::fromEntity)
                .toList();
    }

    public TrainResponse getTrainById(Long id) {
        Train train = findTrainById(id);
        return TrainResponse.fromEntity(train);
    }

    public TrainResponse updateTrain(Long id, TrainRequest request) {
        Train train = findTrainById(id);
        trainRepository.findByTrainNumber(request.getTrainNumber())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Train number already exists");
                });
        mapToEntity(train, request);
        return TrainResponse.fromEntity(trainRepository.save(train));
    }

    public void deleteTrain(Long id) {
        Train train = findTrainById(id);
        trainRepository.delete(train);
    }

    @Transactional
    public List<TrainSearchResponse> searchTrains(String source, String destination, LocalDate date) {
        List<Train> trains = trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source, destination);

        return trains.stream()
                .map(train -> {
                    TrainSchedule schedule = getOrCreateSchedule(train, date);
                    return TrainSearchResponse.from(train, schedule.getAvailableSeats());
                })
                .toList();
    }

    @Transactional
    public AvailabilityResponse getAvailability(Long trainId, LocalDate date) {
        Train train = findTrainById(trainId);
        TrainSchedule schedule = getOrCreateSchedule(train, date);
        return AvailabilityResponse.from(train, date, schedule.getAvailableSeats());
    }

    @Transactional
    public TrainSchedule getOrCreateSchedule(Train train, LocalDate date) {
        return trainScheduleRepository.findByTrainIdAndJourneyDate(train.getId(), date)
                .orElseGet(() -> {
                    TrainSchedule schedule = new TrainSchedule();
                    schedule.setTrain(train);
                    schedule.setJourneyDate(date);
                    schedule.setAvailableSeats(train.getTotalSeats());
                    return trainScheduleRepository.save(schedule);
                });
    }

    public Train findTrainById(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train not found with id: " + id));
    }

    private Train mapToEntity(Train train, TrainRequest request) {
        train.setTrainNumber(request.getTrainNumber());
        train.setTrainName(request.getTrainName());
        train.setSource(request.getSource());
        train.setDestination(request.getDestination());
        train.setTotalSeats(request.getTotalSeats());
        train.setDepartureTime(request.getDepartureTime());
        train.setArrivalTime(request.getArrivalTime());
        return train;
    }
}
