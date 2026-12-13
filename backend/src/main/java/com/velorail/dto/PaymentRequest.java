package com.velorail.dto;



import java.math.BigDecimal;

import com.velorail.enums.PaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;

public class PaymentRequest {

    private Long bookingId;

    private Long groupBookingId;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @AssertTrue(message = "Provide either bookingId or groupBookingId, not both")
    public boolean isExactlyOneBookingProvided() {
        return (bookingId != null && groupBookingId == null)
                || (bookingId == null && groupBookingId != null);
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getGroupBookingId() {
        return groupBookingId;
    }

    public void setGroupBookingId(Long groupBookingId) {
        this.groupBookingId = groupBookingId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}

