# AI Usage and Prompt Log

**Project:** Event Booking Backend  
**Developer:** Bhavana  
**Date:** December 4, 2026

## 1. Spring Boot Project Setup

**Prompt:**  
Help me build an event booking backend using Java, Spring Boot and MySQL.

**AI assistance:**  
Helped with project structure, entity classes, repositories and REST APIs.

**My contribution:**  
Created and configured the project in Eclipse and connected it to MySQL.

## 2. Authentication and Security

**Prompt:**  
Explain how to implement user registration, login and role-based access using Spring Security.

**AI mistake and correction:**  
Initially, event creation was publicly accessible. I identified this security issue and updated the security configuration so that only ADMIN users can create events.

**My contribution:**  
Tested registration, login, access to events and the restriction on event creation for normal USER accounts.

## 3. Seat Reservation and Concurrency

**Prompt:**  
How can I prevent two users from booking more seats than an event has available?

**AI mistake and correction:**  
An insufficient-seat request returned HTTP 500 during testing instead of a controlled error. I identified this issue and investigated transaction handling and exception handling. I also verified that a rejected booking did not reduce the available seat count.

## 4. Hold Expiration

**Prompt:**  
How can I automatically release seats when a temporary booking hold expires?

**AI assistance:**  
Helped implement a scheduled task that checks expired holds and releases their reserved seats.

**My contribution:**  
Tested the expiry workflow and checked that the event inventory was restored after the hold expired.

## 5. Idempotency

**Prompt:**  
How can I prevent duplicate bookings when a user repeats a booking request?

**AI assistance:**  
Helped implement idempotency-key validation and handling of repeated requests.

**My contribution:**  
Repeated a hold request using the same idempotency key and checked that the existing booking was returned instead of creating another booking.

## 6. Booking Ownership

**Prompt:**  
How can I ensure that users can only confirm or cancel their own bookings?

**AI assistance:**  
Helped implement ownership checks using the authenticated user's ID.

**My contribution:**  
Reviewed the ownership-checking logic in the booking service.

## 7. Learning and Debugging

I reviewed the generated code, asked for explanations, tested API responses using PowerShell, inspected database records and corrected issues during development.

I used AI as a development assistant and performed manual testing to understand and validate the application. I also investigated issues instead of treating unsuccessful tests as successful results.