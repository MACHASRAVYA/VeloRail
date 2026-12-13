package com.velorail.dto;


import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class GroupBookingRequest {

    @NotNull(message = "Train ID is required")
    private Long trainId;

    @NotEmpty(message = "Passenger list cannot be empty")
    @Valid
    private List<PassengerDetails> passengers;

    public GroupBookingRequest() {
    }

    public Long getTrainId() {
        return trainId;
    }

    public void setTrainId(Long trainId) {
        this.trainId = trainId;
    }

    public List<PassengerDetails> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<PassengerDetails> passengers) {
        this.passengers = passengers;
    }

    public static class PassengerDetails {

        @NotBlank(message = "Passenger name is required")
        private String passengerName;

        @NotNull(message = "Passenger age is required")
        @Min(value = 1, message = "Age must be at least 1")
        @Max(value = 120, message = "Age cannot exceed 120")
        private Integer passengerAge;

        public PassengerDetails() {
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
    }
}


