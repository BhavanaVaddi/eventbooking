
package com.bhavana.eventbooking;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    // Create a new event
    @Transactional
    public Event createEvent(Event event) {

        if (event == null) {
            throw new IllegalArgumentException("Event details are required");
        }

        if (event.getTitle() == null || event.getTitle().isBlank()) {
            throw new IllegalArgumentException("Event title is required");
        }

        if (event.getLocation() == null || event.getLocation().isBlank()) {
            throw new IllegalArgumentException("Event location is required");
        }

        if (event.getTotalSeats() <= 0) {
            throw new IllegalArgumentException("Total seats must be greater than zero");
        }

        if (event.getPrice() < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        event.setId(null);
        event.setTitle(event.getTitle().trim());
        event.setLocation(event.getLocation().trim());

        // Initially, all seats are available
        event.setAvailableSeats(event.getTotalSeats());

        return eventRepository.save(event);
    }

    // Get all events
    @Transactional(readOnly = true)
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // Get event by ID
    @Transactional(readOnly = true)
    public Event getEventById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        return eventRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found"));
    }
}
