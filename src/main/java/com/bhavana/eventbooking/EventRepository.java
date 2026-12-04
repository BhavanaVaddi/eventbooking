
package com.bhavana.eventbooking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {

    // Reserve seats safely without overselling
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value =
        "UPDATE events " +
        "SET available_seats = available_seats - :count " +
        "WHERE id = :eventId " +
        "AND :count > 0 " +
        "AND available_seats >= :count",
        nativeQuery = true)
    int reserveSeats(
        @Param("eventId") Long eventId,
        @Param("count") int count
    );

    // Release seats without exceeding total capacity
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value =
        "UPDATE events " +
        "SET available_seats = available_seats + :count " +
        "WHERE id = :eventId " +
        "AND :count > 0 " +
        "AND available_seats + :count <= total_seats",
        nativeQuery = true)
    int releaseSeats(
        @Param("eventId") Long eventId,
        @Param("count") int count
    );
}
