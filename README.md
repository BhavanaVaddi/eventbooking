# Event Booking Backend System

**Developed by:** Bhavana Vaddi

**Technologies:** Java 21, Spring Boot, Spring Security, Spring Data JPA, MySQL

## Project Overview

The Event Booking Backend is a REST API application that allows users to browse events, temporarily reserve seats, confirm bookings and cancel reservations.

The application manages event capacity and prevents users from reserving more seats than are available.

## Technologies Used

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- MySQL 8
- Maven
- REST APIs
- Eclipse IDE

## Main Features

1. User registration and login.
2. Role-based access control using USER and ADMIN roles.
3. Event creation by authorised ADMIN users.
4. Event listing and seat availability.
5. Temporary seat reservation with a 2-minute expiry.
6. Booking confirmation with idempotency-key validation.
7. Booking cancellation and seat release.
8. Automatic expiry of temporary holds.
9. User-specific booking history.
10. Booking ownership validation.
11. Prevention of overselling using conditional database updates.

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/logout` | Logout |
| GET | `/api/events` | Browse events |
| GET | `/api/events/{id}` | View event |
| POST | `/api/events` | Create event (ADMIN) |
| POST | `/api/bookings/hold` | Hold seats |
| GET | `/api/bookings/my` | View my bookings |
| POST | `/api/bookings/{id}/confirm` | Confirm booking |
| POST | `/api/bookings/{id}/cancel` | Cancel booking |

## Database

**Database name:** `event_booking_db`

Main tables:

- users
- events
- bookings

## How to Run

1. Install Java 21 and MySQL 8.
2. Create the `event_booking_db` database.
3. Configure database connection details in `application.properties`.
4. Set the database credentials using environment variables.
5. Run the Spring Boot application from Eclipse or using Maven.
6. The backend API runs at `http://localhost:8082`.

## Important Implementation Details

- Seat reservation uses a conditional database UPDATE to prevent overselling.
- Temporary holds expire automatically through a scheduled task.
- The expiry scheduler checks for expired bookings every 5 seconds.
- Booking confirmation validates the original hold idempotency key.
- Booking ownership is checked using the authenticated user's ID.
- Transactions are used to manage booking and seat updates.

## Testing

The following workflows have been manually tested:

- User registration and login.
- User logout.
- Event listing.
- Event creation with ADMIN authorization.
- Rejection of event creation by normal USER accounts.
- Temporary seat reservation.
- Booking confirmation.
- Booking cancellation and seat release.
- Automatic hold expiry and seat release.
- Repeated booking requests using the same idempotency key.
- Rejection of booking requests exceeding available capacity.

**Note:** Full concurrent booking tests and the previously observed HTTP 500 response during one competing request require further investigation.

## Developer

**Bhavana Vaddi**

GitHub: https://github.com/BhavanaVaddi
