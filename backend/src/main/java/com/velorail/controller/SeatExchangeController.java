
package com.velorail.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.velorail.dto.SeatExchangeRequest;
import com.velorail.dto.SeatExchangeResponse;
import com.velorail.model.SeatExchange;
import com.velorail.service.SeatExchangeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/seat-exchanges")
public class SeatExchangeController {

    private final SeatExchangeService seatExchangeService;

    public SeatExchangeController(
            SeatExchangeService seatExchangeService) {
        this.seatExchangeService = seatExchangeService;
    }

    // Create exchange request
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeatExchangeResponse createExchangeRequest(
            @Valid @RequestBody SeatExchangeRequest request) {

        SeatExchange exchange =
                seatExchangeService.createExchangeRequest(
                        request.getRequesterBookingId(),
                        request.getTargetBookingId());

        return convertToResponse(exchange);
    }

    // My outgoing requests
    @GetMapping("/my-requests")
    public List<SeatExchangeResponse> getMyExchangeRequests() {

        return seatExchangeService.getMyExchangeRequests()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Incoming requests
    @GetMapping("/incoming")
    public List<SeatExchangeResponse> getIncomingExchangeRequests() {

        return seatExchangeService.getIncomingExchangeRequests()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Accept or reject exchange request
    @PutMapping("/{exchangeId}/respond")
    public SeatExchangeResponse respondToExchange(
            @PathVariable Long exchangeId,
            @RequestParam boolean accept) {

        SeatExchange exchange =
                seatExchangeService.respondToExchange(exchangeId, accept);

        return convertToResponse(exchange);
    }

    // Cancel exchange request
    @PutMapping("/{exchangeId}/cancel")
    public SeatExchangeResponse cancelExchangeRequest(
            @PathVariable Long exchangeId) {

        SeatExchange exchange =
                seatExchangeService.cancelExchangeRequest(exchangeId);

        return convertToResponse(exchange);
    }

    // Get exchange by numeric ID only
    @GetMapping("/{exchangeId:\\d+}")
    public SeatExchangeResponse getExchangeById(
            @PathVariable Long exchangeId) {

        SeatExchange exchange =
                seatExchangeService.getExchangeById(exchangeId);

        return convertToResponse(exchange);
    }

    // Get all exchanges (admin)
    @GetMapping
    public List<SeatExchangeResponse> getAllExchanges() {

        return seatExchangeService.getAllExchanges()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Convert entity to response DTO
    private SeatExchangeResponse convertToResponse(
            SeatExchange exchange) {

        SeatExchangeResponse response = new SeatExchangeResponse();

        response.setExchangeId(exchange.getExchangeId());

        response.setRequesterBookingId(
                exchange.getRequesterBooking().getBookingId());

        response.setRequesterName(
                exchange.getRequesterBooking().getPassengerName());

        response.setRequesterSeatNumber(
                exchange.getRequesterBooking().getSeatNumber());

        response.setTargetBookingId(
                exchange.getTargetBooking().getBookingId());

        response.setTargetName(
                exchange.getTargetBooking().getPassengerName());

        response.setTargetSeatNumber(
                exchange.getTargetBooking().getSeatNumber());

        response.setTrainId(
                exchange.getRequesterBooking().getTrain().getTrainId());

        response.setTrainName(
                exchange.getRequesterBooking().getTrain().getTrainName());

        response.setExchangeStatus(exchange.getExchangeStatus());

        response.setRequestDate(exchange.getRequestDate());
        response.setResponseDate(exchange.getResponseDate());
        response.setCompletionDate(exchange.getCompletionDate());

        return response;
    }
}
