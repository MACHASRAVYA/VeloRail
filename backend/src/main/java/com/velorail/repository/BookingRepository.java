
package com.velorail.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.velorail.enums.BookingStatus;
import com.velorail.enums.PaymentStatus;
import com.velorail.model.Booking;

import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByTrain_IdAndSeatNumberAndBookingStatus(
            Long trainId,
            Integer seatNumber,
            BookingStatus bookingStatus
    );

    List<Booking> findByTrain_IdAndBookingStatusOrderByBookingIdAsc(
            Long trainId,
            BookingStatus bookingStatus
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.bookingId = :bookingId")
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId
    );

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.train
            LEFT JOIN FETCH b.groupBooking
            WHERE b.bookingId = :bookingId
            """)
    Optional<Booking> findByIdWithTrain(
            @Param("bookingId") Long bookingId
    );

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.train
            LEFT JOIN FETCH b.groupBooking
            WHERE b.user.userId = :userId
            ORDER BY b.bookingDate DESC
            """)
    List<Booking> findBookingHistoryByUserIdWithTrain(
            @Param("userId") Long userId
    );

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.train
            LEFT JOIN FETCH b.user
            WHERE b.train.id = :trainId
            ORDER BY b.bookingId DESC
            """)
    List<Booking> findBookingsByTrainWithTrain(
            @Param("trainId") Long trainId
    );

    // Get all bookings for admin dashboard
    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.train
            LEFT JOIN FETCH b.user
            ORDER BY b.bookingDate DESC
            """)
    List<Booking> findAllBookingsWithTrainAndUser();

    // Find all bookings belonging to a group
    List<Booking> findByGroupBooking_GroupBookingId(Long groupBookingId);

    // Find bookings by payment status
    List<Booking> findByPaymentStatus(PaymentStatus paymentStatus);

    // Find a booking belonging to a particular user
    Optional<Booking> findByBookingIdAndUser_UserId(
            Long bookingId,
            Long userId
    );

    // Find all bookings belonging to a group with payment status
    List<Booking> findByGroupBooking_GroupBookingIdAndPaymentStatus(
            Long groupBookingId,
            PaymentStatus paymentStatus
    );
}
