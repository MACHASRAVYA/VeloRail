
package com.velorail.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.velorail.enums.BookingStatus;
import com.velorail.enums.ExchangeStatus;
import com.velorail.enums.UserRole;
import com.velorail.model.Booking;
import com.velorail.model.SeatExchange;
import com.velorail.model.User;
import com.velorail.repository.BookingRepository;
import com.velorail.repository.SeatExchangeRepository;
import com.velorail.repository.UserRepository;

@Service
public class SeatExchangeService {

    private final BookingRepository bookingRepository;
    private final SeatExchangeRepository seatExchangeRepository;
    private final UserRepository userRepository;

    public SeatExchangeService(
            BookingRepository bookingRepository,
            SeatExchangeRepository seatExchangeRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.seatExchangeRepository = seatExchangeRepository;
        this.userRepository = userRepository;
    }

    // Create an exchange request
    @Transactional
    public SeatExchange createExchangeRequest(
            Long requesterBookingId,
            Long targetBookingId) {

        if (requesterBookingId.equals(targetBookingId)) {
            throw new RuntimeException(
                    "A booking cannot exchange seats with itself");
        }

        Long firstId = Math.min(requesterBookingId, targetBookingId);
        Long secondId = Math.max(requesterBookingId, targetBookingId);

        Booking firstBooking = bookingRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new RuntimeException(
                        "Booking not found with ID: " + firstId));

