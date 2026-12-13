package com.velorail.service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.velorail.dto.PaymentRequest;
import com.velorail.enums.BookingStatus;
import com.velorail.enums.PaymentStatus;
import com.velorail.enums.UserRole;
import com.velorail.model.Booking;
import com.velorail.model.GroupBooking;
import com.velorail.model.Payment;
import com.velorail.model.User;
import com.velorail.repository.BookingRepository;
import com.velorail.repository.GroupBookingRepository;
import com.velorail.repository.PaymentRepository;
import com.velorail.repository.UserRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final GroupBookingRepository groupBookingRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            GroupBookingRepository groupBookingRepository,
            UserRepository userRepository) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.groupBookingRepository = groupBookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Payment createPayment(PaymentRequest request) {

        if ((request.getBookingId() == null
                && request.getGroupBookingId() == null)
                || (request.getBookingId() != null
                && request.getGroupBookingId() != null)) {

            throw new RuntimeException(
                    "Provide exactly one booking ID or group booking ID");
        }

        User currentUser = getAuthenticatedUser();

        Payment payment = new Payment();

        if (request.getBookingId() != null) {

            Booking booking = bookingRepository.findByIdForUpdate(
                    request.getBookingId())
                    .orElseThrow(() ->
                    new RuntimeException("Booking not found"));

            checkOwnership(booking.getUser(), currentUser);

            if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
                throw new RuntimeException(
                        "Payment is allowed only for confirmed bookings");
            }

            if (paymentRepository.existsByBooking_BookingIdAndPaymentStatus(
                    booking.getBookingId(), PaymentStatus.SUCCESS)) {

                throw new RuntimeException(
                        "Successful payment already exists for this booking");
            }

            if (request.getAmount().compareTo(booking.getFare()) != 0) {
                throw new RuntimeException(
                        "Payment amount does not match booking fare");
            }

            payment.setBooking(booking);

        } else {

            GroupBooking groupBooking =
                    groupBookingRepository.findByIdForUpdate(
                            request.getGroupBookingId())
                    .orElseThrow(() ->
                    new RuntimeException("Group booking not found"));

            checkOwnership(groupBooking.getUser(), currentUser);

            if (groupBooking.getBookingStatus()
                    != BookingStatus.CONFIRMED) {

                throw new RuntimeException(
                        "Payment is allowed only for confirmed group bookings");
            }

            if (paymentRepository
                    .existsByGroupBooking_GroupBookingIdAndPaymentStatus(
                            groupBooking.getGroupBookingId(),
                            PaymentStatus.SUCCESS)) {

                throw new RuntimeException(
                        "Successful payment already exists for this group booking");
            }

            if (request.getAmount().compareTo(
                    groupBooking.getFinalFare()) != 0) {

                throw new RuntimeException(
                        "Payment amount does not match group booking final fare");
            }

            payment.setGroupBooking(groupBooking);
        }

        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(LocalDateTime.now());

        payment.setTransactionReference(
                "VRPAY-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase());

        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment processPayment(Long paymentId, boolean success) {

        Payment payment = getAuthorizedPayment(paymentId);

        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending payments can be processed");
        }

        if (payment.getBooking() != null) {

            Long bookingId = payment.getBooking().getBookingId();

            bookingRepository.findByIdForUpdate(bookingId)
                    .orElseThrow(() -> new RuntimeException(
                            "Booking not found with ID: " + bookingId));

            if (success && paymentRepository
                    .existsByBooking_BookingIdAndPaymentStatus(
                            bookingId, PaymentStatus.SUCCESS)) {

                throw new RuntimeException(
                        "Successful payment already exists for this booking");
            }

        } else if (payment.getGroupBooking() != null) {

            Long groupBookingId =
                    payment.getGroupBooking().getGroupBookingId();

            groupBookingRepository.findByIdForUpdate(groupBookingId)
                    .orElseThrow(() -> new RuntimeException(
                            "Group booking not found with ID: "
                            + groupBookingId));

            if (success && paymentRepository
                    .existsByGroupBooking_GroupBookingIdAndPaymentStatus(
                            groupBookingId, PaymentStatus.SUCCESS)) {

                throw new RuntimeException(
                        "Successful payment already exists for this group booking");
            }
        }

        payment.setPaymentStatus(
                success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId) {

        return getAuthorizedPayment(paymentId);
    }

    @Transactional
    public Payment refundPayment(Long paymentId) {

        Payment payment = getAuthorizedPayment(paymentId);

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new RuntimeException(
                    "Only successful payments can be refunded");
        }

        payment.setPaymentStatus(PaymentStatus.REFUNDED);

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByBookingId(Long bookingId) {

        User currentUser = getAuthenticatedUser();

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                new RuntimeException("Booking not found"));

        checkOwnership(booking.getUser(), currentUser);

        return paymentRepository.findByBooking_BookingId(bookingId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByGroupBookingId(Long groupBookingId) {

        User currentUser = getAuthenticatedUser();

        GroupBooking groupBooking =
                groupBookingRepository.findById(groupBookingId)
                .orElseThrow(() ->
                new RuntimeException("Group booking not found"));

        checkOwnership(groupBooking.getUser(), currentUser);

        return paymentRepository.findByGroupBooking_GroupBookingId(
                groupBookingId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {

        User currentUser = getAuthenticatedUser();

        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all payments");
        }

        return paymentRepository.findAll();
    }

    // Get the currently authenticated user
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

    // Check whether the current user owns the booking or is an admin
    private void checkOwnership(User owner, User currentUser) {

        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        if (owner == null
                || !owner.getUserId().equals(currentUser.getUserId())) {

            throw new AccessDeniedException(
                    "You are not authorized to access this payment");
        }
    }

    // Load payment and verify ownership
    private Payment getAuthorizedPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                new RuntimeException("Payment not found"));

        User currentUser = getAuthenticatedUser();

        if (payment.getBooking() != null) {

            checkOwnership(payment.getBooking().getUser(), currentUser);

        } else if (payment.getGroupBooking() != null) {

            checkOwnership(
                    payment.getGroupBooking().getUser(), currentUser);

        } else {

            throw new RuntimeException(
                    "Payment is not associated with a booking");
        }

        return payment;
    }
}
