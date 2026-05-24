package com.irctc.booking.dto.response;

import com.irctc.booking.entity.Train;

import java.time.LocalDate;

public class AvailabilityResponse {

    private Long trainId;
    private String trainName;
    private LocalDate journeyDate;
    private Integer availableSeats;
    private Integer totalSeats;

    public static AvailabilityResponse from(Train train, LocalDate journeyDate, int availableSeats) {
        AvailabilityResponse response = new AvailabilityResponse();
        response.setTrainId(train.getId());
        response.setTrainName(train.getTrainName());
        response.setJourneyDate(journeyDate);
        response.setAvailableSeats(availableSeats);
        response.setTotalSeats(train.getTotalSeats());
        return response;
    }

    public Long getTrainId() {
        return trainId;
    }

    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }

    public String getTrainName() {
        return trainName;
    }

    public void setTrainName(String trainName) {
        this.trainName = trainName;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }
}
