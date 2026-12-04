
package com.bhavana.eventbooking;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public BookingController(
            BookingService bookingService,
            UserRepository userRepository,
            BookingRepository bookingRepository) {

        this.bookingService = bookingService;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    // Get logged-in user
    private User getLoggedInUser(UserDetails loggedInUser) {

        if (loggedInUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first");
        }

        return userRepository.findByEmail(loggedInUser.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"));
    }

    // 1. Create temporary seat hold
    @PostMapping("/hold")
    public ResponseEntity<Booking> createHold(
            @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails loggedInUser) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Booking details are required");
        }

        User user = getLoggedInUser(loggedInUser);

        try {
            Booking booking = bookingService.createHold(
                    request.getEventId(),
                    user.getId(),
                    request.getSeatCount(),
                    request.getIdempotencyKey());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(booking);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // 2. View my bookings
    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(
            @AuthenticationPrincipal UserDetails loggedInUser) {

        User user = getLoggedInUser(loggedInUser);

        List<Booking> bookings =
                bookingRepository.findByUserIdOrderByIdDesc(user.getId());

        return ResponseEntity.ok(bookings);
    }

    // 3. Confirm booking
    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<Booking> confirmBooking(
            @PathVariable Long bookingId,
            @RequestBody ConfirmRequest request,
            @AuthenticationPrincipal UserDetails loggedInUser) {

        if (request == null ||
                request.getIdempotencyKey() == null ||
                request.getIdempotencyKey().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency key is required");
        }

        User user = getLoggedInUser(loggedInUser);

        try {
            Booking booking = bookingService.confirmBooking(
                    bookingId,
                    user.getId(),
                    request.getIdempotencyKey());

            return ResponseEntity.ok(booking);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // 4. Cancel booking
    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Booking> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal UserDetails loggedInUser) {

        User user = getLoggedInUser(loggedInUser);

        try {
            Booking booking = bookingService.cancelBooking(
                    bookingId,
                    user.getId());

            return ResponseEntity.ok(booking);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
