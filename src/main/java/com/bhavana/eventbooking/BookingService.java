
package com.bhavana.eventbooking;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    // 1. Create temporary seat hold
    @Transactional
    public Booking createHold(
            Long eventId,
            Long userId,
            int seatCount,
            String idempotencyKey) {

        if (eventId == null || eventId <= 0
                || userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid event or user");
        }

        if (seatCount <= 0) {
            throw new IllegalArgumentException(
                    "Seat count must be greater than zero");
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Valid idempotency key is required (maximum 100 characters)");
        }

        idempotencyKey = idempotencyKey.trim();

        // Check for an existing request
        var existingBooking =
                bookingRepository.findByIdempotencyKey(idempotencyKey);

        if (existingBooking.isPresent()) {

            Booking existing = existingBooking.get();

            if (!existing.getUserId().equals(userId)
                    || !existing.getEventId().equals(eventId)
                    || existing.getSeatCount() != seatCount) {

                throw new IllegalArgumentException(
                        "Idempotency key already used for another request");
            }

            return existing;
        }

        // Reserve seats atomically
        int updatedRows =
                eventRepository.reserveSeats(eventId, seatCount);

        if (updatedRows != 1) {
            throw new IllegalArgumentException(
                    "Event not found or not enough seats available");
        }

        // Create booking
        Booking booking = new Booking();

        booking.setEventId(eventId);
        booking.setUserId(userId);
        booking.setSeatCount(seatCount);
        booking.setStatus("HELD");

        // Hold expires after exactly two minutes
        booking.setExpiresAt(
                LocalDateTime.now().plusMinutes(2));

        booking.setIdempotencyKey(idempotencyKey);

        return bookingRepository.save(booking);
    }

    // 2. Confirm booking using the original hold idempotency key
    @Transactional
    public Booking confirmBooking(
            Long bookingId,
            Long userId,
            String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency key is required");
        }

        Booking booking = bookingRepository.findByIdAndUserId(
                bookingId, userId
        ).orElseThrow(() -> new IllegalArgumentException(
                "Booking not found"));

        if (!idempotencyKey.trim().equals(
                booking.getIdempotencyKey())) {
            throw new IllegalArgumentException(
                    "Invalid idempotency key");
        }

        // Repeated confirmation is safe
        if ("CONFIRMED".equals(booking.getStatus())) {
            return booking;
        }

        return confirmBooking(bookingId, userId);
    }

    // 3. Confirm temporary booking
    @Transactional
    public Booking confirmBooking(Long bookingId, Long userId) {

        LocalDateTime now = LocalDateTime.now();

        int updatedRows = bookingRepository.confirmBooking(
                bookingId, userId, now);

        if (updatedRows == 1) {
            return bookingRepository.findByIdAndUserId(
                    bookingId, userId
            ).orElseThrow(() -> new IllegalArgumentException(
                    "Booking not found"));
        }

        Booking booking = bookingRepository.findByIdAndUserId(
                bookingId, userId
        ).orElseThrow(() -> new IllegalArgumentException(
                "Booking not found"));

        if ("CONFIRMED".equals(booking.getStatus())) {
            return booking;
        }

        if ("EXPIRED".equals(booking.getStatus())
                || (booking.getExpiresAt() != null
                && !booking.getExpiresAt().isAfter(now))) {

            throw new IllegalArgumentException(
                    "Booking hold has expired");
        }

        throw new IllegalArgumentException(
                "Booking cannot be confirmed");
    }

    // 4. Cancel booking and release seats
    @Transactional
    public Booking cancelBooking(Long bookingId, Long userId) {

        int updatedRows = bookingRepository.cancelBooking(
                bookingId, userId);

        Booking booking = bookingRepository.findByIdAndUserId(
                bookingId, userId
        ).orElseThrow(() -> new IllegalArgumentException(
                "Booking not found"));

        if (updatedRows == 1) {

            int releasedRows = eventRepository.releaseSeats(
                    booking.getEventId(),
                    booking.getSeatCount());

            if (releasedRows != 1) {
                throw new IllegalStateException(
                        "Could not release seats");
            }

            return booking;
        }

        // Repeated cancellation does not release seats again
        if ("CANCELLED".equals(booking.getStatus())) {
            return booking;
        }

        throw new IllegalArgumentException(
                "Booking cannot be cancelled. Current status: "
                + booking.getStatus());
    }
}
