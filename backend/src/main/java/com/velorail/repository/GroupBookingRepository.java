
package com.velorail.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.velorail.enums.PaymentStatus;
import com.velorail.model.GroupBooking;

import jakarta.persistence.LockModeType;

public interface GroupBookingRepository
        extends JpaRepository<GroupBooking, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT g FROM GroupBooking g WHERE g.groupBookingId = :groupBookingId")
    Optional<GroupBooking> findByIdForUpdate(
            @Param("groupBookingId") Long groupBookingId
    );

    Optional<GroupBooking> findByGroupCode(String groupCode);

    boolean existsByGroupCode(String groupCode);

    @Query("""
            SELECT DISTINCT g
            FROM GroupBooking g
            JOIN FETCH g.train
            LEFT JOIN FETCH g.bookings b
            LEFT JOIN FETCH b.train
            WHERE g.groupBookingId = :groupBookingId
            """)
    Optional<GroupBooking> findByIdWithBookings(
            @Param("groupBookingId") Long groupBookingId
    );

    @Query("""
            SELECT DISTINCT g
            FROM GroupBooking g
            JOIN FETCH g.train
            LEFT JOIN FETCH g.bookings b
            LEFT JOIN FETCH b.train
            WHERE g.groupCode = :groupCode
            """)
    Optional<GroupBooking> findByGroupCodeWithBookings(
            @Param("groupCode") String groupCode
    );

    @Query("""
            SELECT DISTINCT g
            FROM GroupBooking g
            JOIN FETCH g.train
            LEFT JOIN FETCH g.bookings b
            LEFT JOIN FETCH b.train
            ORDER BY g.groupBookingId DESC
            """)
    List<GroupBooking> findAllWithBookings();

    // Find group bookings by overall payment status
    List<GroupBooking> findByPaymentStatus(PaymentStatus paymentStatus);
}