        Booking secondBooking = bookingRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new RuntimeException(
                        "Booking not found with ID: " + secondId));

        Booking requesterBooking = requesterBookingId.equals(firstId)
                ? firstBooking : secondBooking;

        Booking targetBooking = targetBookingId.equals(firstId)
                ? firstBooking : secondBooking;

        User currentUser = getAuthenticatedUser();

        checkOwnership(requesterBooking.getUser(), currentUser);

        if (requesterBooking.getBookingStatus() != BookingStatus.CONFIRMED
                || targetBooking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Both bookings must be confirmed for seat exchange");
        }

        Long requesterTrainId = requesterBooking.getTrain().getTrainId();
        Long targetTrainId = targetBooking.getTrain().getTrainId();

        if (!requesterTrainId.equals(targetTrainId)) {
            throw new RuntimeException(
                    "Seat exchange is allowed only on the same train");
        }

        if (requesterBooking.getSeatNumber() == null
                || targetBooking.getSeatNumber() == null) {
            throw new RuntimeException(
                    "Both bookings must have allocated seats");
        }

        boolean alreadyPending =
                seatExchangeRepository.existsPendingExchangeForBookings(
                        ExchangeStatus.PENDING,
                        List.of(requesterBookingId, targetBookingId));

        if (alreadyPending) {
            throw new RuntimeException(
                    "One of these bookings already has a pending exchange request");
        }

        SeatExchange exchange = new SeatExchange();

        exchange.setRequesterBooking(requesterBooking);
        exchange.setTargetBooking(targetBooking);
        exchange.setExchangeStatus(ExchangeStatus.PENDING);
        exchange.setRequestDate(LocalDateTime.now());

        SeatExchange savedExchange =
                seatExchangeRepository.save(exchange);

        return seatExchangeRepository
                .findByIdWithBookings(savedExchange.getExchangeId())
                .orElseThrow(() -> new RuntimeException(
                        "Could not retrieve the created seat exchange"));
    }

    // Get exchange by ID
    @Transactional(readOnly = true)
    public SeatExchange getExchangeById(Long exchangeId) {

        SeatExchange exchange = seatExchangeRepository
                .findByIdWithBookings(exchangeId)
                .orElseThrow(() -> new RuntimeException(
                        "Seat exchange not found with ID: " + exchangeId));

        User currentUser = getAuthenticatedUser();

        checkExchangeAccess(exchange, currentUser);

        return exchange;
    }

    // Get requests created by the logged-in user
    @Transactional(readOnly = true)
    public List<SeatExchange> getMyExchangeRequests() {

        User currentUser = getAuthenticatedUser();

        return seatExchangeRepository.findMyRequests(
                currentUser.getUserId());
    }

    // Get requests received by the logged-in user
    @Transactional(readOnly = true)
    public List<SeatExchange> getIncomingExchangeRequests() {

        User currentUser = getAuthenticatedUser();

        return seatExchangeRepository.findIncomingRequests(
                currentUser.getUserId());
    }

    // Get all exchange requests (admin only)
    @Transactional(readOnly = true)
    public List<SeatExchange> getAllExchanges() {

        User currentUser = getAuthenticatedUser();

        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all seat exchanges");
        }

        return seatExchangeRepository.findAllWithBookings();
    }

    // Accept or reject an exchange request
    @Transactional
    public SeatExchange respondToExchange(
            Long exchangeId,
            boolean accept) {

        SeatExchange exchange = seatExchangeRepository
                .findByIdForUpdate(exchangeId)
                .orElseThrow(() -> new RuntimeException(
                        "Seat exchange not found with ID: " + exchangeId));

        User currentUser = getAuthenticatedUser();

        checkOwnership(
                exchange.getTargetBooking().getUser(),
                currentUser);

        if (exchange.getExchangeStatus() != ExchangeStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending exchange requests can be processed");
        }

        Long requesterId =
                exchange.getRequesterBooking().getBookingId();

        Long targetId =
                exchange.getTargetBooking().getBookingId();

        Long firstId = Math.min(requesterId, targetId);
        Long secondId = Math.max(requesterId, targetId);

        Booking firstBooking = bookingRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new RuntimeException(
                        "Booking not found with ID: " + firstId));

        Booking secondBooking = bookingRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new RuntimeException(
                        "Booking not found with ID: " + secondId));

        Booking requesterBooking = requesterId.equals(firstId)
                ? firstBooking : secondBooking;

        Booking targetBooking = targetId.equals(firstId)
                ? firstBooking : secondBooking;

        if (requesterBooking.getBookingStatus() != BookingStatus.CONFIRMED
                || targetBooking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Both bookings must remain confirmed");
        }

        if (!requesterBooking.getTrain().getTrainId()
                .equals(targetBooking.getTrain().getTrainId())) {
            throw new RuntimeException(
                    "Both bookings must belong to the same train");
        }

        if (!accept) {
            exchange.setExchangeStatus(ExchangeStatus.REJECTED);
            exchange.setResponseDate(LocalDateTime.now());

            seatExchangeRepository.save(exchange);

            return seatExchangeRepository
                    .findByIdWithBookings(exchangeId)
                    .orElseThrow(() -> new RuntimeException(
                            "Could not retrieve the rejected exchange"));
        }

        if (requesterBooking.getSeatNumber() == null
                || targetBooking.getSeatNumber() == null) {
            throw new RuntimeException(
                    "Both bookings must have allocated seats");
        }

        Integer requesterSeat = requesterBooking.getSeatNumber();

        requesterBooking.setSeatNumber(targetBooking.getSeatNumber());
        targetBooking.setSeatNumber(requesterSeat);

        bookingRepository.save(requesterBooking);
        bookingRepository.save(targetBooking);

        exchange.setExchangeStatus(ExchangeStatus.ACCEPTED);
        exchange.setResponseDate(LocalDateTime.now());
        exchange.setCompletionDate(LocalDateTime.now());

        seatExchangeRepository.save(exchange);

        return seatExchangeRepository
                .findByIdWithBookings(exchangeId)
                .orElseThrow(() -> new RuntimeException(
                        "Could not retrieve the completed exchange"));
    }

    // Cancel a pending exchange request
    @Transactional
    public SeatExchange cancelExchangeRequest(Long exchangeId) {

        SeatExchange exchange = seatExchangeRepository
                .findByIdForUpdate(exchangeId)
                .orElseThrow(() -> new RuntimeException(
                        "Seat exchange not found with ID: " + exchangeId));

        User currentUser = getAuthenticatedUser();

        checkOwnership(
                exchange.getRequesterBooking().getUser(),
                currentUser);

        if (exchange.getExchangeStatus() != ExchangeStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending exchange requests can be cancelled");
        }

        exchange.setExchangeStatus(ExchangeStatus.CANCELLED);
        exchange.setResponseDate(LocalDateTime.now());

        seatExchangeRepository.save(exchange);

        return seatExchangeRepository
                .findByIdWithBookings(exchangeId)
                .orElseThrow(() -> new RuntimeException(
                        "Could not retrieve the cancelled exchange"));
    }

    // Get currently authenticated user
    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found"));
    }

    // Check booking ownership
    private void checkOwnership(User owner, User currentUser) {

        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        if (owner == null
                || !owner.getUserId().equals(currentUser.getUserId())) {
            throw new AccessDeniedException(
                    "You are not authorized to access this seat exchange");
        }
    }

    // Check exchange access
    private void checkExchangeAccess(
            SeatExchange exchange,
            User currentUser) {

        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        Long currentUserId = currentUser.getUserId();

        User requester = exchange.getRequesterBooking().getUser();
        User target = exchange.getTargetBooking().getUser();

        boolean isRequester = requester != null
                && requester.getUserId().equals(currentUserId);

        boolean isTarget = target != null
                && target.getUserId().equals(currentUserId);

        if (!isRequester && !isTarget) {
            throw new AccessDeniedException(
                    "You are not authorized to access this seat exchange");
        }
    }
}
