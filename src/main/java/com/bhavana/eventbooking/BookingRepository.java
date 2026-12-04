
package com.bhavana.eventbooking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find booking using idempotency key
    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    // Find booking belonging to a particular user
    Optional<Booking> findByIdAndUserId(Long id, Long userId);

    // Find all bookings belonging to a user
    List<Booking> findByUserIdOrderByIdDesc(Long userId);

    // Find expired temporary bookings
    @Query("SELECT b FROM Booking b WHERE b.status = 'HELD' " +
           "AND b.expiresAt <= :now")
    List<Booking> findExpiredBookings(
            @Param("now") LocalDateTime now);

    // Mark booking as expired
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Booking b SET b.status = 'EXPIRED' " +
           "WHERE b.id = :id " +
           "AND b.status = 'HELD' " +
           "AND b.expiresAt <= :now")
    int expireBooking(
            @Param("id") Long id,
            @Param("now") LocalDateTime now);

    // Confirm booking only if it is still HELD and not expired
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Booking b SET b.status = 'CONFIRMED' " +
           "WHERE b.id = :id " +
           "AND b.userId = :userId " +
           "AND b.status = 'HELD' " +
           "AND b.expiresAt > :now")
    int confirmBooking(
            @Param("id") Long id,
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now);

    // Cancel booking belonging to the user
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Booking b SET b.status = 'CANCELLED' " +
           "WHERE b.id = :id " +
           "AND b.userId = :userId " +
           "AND b.status IN ('HELD', 'CONFIRMED')")
    int cancelBooking(
            @Param("id") Long id,
            @Param("userId") Long userId);
}
