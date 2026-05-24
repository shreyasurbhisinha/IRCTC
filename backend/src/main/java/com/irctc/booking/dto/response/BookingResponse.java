package com.irctc.booking.dto.response;

import com.irctc.booking.entity.Booking;
import com.irctc.booking.entity.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingResponse {

    private Long id;
    private String pnr;
    private Integer seatNumber;
    private BookingStatus status;
    private String trainName;
    private String trainNumber;
    private String source;
    private String destination;
    private LocalDate journeyDate;
    private String passengerName;
    private Integer passengerAge;
    private LocalDateTime createdAt;

    public static BookingResponse fromEntity(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setPnr(booking.getPnr());
        response.setSeatNumber(booking.getSeatNumber());
        response.setStatus(booking.getBookingStatus());
        response.setTrainName(booking.getTrain().getTrainName());
        response.setTrainNumber(booking.getTrain().getTrainNumber());
        response.setSource(booking.getTrain().getSource());
        response.setDestination(booking.getTrain().getDestination());
        response.setJourneyDate(booking.getJourneyDate());
        response.setPassengerName(booking.getPassengerName());
        response.setPassengerAge(booking.getPassengerAge());
        response.setCreatedAt(booking.getCreatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getTrainName() {
        return trainName;
    }

    public void setTrainName(String trainName) {
        this.trainName = trainName;
    }

    public String getTrainNumber() {
        return trainNumber;
    }

    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public Integer getPassengerAge() {
        return passengerAge;
    }

    public void setPassengerAge(Integer passengerAge) {
        this.passengerAge = passengerAge;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
