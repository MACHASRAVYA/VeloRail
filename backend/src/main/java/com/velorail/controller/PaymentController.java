package com.velorail.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.velorail.dto.PaymentRequest;
import com.velorail.dto.PaymentResponse;
import com.velorail.model.Payment;
import com.velorail.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    private PaymentResponse convertToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getPaymentId());

        if (payment.getBooking() != null) {
            response.setBookingId(
                    payment.getBooking().getBookingId());
        }

        if (payment.getGroupBooking() != null) {
            response.setGroupBookingId(
                    payment.getGroupBooking().getGroupBookingId());
        }

        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDate(payment.getPaymentDate());
        response.setTransactionReference(
                payment.getTransactionReference());

        return response;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request) {

        Payment payment = paymentService.createPayment(request);

        return ResponseEntity.ok(convertToResponse(payment));
    }

    @PutMapping("/{paymentId}/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @PathVariable Long paymentId,
            @RequestParam boolean success) {

        Payment payment =
                paymentService.processPayment(paymentId, success);

        return ResponseEntity.ok(convertToResponse(payment));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId) {

        Payment payment =
                paymentService.getPaymentById(paymentId);

        return ResponseEntity.ok(convertToResponse(payment));
    }

@PutMapping("/{paymentId}/refund")
public ResponseEntity<PaymentResponse> refundPayment(
        @PathVariable Long paymentId) {

    Payment payment = paymentService.refundPayment(paymentId);

    return ResponseEntity.ok(convertToResponse(payment));
}

@GetMapping("/booking/{bookingId}")
public ResponseEntity<List<PaymentResponse>> getPaymentsByBookingId(
        @PathVariable Long bookingId) {

    List<PaymentResponse> responses =
            paymentService.getPaymentsByBookingId(bookingId)
            .stream()
            .map(this::convertToResponse)
            .toList();

    return ResponseEntity.ok(responses);
}

@GetMapping("/group/{groupBookingId}")
public ResponseEntity<List<PaymentResponse>> getPaymentsByGroupBookingId(
        @PathVariable Long groupBookingId) {

    List<PaymentResponse> responses =
            paymentService.getPaymentsByGroupBookingId(groupBookingId)
            .stream()
            .map(this::convertToResponse)
            .toList();

    return ResponseEntity.ok(responses);
}

@GetMapping
public ResponseEntity<List<PaymentResponse>> getAllPayments() {

    List<PaymentResponse> responses =
            paymentService.getAllPayments()
            .stream()
            .map(this::convertToResponse)
            .toList();

    return ResponseEntity.ok(responses);
}

}
