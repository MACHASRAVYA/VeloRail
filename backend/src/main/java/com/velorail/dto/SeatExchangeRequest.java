package com.velorail.dto;



import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SeatExchangeRequest {

    @NotNull(message = "Requester booking ID is required")
    @Positive(message = "Requester booking ID must be positive")
    private Long requesterBookingId;

    @NotNull(message = "Target booking ID is required")
    @Positive(message = "Target booking ID must be positive")
    private Long targetBookingId;

    public Long getRequesterBookingId() {
        return requesterBookingId;
    }

    public void setRequesterBookingId(Long requesterBookingId) {
        this.requesterBookingId = requesterBookingId;
    }

    public Long getTargetBookingId() {
        return targetBookingId;
    }

    public void setTargetBookingId(Long targetBookingId) {
        this.targetBookingId = targetBookingId;
    }
}
