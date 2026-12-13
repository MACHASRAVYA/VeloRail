
package com.velorail.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.velorail.dto.GroupBookingRequest;
import com.velorail.dto.GroupBookingResponse;
import com.velorail.dto.BookingResponse;
import com.velorail.model.Booking;
import com.velorail.model.GroupBooking;
import com.velorail.service.GroupBookingService;

@RestController
@RequestMapping("/api/group-bookings")
@CrossOrigin(origins = "*")
public class GroupBookingController {

    private final GroupBookingService groupBookingService;

    public GroupBookingController(
            GroupBookingService groupBookingService) {

        this.groupBookingService = groupBookingService;
    }

    // ==========================================
    // 1. CONVERT GROUP BOOKING TO RESPONSE
    // ==========================================

    private GroupBookingResponse convertToResponse(
            GroupBooking groupBooking) {

        GroupBookingResponse response = new GroupBookingResponse();

        response.setGroupBookingId(
                groupBooking.getGroupBookingId());

        response.setGroupCode(
                groupBooking.getGroupCode());

        response.setTrainId(
                groupBooking.getTrain().getTrainId());

        response.setTrainName(
                groupBooking.getTrain().getTrainName());

        response.setTrainNumber(
                groupBooking.getTrain().getTrainNumber());

        response.setPassengerCount(
                groupBooking.getPassengerCount());

        response.setTotalFare(
                groupBooking.getTotalFare());

        response.setDiscount(
                groupBooking.getDiscount());

        response.setFinalFare(
                groupBooking.getFinalFare());

        response.setBookingDate(
                groupBooking.getBookingDate());

        response.setBookingStatus(
                groupBooking.getBookingStatus().name());

        response.setPaymentStatus(
                groupBooking.getPaymentStatus().name());

        List<BookingResponse> bookingResponses =
                groupBooking.getBookings()
                .stream()
                .map(this::convertBookingToResponse)
                .collect(Collectors.toList());

        response.setBookings(bookingResponses);

        return response;
    }

    // ==========================================
    // 2. CONVERT INDIVIDUAL BOOKING TO RESPONSE
    // ==========================================

    private BookingResponse convertBookingToResponse(
            Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setBookingId(
                booking.getBookingId());

        response.setTrainId(
                booking.getTrain().getTrainId());

        response.setTrainName(
                booking.getTrain().getTrainName());

        response.setTrainNumber(
                booking.getTrain().getTrainNumber());

        response.setPassengerName(
                booking.getPassengerName());

        response.setPassengerAge(
                booking.getPassengerAge());

        response.setSeatNumber(
                booking.getSeatNumber());

        response.setBookingStatus(
                booking.getBookingStatus());

        response.setPaymentStatus(
                booking.getPaymentStatus());

        response.setFare(
                booking.getFare());

        response.setBookingDate(
                booking.getBookingDate());

        return response;
    }

    // ==========================================
    // 3. CREATE GROUP BOOKING
    // ==========================================

    @PostMapping
    public ResponseEntity<GroupBookingResponse> createGroupBooking(
            @Valid @RequestBody GroupBookingRequest request) {

        GroupBooking groupBooking =
                groupBookingService.createGroupBooking(request);

        return ResponseEntity.ok(
                convertToResponse(groupBooking));
    }

    // ==========================================
    // 4. GET GROUP BOOKING BY ID
    // ==========================================

    @GetMapping("/{groupBookingId}")
    public ResponseEntity<GroupBookingResponse> getGroupBookingById(
            @PathVariable Long groupBookingId) {

        GroupBooking groupBooking =
                groupBookingService.getGroupBookingById(
                        groupBookingId);

        return ResponseEntity.ok(
                convertToResponse(groupBooking));
    }

    // ==========================================
    // 5. GET GROUP BOOKING BY GROUP CODE
    // ==========================================

    @GetMapping("/code/{groupCode}")
    public ResponseEntity<GroupBookingResponse> getGroupBookingByCode(
            @PathVariable String groupCode) {

        GroupBooking groupBooking =
                groupBookingService.getGroupBookingByCode(
                        groupCode);

        return ResponseEntity.ok(
                convertToResponse(groupBooking));
    }

    // ==========================================
    // 6. GET ALL GROUP BOOKINGS - ADMIN ONLY
    // ==========================================

    @GetMapping
    public ResponseEntity<List<GroupBookingResponse>> getAllGroupBookings() {

        List<GroupBookingResponse> responses =
                groupBookingService.getAllGroupBookings()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }
}
