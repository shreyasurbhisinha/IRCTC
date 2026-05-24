package com.irctc.booking.dto.response;

import com.irctc.booking.entity.BookingStatus;

public class CancelBookingResponse {

    private String message;
    private String pnr;
    private BookingStatus status;

    public CancelBookingResponse(String message, String pnr, BookingStatus status) {
        this.message = message;
        this.pnr = pnr;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
