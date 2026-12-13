
package com.velorail.repository;

import java.util.List;
import java.util.Optional;

import com.velorail.enums.ExchangeStatus;
import com.velorail.model.SeatExchange;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SeatExchangeRepository
        extends JpaRepository<SeatExchange, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
        FROM SeatExchange s
        WHERE s.exchangeStatus = :status
        AND (
            s.requesterBooking.bookingId IN :bookingIds
            OR s.targetBooking.bookingId IN :bookingIds
        )
        """)
    boolean existsPendingExchangeForBookings(
            @Param("status") ExchangeStatus status,
            @Param("bookingIds") List<Long> bookingIds
    );

    @Query("""
        SELECT s
        FROM SeatExchange s
        JOIN FETCH s.requesterBooking rb
        JOIN FETCH rb.train
        JOIN FETCH rb.user
        JOIN FETCH s.targetBooking tb
        JOIN FETCH tb.train
        JOIN FETCH tb.user
        WHERE s.exchangeId = :exchangeId
        """)
    Optional<SeatExchange> findByIdWithBookings(
            @Param("exchangeId") Long exchangeId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM SeatExchange s
        JOIN FETCH s.requesterBooking
        JOIN FETCH s.targetBooking
        WHERE s.exchangeId = :exchangeId
        """)
    Optional<SeatExchange> findByIdForUpdate(
            @Param("exchangeId") Long exchangeId
    );

    // My outgoing exchange requests
    @Query("""
        SELECT s
        FROM SeatExchange s
        JOIN FETCH s.requesterBooking rb
        JOIN FETCH rb.train
        JOIN FETCH rb.user
        JOIN FETCH s.targetBooking tb
        JOIN FETCH tb.train
        JOIN FETCH tb.user
        WHERE rb.user.userId = :userId
        ORDER BY s.requestDate DESC
        """)
    List<SeatExchange> findMyRequests(
            @Param("userId") Long userId
    );

    // Incoming exchange requests
    @Query("""
        SELECT s
        FROM SeatExchange s
        JOIN FETCH s.requesterBooking rb
        JOIN FETCH rb.train
        JOIN FETCH rb.user
        JOIN FETCH s.targetBooking tb
        JOIN FETCH tb.train
        JOIN FETCH tb.user
        WHERE tb.user.userId = :userId
        ORDER BY s.requestDate DESC
        """)
    List<SeatExchange> findIncomingRequests(
            @Param("userId") Long userId
    );

    // All exchange requests (admin)
    @Query("""
        SELECT s
        FROM SeatExchange s
        JOIN FETCH s.requesterBooking rb
        JOIN FETCH rb.train
        JOIN FETCH rb.user
        JOIN FETCH s.targetBooking tb
        JOIN FETCH tb.train
        JOIN FETCH tb.user
        ORDER BY s.requestDate DESC
        """)
    List<SeatExchange> findAllWithBookings();
}
