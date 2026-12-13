
package com.velorail.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.velorail.model.Booking;
import com.velorail.service.PaymentSimulationService;

@RestController
@RequestMapping("/api/payments")
public class PaymentSimulationController {

    private final PaymentSimulationService paymentSimulationService;

    public PaymentSimulationController(
            PaymentSimulationService paymentSimulationService) {
        this.paymentSimulationService = paymentSimulationService;
    }

    // Individual payment success
    @PostMapping("/bookings/{bookingId}/success")
    public ResponseEntity<Map<String, Object>> individualPaymentSuccess(
            @PathVariable Long bookingId) {

        Booking booking = paymentSimulationService
                .simulateIndividualPayment(bookingId, true);

        return bookingResponse(booking, "Payment simulated successfully");
    }

    // Individual payment failure
    @PostMapping("/bookings/{bookingId}/failure")
    public ResponseEntity<Map<String, Object>> individualPaymentFailure(
            @PathVariable Long bookingId) {

        Booking booking = paymentSimulationService
                .simulateIndividualPayment(bookingId, false);

        return bookingResponse(booking, "Payment marked as failed");
    }

    // Group passenger payment success
    @PostMapping("/groups/{groupCode}/bookings/{bookingId}/success")
    public ResponseEntity<Map<String, Object>> groupPaymentSuccess(
            @PathVariable String groupCode,
            @PathVariable Long bookingId) {

        Booking booking = paymentSimulationService
                .simulateGroupPassengerPayment(groupCode, bookingId, true);

        return bookingResponse(booking, "Group passenger payment successful");
    }

    // Group passenger payment failure
    @PostMapping("/groups/{groupCode}/bookings/{bookingId}/failure")
    public ResponseEntity<Map<String, Object>> groupPaymentFailure(
            @PathVariable String groupCode,
            @PathVariable Long bookingId) {

        Booking booking = paymentSimulationService
                .simulateGroupPassengerPayment(groupCode, bookingId, false);

        return bookingResponse(booking, "Group passenger payment failed");
    }

    // Group payment summary
    @GetMapping("/groups/{groupCode}/summary")
    public ResponseEntity<Map<String, Object>> getGroupPaymentSummary(
            @PathVariable String groupCode) {

        return ResponseEntity.ok(
                paymentSimulationService.getGroupPaymentSummary(groupCode));
    }

    private ResponseEntity<Map<String, Object>> bookingResponse(
            Booking booking, String message) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("message", message);
        response.put("bookingId", booking.getBookingId());
        response.put("paymentStatus", booking.getPaymentStatus().name());

        return ResponseEntity.ok(response);
    }
}
