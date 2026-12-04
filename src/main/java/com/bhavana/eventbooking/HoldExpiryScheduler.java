
package com.bhavana.eventbooking;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class HoldExpiryScheduler {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public HoldExpiryScheduler(
            BookingRepository bookingRepository,
            EventRepository eventRepository) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    // Check expired holds every 5 seconds
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void expireBookings() {

        LocalDateTime now = LocalDateTime.now();

        List<Booking> expiredBookings =
                bookingRepository.findExpiredBookings(now);

        for (Booking booking : expiredBookings) {

            int updated = bookingRepository.expireBooking(
                    booking.getId(), now);

            // Release seats only if status changed successfully
            if (updated == 1) {

                int released = eventRepository.releaseSeats(
                        booking.getEventId(),
                        booking.getSeatCount());

                if (released != 1) {
                    throw new IllegalStateException(
                            "Could not release seats");
                }
            }
        }
    }
}
