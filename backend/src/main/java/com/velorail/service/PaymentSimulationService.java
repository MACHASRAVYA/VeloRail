
package com.velorail.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.velorail.enums.BookingStatus;
import com.velorail.enums.PaymentStatus;
import com.velorail.enums.UserRole;
import com.velorail.model.Booking;
import com.velorail.model.GroupBooking;
import com.velorail.model.User;
import com.velorail.repository.BookingRepository;
import com.velorail.repository.GroupBookingRepository;
import com.velorail.repository.UserRepository;

@Service
public class PaymentSimulationService {

    private final BookingRepository bookingRepository;
    private final GroupBookingRepository groupBookingRepository;
    private final UserRepository userRepository;

    public PaymentSimulationService(
            BookingRepository bookingRepository,
            GroupBookingRepository groupBookingRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.groupBookingRepository = groupBookingRepository;
        this.userRepository = userRepository;
    }

    // Simulate payment for an individual booking
    @Transactional
    public Booking simulateIndividualPayment(Long bookingId, boolean success) {

        User currentUser = getAuthenticatedUser();

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        validateOwnership(booking.getUser(), currentUser);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment cannot be processed for a cancelled booking");
        }

        updatePaymentStatus(booking, success);
        bookingRepository.save(booking);

        updateGroupPaymentStatus(booking);

        return booking;
    }

    // Simulate payment for one passenger in a group booking
    @Transactional
    public Booking simulateGroupPassengerPayment(
            String groupCode, Long bookingId, boolean success) {

        User currentUser = getAuthenticatedUser();

        GroupBooking existingGroup = groupBookingRepository
                .findByGroupCode(groupCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Group booking not found"));

        validateOwnership(existingGroup.getUser(), currentUser);

        GroupBooking group = groupBookingRepository
                .findByIdForUpdate(existingGroup.getGroupBookingId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Group booking not found"));

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Passenger booking not found"));

        if (booking.getGroupBooking() == null ||
                !booking.getGroupBooking().getGroupBookingId()
                        .equals(group.getGroupBookingId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This passenger does not belong to the specified group");
        }

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment cannot be processed for a cancelled booking");
        }

        updatePaymentStatus(booking, success);
        bookingRepository.save(booking);

        recalculateGroupPaymentStatus(group);

        return booking;
    }

    // Get payment summary for a group booking
    @Transactional(readOnly = true)
    public Map<String, Object> getGroupPaymentSummary(String groupCode) {

        User currentUser = getAuthenticatedUser();

        GroupBooking group = groupBookingRepository
                .findByGroupCodeWithBookings(groupCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Group booking not found"));

        validateOwnership(group.getUser(), currentUser);

        BigDecimal paidAmount = BigDecimal.ZERO;
        BigDecimal pendingAmount = BigDecimal.ZERO;
        BigDecimal failedAmount = BigDecimal.ZERO;
        BigDecimal refundedAmount = BigDecimal.ZERO;

        List<Map<String, Object>> passengers = new ArrayList<>();

        for (Booking booking : group.getBookings()) {

            BigDecimal fare = booking.getFare() != null
                    ? booking.getFare() : BigDecimal.ZERO;

            PaymentStatus status = booking.getPaymentStatus();

            if (status == PaymentStatus.SUCCESS) {
                paidAmount = paidAmount.add(fare);
            } else if (status == PaymentStatus.PENDING) {
                pendingAmount = pendingAmount.add(fare);
            } else if (status == PaymentStatus.FAILED) {
                failedAmount = failedAmount.add(fare);
            } else if (status == PaymentStatus.REFUNDED) {
                refundedAmount = refundedAmount.add(fare);
            }

            Map<String, Object> passenger = new LinkedHashMap<>();
            passenger.put("bookingId", booking.getBookingId());
            passenger.put("passengerName", booking.getPassengerName());
            passenger.put("fare", fare);
            passenger.put("paymentStatus", status.name());

            passengers.add(passenger);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("groupCode", group.getGroupCode());
        summary.put("passengerCount", group.getPassengerCount());
        summary.put("totalFare", group.getTotalFare());
        summary.put("discount", group.getDiscount());
        summary.put("finalFare", group.getFinalFare());
        summary.put("paidAmount", paidAmount);
        summary.put("pendingAmount", pendingAmount);
        summary.put("failedAmount", failedAmount);
        summary.put("refundedAmount", refundedAmount);
        summary.put("paymentStatus", group.getPaymentStatus().name());
        summary.put("passengers", passengers);

        return summary;
    }

    private void updatePaymentStatus(Booking booking, boolean success) {

        PaymentStatus currentStatus = booking.getPaymentStatus();

        if (currentStatus == PaymentStatus.REFUNDED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A refunded payment cannot be processed again");
        }

        if (currentStatus == PaymentStatus.SUCCESS) {
            if (!success) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A successful payment cannot be marked as failed");
            }
            return;
        }

        booking.setPaymentStatus(
                success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
    }

    private void updateGroupPaymentStatus(Booking booking) {

        if (booking.getGroupBooking() == null) {
            return;
        }

        GroupBooking group = groupBookingRepository
                .findByIdForUpdate(
                        booking.getGroupBooking().getGroupBookingId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Group booking not found"));

        recalculateGroupPaymentStatus(group);
    }

    private void recalculateGroupPaymentStatus(GroupBooking group) {

        List<Booking> bookings = bookingRepository
                .findByGroupBooking_GroupBookingId(
                        group.getGroupBookingId());

        if (bookings.isEmpty()) {
            group.setPaymentStatus(PaymentStatus.PENDING);
            return;
        }

        boolean allSuccess = bookings.stream()
                .allMatch(b -> b.getPaymentStatus() == PaymentStatus.SUCCESS);

        boolean allFailed = bookings.stream()
                .allMatch(b -> b.getPaymentStatus() == PaymentStatus.FAILED);

        boolean allRefunded = bookings.stream()
                .allMatch(b -> b.getPaymentStatus() == PaymentStatus.REFUNDED);

        if (allSuccess) {
            group.setPaymentStatus(PaymentStatus.SUCCESS);
        } else if (allFailed) {
            group.setPaymentStatus(PaymentStatus.FAILED);
        } else if (allRefunded) {
            group.setPaymentStatus(PaymentStatus.REFUNDED);
        } else {
            group.setPaymentStatus(PaymentStatus.PENDING);
        }

        groupBookingRepository.save(group);
    }

    private void validateOwnership(User bookingOwner, User currentUser) {

        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;

        if (!isAdmin &&
                (bookingOwner == null ||
                        !bookingOwner.getUserId().equals(currentUser.getUserId()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this booking");
        }
    }

    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please log in first");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));
    }
}
