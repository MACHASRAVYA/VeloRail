
package com.velorail.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.velorail.enums.BookingStatus;
import com.velorail.enums.PaymentStatus;
import com.velorail.enums.UserRole;
import com.velorail.model.Booking;
import com.velorail.model.GroupBooking;
import com.velorail.model.Train;
import com.velorail.model.User;
import com.velorail.repository.BookingRepository;
import com.velorail.repository.TrainRepository;
import com.velorail.repository.UserRepository;

@Service
public class BookingService {

    private final TrainRepository trainRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingService(
            TrainRepository trainRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository) {

        this.trainRepository = trainRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    // 1. CREATE INDIVIDUAL BOOKING

    @Transactional
    public Booking createBooking(
            Long trainId,
            String passengerName,
            int passengerAge) {

        User user = getAuthenticatedUser();

        Train train = trainRepository.findByIdForUpdate(trainId)
                .orElseThrow(() ->
                        new RuntimeException("Train not found: " + trainId));

        if (passengerName == null || passengerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name is required.");
        }

        if (passengerAge < 1 || passengerAge > 120) {
            throw new IllegalArgumentException("Invalid passenger age.");
        }

        Booking booking = new Booking();

        booking.setUser(user);
        booking.setTrain(train);
        booking.setPassengerName(passengerName.trim());
        booking.setPassengerAge(passengerAge);
        booking.setBookingDate(LocalDateTime.now());
        booking.setFare(BigDecimal.valueOf(train.getFare()));
        booking.setPaymentStatus(PaymentStatus.PENDING);

        if (train.getAvailableSeats() > 0) {

            Integer seat = findFreeSeat(train);

            if (seat == null) {
                throw new IllegalStateException(
                        "Seat availability is inconsistent.");
            }

            booking.setSeatNumber(seat);
            booking.setBookingStatus(BookingStatus.CONFIRMED);

            train.setAvailableSeats(train.getAvailableSeats() - 1);
            trainRepository.save(train);

        } else {

            booking.setSeatNumber(null);
            booking.setBookingStatus(BookingStatus.WAITING);
        }

        return bookingRepository.save(booking);
    }

    // 2. CANCEL BOOKING AND PROCESS SIMULATED REFUND

    @Transactional
    public Booking cancelBooking(Long bookingId) {

        Booking existingBooking = getAuthorizedBooking(bookingId);

        Long trainId = existingBooking.getTrain().getId();

        Train train = trainRepository.findByIdForUpdate(trainId)
                .orElseThrow(() ->
                        new RuntimeException("Train not found: " + trainId));

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found: " + bookingId));

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled.");
        }

        // WAITING-LIST BOOKING CANCELLATION

        if (booking.getBookingStatus() == BookingStatus.WAITING) {

            GroupBooking group = booking.getGroupBooking();

            if (group != null) {

                List<Booking> waitingBookings =
                        bookingRepository
                                .findByTrain_IdAndBookingStatusOrderByBookingIdAsc(
                                        trainId, BookingStatus.WAITING);

                List<Booking> cancelledBookings = new ArrayList<>();

                for (Booking passenger : waitingBookings) {

                    if (passenger.getGroupBooking() != null &&
                            passenger.getGroupBooking()
                                    .getGroupBookingId()
                                    .equals(group.getGroupBookingId())) {

                        passenger.setBookingStatus(BookingStatus.CANCELLED);
                        passenger.setSeatNumber(null);

                        processSimulatedRefund(passenger);

                        cancelledBookings.add(passenger);
                    }
                }

                bookingRepository.saveAll(cancelledBookings);

                group.setBookingStatus(BookingStatus.CANCELLED);

                updateGroupPaymentStatus(group, cancelledBookings);

            } else {

                booking.setBookingStatus(BookingStatus.CANCELLED);
                booking.setSeatNumber(null);

                processSimulatedRefund(booking);

                bookingRepository.save(booking);
            }

            return booking;
        }

        // CONFIRMED BOOKING CANCELLATION

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setSeatNumber(null);

        processSimulatedRefund(booking);

        bookingRepository.save(booking);

        // Restore the cancelled seat.

        train.setAvailableSeats(train.getAvailableSeats() + 1);
        trainRepository.save(train);

        // Promote the next eligible waiting-list booking.

        promoteWaitingBookings(train);

        return booking;
    }

    // 3. SIMULATED REFUND

