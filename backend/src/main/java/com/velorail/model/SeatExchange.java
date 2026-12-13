
package com.velorail.model;

import java.time.LocalDateTime;

import com.velorail.enums.ExchangeStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "seat_exchanges")
public class SeatExchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exchange_id")
    private Long exchangeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_booking_id", nullable = false)
    private Booking requesterBooking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_booking_id", nullable = false)
    private Booking targetBooking;

    @Enumerated(EnumType.STRING)
    @Column(name = "exchange_status", nullable = false)
    private ExchangeStatus exchangeStatus = ExchangeStatus.PENDING;

    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate = LocalDateTime.now();

    @Column(name = "response_date")
    private LocalDateTime responseDate;

    @Column(name = "completion_date")
    private LocalDateTime completionDate;

    public SeatExchange() {
    }

    public Long getExchangeId() {
        return exchangeId;
    }

    public void setExchangeId(Long exchangeId) {
        this.exchangeId = exchangeId;
    }

    public Booking getRequesterBooking() {
        return requesterBooking;
    }

    public void setRequesterBooking(Booking requesterBooking) {
        this.requesterBooking = requesterBooking;
    }

    public Booking getTargetBooking() {
        return targetBooking;
    }

    public void setTargetBooking(Booking targetBooking) {
        this.targetBooking = targetBooking;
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
