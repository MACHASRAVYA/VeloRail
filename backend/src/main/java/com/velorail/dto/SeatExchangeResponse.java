package com.velorail.dto;


import java.time.LocalDateTime;

import com.velorail.enums.ExchangeStatus;

public class SeatExchangeResponse {

    private Long exchangeId;

    private Long requesterBookingId;
    private String requesterName;
    private Integer requesterSeatNumber;

    private Long targetBookingId;
    private String targetName;
    private Integer targetSeatNumber;

    private Long trainId;
    private String trainName;

    private ExchangeStatus exchangeStatus;

    private LocalDateTime requestDate;
    private LocalDateTime responseDate;
    private LocalDateTime completionDate;

    public Long getExchangeId() {
        return exchangeId;
    }

    public void setExchangeId(Long exchangeId) {
        this.exchangeId = exchangeId;
    }

    public Long getRequesterBookingId() {
        return requesterBookingId;
    }

    public void setRequesterBookingId(Long requesterBookingId) {
        this.requesterBookingId = requesterBookingId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public Integer getRequesterSeatNumber() {
        return requesterSeatNumber;
    }

    public void setRequesterSeatNumber(Integer requesterSeatNumber) {
        this.requesterSeatNumber = requesterSeatNumber;
    }

    public Long getTargetBookingId() {
        return targetBookingId;
    }

    public void setTargetBookingId(Long targetBookingId) {
        this.targetBookingId = targetBookingId;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public Integer getTargetSeatNumber() {
        return targetSeatNumber;
    }

    public void setTargetSeatNumber(Integer targetSeatNumber) {
        this.targetSeatNumber = targetSeatNumber;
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

    public ExchangeStatus getExchangeStatus() {
        return exchangeStatus;
    }

    public void setExchangeStatus(ExchangeStatus exchangeStatus) {
        this.exchangeStatus = exchangeStatus;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDateTime getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(LocalDateTime responseDate) {
        this.responseDate = responseDate;
    }

    public LocalDateTime getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDateTime completionDate) {
        this.completionDate = completionDate;
    }
}

