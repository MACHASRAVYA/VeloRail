
package com.velorail.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.velorail.dto.BookingRequest;
import com.velorail.dto.BookingResponse;
import com.velorail.model.Booking;
import com.velorail.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Convert Booking entity into BookingResponse DTO
    private BookingResponse convertToResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setBookingId(booking.getBookingId());
        response.setTrainId(booking.getTrain().getTrainId());
        response.setTrainName(booking.getTrain().getTrainName());
        response.setTrainNumber(booking.getTrain().getTrainNumber());
        response.setPassengerName(booking.getPassengerName());
        response.setPassengerAge(booking.getPassengerAge());
        response.setSeatNumber(booking.getSeatNumber());
        response.setBookingStatus(booking.getBookingStatus());
        response.setPaymentStatus(booking.getPaymentStatus());
        response.setFare(booking.getFare());
        response.setBookingDate(booking.getBookingDate());

        return response;
    }

    // Create a booking
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request) {

        Booking booking = bookingService.createBooking(
                request.getTrainId(),
                request.getPassengerName(),
                request.getPassengerAge());

        return ResponseEntity.ok(convertToResponse(booking));
    }

    // Cancel a booking
    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long bookingId) {

        Booking booking = bookingService.cancelBooking(bookingId);

        return ResponseEntity.ok(convertToResponse(booking));
    }

    // Get booking by ID
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable Long bookingId) {

        Booking booking = bookingService.getBookingById(bookingId);

        return ResponseEntity.ok(convertToResponse(booking));
    }

    // Get passenger booking history
    @GetMapping("/history")
    public ResponseEntity<List<BookingResponse>> getBookingHistory() {

        List<BookingResponse> responses = bookingService
                .getBookingHistory()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // Get all bookings for a train
    @GetMapping("/train/{trainId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByTrain(
            @PathVariable Long trainId) {

        List<BookingResponse> responses = bookingService
                .getBookingsByTrain(trainId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // ADMIN: Get all bookings across all trains
    @GetMapping("/admin/all")
    public ResponseEntity<List<BookingResponse>> getAllBookingsForAdmin() {

        List<BookingResponse> responses = bookingService
                .getAllBookingsForAdmin()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }
}
