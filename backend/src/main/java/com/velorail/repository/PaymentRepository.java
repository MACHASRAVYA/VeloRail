package com.velorail.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.velorail.model.Payment;
import com.velorail.enums.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBooking_BookingId(Long bookingId);

    List<Payment> findByGroupBooking_GroupBookingId(Long groupBookingId);

    Optional<Payment> findByTransactionReference(String transactionReference);

    boolean existsByBooking_BookingIdAndPaymentStatus(
            Long bookingId, PaymentStatus paymentStatus);

    boolean existsByGroupBooking_GroupBookingIdAndPaymentStatus(
            Long groupBookingId, PaymentStatus paymentStatus);
}

