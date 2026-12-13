package com.velorail.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.velorail.dto.GroupBookingRequest;
import com.velorail.enums.BookingStatus;
import com.velorail.enums.UserRole;
import com.velorail.model.Booking;
import com.velorail.model.GroupBooking;
import com.velorail.model.Train;
import com.velorail.model.User;
import com.velorail.repository.BookingRepository;
import com.velorail.repository.GroupBookingRepository;
import com.velorail.repository.TrainRepository;
import com.velorail.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;

@Service
public class GroupBookingService {

    private final GroupBookingRepository groupBookingRepository;
    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final UserRepository userRepository;

    public GroupBookingService(
            GroupBookingRepository groupBookingRepository,
            BookingRepository bookingRepository,
            TrainRepository trainRepository,
            UserRepository userRepository) {

        this.groupBookingRepository = groupBookingRepository;
        this.bookingRepository = bookingRepository;
        this.trainRepository = trainRepository;
        this.userRepository = userRepository;
    }

    // CREATE GROUP BOOKING

    @Transactional
    public GroupBooking createGroupBooking(GroupBookingRequest request) {

        if (request.getPassengers() == null ||
                request.getPassengers().size() < 2 ||
                request.getPassengers().size() > 6) {

            throw new IllegalArgumentException(
                    "Group booking requires 2 to 6 passengers.");
        }

        User user = getAuthenticatedUser();

        Train train = trainRepository.findByIdForUpdate(request.getTrainId())
                .orElseThrow(() ->
                        new RuntimeException("Train not found."));

        int passengerCount = request.getPassengers().size();

        BigDecimal subtotal = BigDecimal.valueOf(train.getFare())
                .multiply(BigDecimal.valueOf(passengerCount));

        BigDecimal discount = passengerCount >= 5
                ? subtotal.multiply(new BigDecimal("0.05"))
                : BigDecimal.ZERO;

        discount = discount.setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalFare = subtotal.subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal farePerPassenger = finalFare.divide(
                BigDecimal.valueOf(passengerCount),
                2,
                RoundingMode.HALF_UP
        );

        String groupCode = "VR-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase();

        GroupBooking group = new GroupBooking();

        group.setUser(user);
        group.setGroupCode(groupCode);
        group.setTrain(train);
        group.setPassengerCount(passengerCount);
        group.setTotalFare(subtotal);
        group.setDiscount(discount);
        group.setFinalFare(finalFare);
        group.setBookingDate(LocalDateTime.now());

        boolean enoughSeats =
                train.getAvailableSeats() >= passengerCount;

        if (enoughSeats) {
            group.setBookingStatus(BookingStatus.CONFIRMED);
        } else {
            group.setBookingStatus(BookingStatus.WAITING);
        }

        List<Booking> bookings = new ArrayList<>();
        List<Integer> allocatedSeats = new ArrayList<>();

        // Allocate all seats or none

        if (enoughSeats) {

            for (int seat = 1; seat <= train.getTotalSeats(); seat++) {

                boolean occupied =
                        bookingRepository
                                .existsByTrain_IdAndSeatNumberAndBookingStatus(
                                        train.getId(),
                                        seat,
                                        BookingStatus.CONFIRMED
                                );

                if (!occupied) {
                    allocatedSeats.add(seat);
                }

                if (allocatedSeats.size() == passengerCount) {
                    break;
                }
            }

            if (allocatedSeats.size() < passengerCount) {
                throw new IllegalStateException(
                        "Available seat count is inconsistent.");
            }
        }

        for (int i = 0; i < passengerCount; i++) {

            GroupBookingRequest.PassengerDetails passenger =
                    request.getPassengers().get(i);

            Booking booking = new Booking();

            booking.setUser(user);
            booking.setTrain(train);
            booking.setGroupBooking(group);
            booking.setPassengerName(
                    passenger.getPassengerName().trim());
            booking.setPassengerAge(passenger.getPassengerAge());
            booking.setFare(farePerPassenger);
            booking.setBookingDate(LocalDateTime.now());

            if (enoughSeats) {
                booking.setSeatNumber(allocatedSeats.get(i));
                booking.setBookingStatus(BookingStatus.CONFIRMED);
            } else {
                booking.setSeatNumber(null);
                booking.setBookingStatus(BookingStatus.WAITING);
            }

            bookings.add(booking);
        }

        group.setBookings(bookings);

        GroupBooking savedGroup =
                groupBookingRepository.save(group);

        if (enoughSeats) {
            train.setAvailableSeats(
                    train.getAvailableSeats() - passengerCount);

            trainRepository.save(train);
        }

        return groupBookingRepository.findByIdWithBookings(
                savedGroup.getGroupBookingId()
        ).orElse(savedGroup);
    }

// GET GROUP BOOKING BY ID

@Transactional(readOnly = true)
public GroupBooking getGroupBookingById(Long groupBookingId) {

    GroupBooking group = groupBookingRepository
            .findByIdWithBookings(groupBookingId)
            .orElseThrow(() ->
                    new RuntimeException("Group booking not found."));

    checkOwnership(group);

    return group;
}

// GET GROUP BOOKING BY CODE

@Transactional(readOnly = true)
public GroupBooking getGroupBookingByCode(String groupCode) {

    GroupBooking group = groupBookingRepository
            .findByGroupCodeWithBookings(groupCode)
            .orElseThrow(() ->
                    new RuntimeException("Group booking not found."));

    checkOwnership(group);

    return group;
}

// GET ALL GROUP BOOKINGS - ADMIN ONLY

@Transactional(readOnly = true)
public List<GroupBooking> getAllGroupBookings() {

    User user = getAuthenticatedUser();

    if (user.getRole() != UserRole.ADMIN) {
        throw new AccessDeniedException(
                "Only administrators can view all group bookings.");
    }

    return groupBookingRepository.findAllWithBookings();
}
// CHECK GROUP BOOKING OWNERSHIP

private void checkOwnership(GroupBooking group) {

    User user = getAuthenticatedUser();

    if (user.getRole() != UserRole.ADMIN) {

        if (group.getUser() == null ||
                !group.getUser().getUserId().equals(user.getUserId())) {

            throw new AccessDeniedException(
                    "You are not authorized to access this group booking.");
        }
    }
}
    // GET AUTHENTICATED USER

    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getName())) {

            throw new RuntimeException("Please login first.");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found."));
    }
}