    private void processSimulatedRefund(Booking booking) {

        if (booking.getPaymentStatus() == PaymentStatus.SUCCESS) {

            booking.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        // PENDING, FAILED and already REFUNDED
        // payments are not changed here.
    }

    // 4. UPDATE GROUP PAYMENT STATUS AFTER CANCELLATION

    private void updateGroupPaymentStatus(
            GroupBooking group,
            List<Booking> cancelledBookings) {

        boolean allRefunded = !cancelledBookings.isEmpty();

        for (Booking passenger : cancelledBookings) {

            if (passenger.getPaymentStatus() != PaymentStatus.REFUNDED) {
                allRefunded = false;
                break;
            }
        }

        if (allRefunded) {
            group.setPaymentStatus(PaymentStatus.REFUNDED);
        } else {
            group.setPaymentStatus(PaymentStatus.PENDING);
        }
    }

    // 5. PROMOTE WAITING-LIST BOOKINGS

    private void promoteWaitingBookings(Train train) {

        Long trainId = train.getId();

        List<Booking> waitingBookings =
                bookingRepository
                        .findByTrain_IdAndBookingStatusOrderByBookingIdAsc(
                                trainId, BookingStatus.WAITING);

        if (waitingBookings.isEmpty()) {
            return;
        }

        // Oldest waiting booking has priority.

        Booking firstBooking = waitingBookings.get(0);

        GroupBooking group = firstBooking.getGroupBooking();

        // Individual passenger promotion.

        if (group == null) {

            Integer freeSeat = findFreeSeat(train);

            if (freeSeat == null) {
                return;
            }

            firstBooking.setSeatNumber(freeSeat);
            firstBooking.setBookingStatus(BookingStatus.CONFIRMED);

            bookingRepository.save(firstBooking);

            train.setAvailableSeats(train.getAvailableSeats() - 1);
            trainRepository.save(train);

            return;
        }

        // Group promotion: never partially confirm a group.

        int groupSize = group.getPassengerCount();

        if (train.getAvailableSeats() < groupSize) {
            return;
        }

        List<Booking> groupBookings = new ArrayList<>();

        for (Booking passenger : waitingBookings) {

            if (passenger.getGroupBooking() != null &&
                    passenger.getGroupBooking()
                            .getGroupBookingId()
                            .equals(group.getGroupBookingId())) {

                groupBookings.add(passenger);
            }
        }

        if (groupBookings.size() != groupSize) {
            throw new IllegalStateException(
                    "Group booking passenger count is inconsistent.");
        }

        List<Integer> allocatedSeats = new ArrayList<>();

        for (int seat = 1; seat <= train.getTotalSeats(); seat++) {

            boolean occupied =
                    bookingRepository.existsByTrain_IdAndSeatNumberAndBookingStatus(
                            trainId, seat, BookingStatus.CONFIRMED);

            if (!occupied) {
                allocatedSeats.add(seat);
            }

            if (allocatedSeats.size() == groupSize) {
                break;
            }
        }

        if (allocatedSeats.size() != groupSize) {
            return;
        }

        for (int i = 0; i < groupSize; i++) {

            Booking passenger = groupBookings.get(i);

            passenger.setSeatNumber(allocatedSeats.get(i));
            passenger.setBookingStatus(BookingStatus.CONFIRMED);
        }

        bookingRepository.saveAll(groupBookings);

        group.setBookingStatus(BookingStatus.CONFIRMED);

        train.setAvailableSeats(
                train.getAvailableSeats() - groupSize);

        trainRepository.save(train);
    }

    // 6. FIND FREE SEAT

    private Integer findFreeSeat(Train train) {

        Long trainId = train.getId();

        for (int seat = 1; seat <= train.getTotalSeats(); seat++) {

            boolean occupied =
                    bookingRepository.existsByTrain_IdAndSeatNumberAndBookingStatus(
                            trainId, seat, BookingStatus.CONFIRMED);

            if (!occupied) {
                return seat;
            }
        }

        return null;
    }

    // 7. GET BOOKING BY ID

    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId) {

        return getAuthorizedBooking(bookingId);
    }

    // 8. GET BOOKING HISTORY

    @Transactional(readOnly = true)
    public List<Booking> getBookingHistory() {

        User user = getAuthenticatedUser();

        return bookingRepository
                .findBookingHistoryByUserIdWithTrain(user.getUserId());
    }

    // 9. GET BOOKINGS BY TRAIN ID - ADMIN ONLY

    @Transactional(readOnly = true)
    public List<Booking> getBookingsByTrain(Long trainId) {

        User user = getAuthenticatedUser();

        if (user.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all train bookings.");
        }

        if (!trainRepository.existsById(trainId)) {
            throw new RuntimeException("Train not found: " + trainId);
        }

        return bookingRepository.findBookingsByTrainWithTrain(trainId);
    }

    // 10. GET ALL BOOKINGS - ADMIN ONLY

    @Transactional(readOnly = true)
    public List<Booking> getAllBookingsForAdmin() {

        User user = getAuthenticatedUser();

        if (user.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all bookings.");
        }

        return bookingRepository.findAllBookingsWithTrainAndUser();
    }

    // 11. GET AUTHENTICATED USER

    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getName())) {

            throw new RuntimeException("Please login first.");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found."));
    }

    // 12. CHECK BOOKING OWNERSHIP

    private Booking getAuthorizedBooking(Long bookingId) {

        User user = getAuthenticatedUser();

        Booking booking = bookingRepository.findByIdWithTrain(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found: " + bookingId));

        if (user.getRole() != UserRole.ADMIN) {

            if (booking.getUser() == null ||
                    !booking.getUser().getUserId().equals(user.getUserId())) {

                throw new AccessDeniedException(
                        "You are not authorized to access this booking.");
            }
        }

        return booking;
    }
}
