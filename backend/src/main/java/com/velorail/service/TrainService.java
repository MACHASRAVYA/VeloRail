package com.velorail.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.velorail.enums.UserRole;
import com.velorail.model.Train;
import com.velorail.model.User;
import com.velorail.repository.TrainRepository;
import com.velorail.repository.BookingRepository;
import com.velorail.repository.UserRepository;

@Service
public class TrainService {

    private final TrainRepository trainRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public TrainService(
            TrainRepository trainRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository) {

        this.trainRepository = trainRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    // Add a new train (ADMIN only)
    @Transactional
    public Train addTrain(Train train) {

        checkAdminAccess();

        if (trainRepository.existsByTrainNumber(train.getTrainNumber())) {
            throw new RuntimeException("Train number already exists");
        }

        if (train.getTotalSeats() <= 0) {
            throw new IllegalArgumentException(
                    "Total seats must be greater than zero");
        }

        // Initialize available seats from total capacity
        train.setAvailableSeats(train.getTotalSeats());

        return trainRepository.save(train);
    }

    // Get all trains
    @Transactional(readOnly = true)
    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    // Get train by ID
    @Transactional(readOnly = true)
    public Train getTrainById(Long id) {

        return trainRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Train not found with ID: " + id));
    }

    // Search trains
    @Transactional(readOnly = true)
    public List<Train> searchTrains(
            String source,
            String destination) {

        return trainRepository
                .findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source, destination);
    }

    // Update train (ADMIN only)
    @Transactional
    public Train updateTrain(Long id, Train updatedTrain) {

        checkAdminAccess();

        Train existingTrain = trainRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Train not found with ID: " + id));

        // Prevent capacity changes after bookings exist
        if (existingTrain.getTotalSeats() != updatedTrain.getTotalSeats()) {

            boolean hasBookings =
                    !bookingRepository
                            .findBookingsByTrainWithTrain(id)
                            .isEmpty();

            if (hasBookings) {
                throw new RuntimeException(
                        "Cannot change total seats because bookings are associated with this train");
            }

            if (updatedTrain.getTotalSeats() <= 0) {
                throw new IllegalArgumentException(
                        "Total seats must be greater than zero");
            }

            existingTrain.setTotalSeats(updatedTrain.getTotalSeats());
            existingTrain.setAvailableSeats(updatedTrain.getTotalSeats());
        }

        existingTrain.setTrainName(updatedTrain.getTrainName());
        existingTrain.setSource(updatedTrain.getSource());
        existingTrain.setDestination(updatedTrain.getDestination());
        existingTrain.setDepartureTime(updatedTrain.getDepartureTime());
        existingTrain.setArrivalTime(updatedTrain.getArrivalTime());
        existingTrain.setFare(updatedTrain.getFare());

        return trainRepository.save(existingTrain);
    }

    // Delete train (ADMIN only)
    @Transactional
    public void deleteTrain(Long id) {

        checkAdminAccess();

        Train train = trainRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Train not found with ID: " + id));

        boolean hasBookings =
                !bookingRepository
                        .findBookingsByTrainWithTrain(id)
                        .isEmpty();

        if (hasBookings) {
            throw new RuntimeException(
                    "Cannot delete this train because bookings are associated with it");
        }

        trainRepository.delete(train);
    }

    // Check ADMIN role
    private void checkAdminAccess() {

        User currentUser = getAuthenticatedUser();

        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can perform this operation");
        }
    }

    // Get authenticated user
    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Authenticated user not found"));
    }
}
