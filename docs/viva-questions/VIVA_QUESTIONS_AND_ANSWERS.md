# Java Micro Project Viva Questions & Answers

**Project:** Classroom Seat Booking System  
**College:** JNN College of Engineering, Shivamogga — Dept. of ISE (Group 11)  
**Team:** Arhaan Khan (`4JN25IS021`), Aditi (`4JN25IS006`), Ankitha (`4JN25IS019`)

---

### 1. What is the purpose of this project?
The **Classroom Seat Booking System** automates classroom seat allocation for 40 configurable seats (`S01`–`S40`). Students can view live seat availability, select an available seat on a visual grid, book it with validated academic details, obtain a unique booking reference (`CSB-YYYYMMDD-XXXX`), search bookings, and cancel active bookings safely without allowing double booking or invalid cancellations.

### 2. Why did you use Java?
Java provides strong static typing, platform independence (JVM), built-in exception handling, object-oriented design support (encapsulation, interfaces, inheritance, polymorphism), thread/concurrency primitives, and enterprise-grade ecosystem support through Spring Boot and JPA.

### 3. What is Spring Boot?
Spring Boot is an opinionated framework built on top of the Spring Framework that simplifies application setup by providing auto-configuration, an embedded Tomcat web server, starter dependencies (`spring-boot-starter-web`, `data-jpa`, `thymeleaf`, `validation`), and production-ready project structure without manual XML configuration.

### 4. What is MVC architecture?
**Model–View–Controller (MVC)** separates the application into three responsibilities:
- **Model:** Domain entities (`Seat`, `Student`, `Booking`), DTOs, and service data passed to the UI.
- **View:** Thymeleaf HTML5 templates (`dashboard.html`, `seats.html`, `book.html`, etc.) rendered with Bootstrap 5.
- **Controller:** `@Controller` classes (`HomeController`, `DashboardController`, `BookingController`) that handle HTTP requests, invoke services, and return view names or redirects.

### 5. What is JPA?
**Jakarta Persistence API (JPA)** is a Java specification for Object-Relational Mapping (ORM). It defines annotations such as `@Entity`, `@Table`, `@Id`, `@ManyToOne`, and `EntityManager` operations to map Java classes to relational database tables.

### 6. What is Hibernate?
**Hibernate** is the concrete ORM implementation used by Spring Data JPA. It translates JPA entities and JPQL queries into SQL statements for the H2 database, manages entity lifecycles, and handles database connection/transaction integration.

### 7. What is a database transaction?
A database transaction is an atomic unit of work adhering to **ACID** properties (Atomicity, Consistency, Isolation, Durability). In our project, `@Transactional` ensures that updating `SEAT.status` to `BOOKED`, saving the `STUDENT`, and inserting the `BOOKING` row all succeed together or roll back completely if any error occurs.

### 8. How do you prevent double booking?
We prevent double booking at three layers:
1. **Database Row Locking (`PESSIMISTIC_WRITE`):** `SeatRepository.findBySeatNumberForUpdate` issues a `SELECT ... FOR UPDATE` lock inside `@Transactional`, serializing concurrent requests for the same seat.
2. **Domain State Validation:** Under the lock, `BookingManager` verifies `seat.isAvailable()` and checks `BookingRepository.existsBySeatSeatNumberIgnoreCaseAndBookingStatus(..., CONFIRMED)`.
3. **Per-USN Synchronization Guard & Unique Constraints:** A `synchronized (normalizedUsn.intern())` guard plus `STUDENT.usn` unique constraint prevents the same student from booking two seats concurrently.

### 9. What is encapsulation?
Encapsulation bundles data (fields) and behavior (methods) inside a class while hiding internal state using `private` fields and controlled `public` methods. For example, `Seat` encapsulates `seatId`, `seatNumber`, and `status` with domain methods `isAvailable()`, `markBooked()`, and `markAvailable()`.

### 10. What is the role of `BookingManager`?
`BookingManager` (implementing the `BookingOperations` interface) is the core domain manager responsible for:
- Returning currently available seats (`getAvailableSeats`)
- Validating student and seat booking rules (`validateBookingOperation`)
- Executing concurrency-safe atomic seat bookings (`bookSeat`)
- Verifying and cancelling active bookings while releasing seats (`cancelBooking`, `cancelBookingBySeatNumber`).

### 11. Explain the database tables in your project.
There are three normalized tables:
1. **`STUDENT`**: `id` (PK), `full_name`, `usn` (UNIQUE), `department`, `semester`, `created_at`, `updated_at`.
2. **`SEAT`**: `id` (PK), `seat_number` (UNIQUE, `S01`..`S40`), `status` (`AVAILABLE` / `BOOKED`), `created_at`, `updated_at`.
3. **`BOOKING`**: `id` (PK), `booking_reference` (UNIQUE), `student_id` (FK -> `STUDENT.id`), `seat_id` (FK -> `SEAT.id`), `booking_date`, `booking_status` (`CONFIRMED` / `CANCELLED`), `created_at`, `updated_at`.

### 12. Explain the complete booking workflow from UI to database.
1. Student opens `/seats` and clicks an available green seat (e.g. `S05`), turning it blue.
2. Clicking **Proceed to Booking Form** opens `/book?seat=S05`.
3. Student enters Full Name, USN, Department, and Semester and submits (`POST /book`).
4. `BookingController` runs `@Valid` Bean Validation; on success it calls `BookingService.bookSeat` -> `BookingManager.bookSeat`.
5. `BookingManager` acquires a `PESSIMISTIC_WRITE` lock on `S05`, verifies seat availability and no active booking for that USN, saves/updates `Student`, marks `Seat` as `BOOKED`, inserts `Booking` as `CONFIRMED` with reference `CSB-YYYYMMDD-XXXX`, and commits.
6. The controller redirects (PRG pattern) to `/bookings/confirm/{reference}` showing the receipt.

### 13. Why did you use the Post-Redirect-Get (PRG) pattern after booking?
In `BookingController.submitBooking`, returning `"redirect:/bookings/confirm/" + reference` prevents duplicate form resubmission if the user refreshes the confirmation page in the browser.

### 14. How do you ensure an available seat cannot be cancelled?
In `BookingManager`, cancellation first verifies that an active `CONFIRMED` booking exists (`BookingNotFoundException` / `InvalidCancellationException` if not), acquires a write lock on the `Seat`, and explicitly checks `if (seat.isAvailable())` before cancelling, throwing `InvalidCancellationException` if the seat is not currently booked.

### 15. How is H2 data persisted across application restarts?
`application.properties` configures `spring.datasource.url=jdbc:h2:file:./data/classroom_booking_db` with `spring.jpa.hibernate.ddl-auto=update`. Data is written to `./data/classroom_booking_db.mv.db`. On startup, `SeatDataInitializer` checks `if (seatRepository.count() > 0)` and skips re-seeding so existing bookings remain intact.

### 16. How are Abstraction, Inheritance, and Polymorphism used in this project?
- **Abstraction:** `BookingOperations` interface defines the contract for booking operations without exposing lock/repository internals.
- **Inheritance:** `BaseEntity` (`@MappedSuperclass`) provides `createdAt` and `updatedAt` timestamps inherited by `Seat`, `Student`, and `Booking`; `BookingException` is an abstract base class extended by specific exceptions (`SeatAlreadyBookedException`, `DuplicateStudentBookingException`, etc.).
- **Polymorphism:** `BookingService` and `GlobalExceptionHandler` handle `BookingOperations` / `BookingException` polymorphically based on runtime exception types and HTTP status mappings.

### 17. What is Thymeleaf and why did you choose it?
Thymeleaf is a modern server-side Java template engine for HTML5. Unlike JSP, Thymeleaf templates remain valid HTML files that work seamlessly with Spring MVC (`th:text`, `th:field`, `th:each`, `th:object`) and support reusable layout fragments (`th:replace`).

### 18. What is the difference between `@Controller` and `@RestController`?
`@Controller` returns HTML view names (resolved by Thymeleaf) for server-rendered web pages, whereas `@RestController` combines `@Controller` + `@ResponseBody` to return JSON/XML directly. In `DashboardController`, we use `@Controller` for `/dashboard` and `@ResponseBody` on `/api/dashboard/stats` for JSON stats.

### 19. What is the difference between an Entity and a DTO?
An **Entity** (`Seat`, `Student`, `Booking`) maps directly to a database table via JPA. A **DTO** (`BookingRequestDto`, `BookingResponseDto`, `SeatDto`, `DashboardStatsDto`) transfers validated form input or read-only view data between the UI and service layers without exposing database entities directly.

### 20. What does `@ControllerAdvice` (`GlobalExceptionHandler`) do?
`@ControllerAdvice` intercepts exceptions thrown across all controllers in one central place, returning clean user-friendly error pages (`error.html`) with appropriate HTTP statuses (400, 404, 409, 500) instead of raw stack traces.

### 21. Why did you set `spring.jpa.open-in-view=false`?
Disabling Open-Session-In-View prevents accidental lazy database queries during Thymeleaf HTML rendering. Instead, `BookingRepository` uses explicit `JOIN FETCH` queries inside service `@Transactional(readOnly = true)` methods, keeping data fetching predictable and performant.

### 22. How does server-side validation work in your booking form?
`BookingRequestDto` uses Jakarta Validation annotations (`@NotBlank`, `@Size`, `@Pattern`, `@Min`, `@Max`). Spring MVC validates the form via `@Valid` and populates `BindingResult` for field-level errors, while `BookingManager.validateBookingOperation` enforces those rules again at the service layer.

### 23. How is the unique Booking Reference generated?
`BookingManager.generateUniqueReference()` creates codes formatted as `CSB-YYYYMMDD-XXXX` (e.g., `CSB-20261215-1942`) using the current date and a 4-digit random number, checking `BookingRepository.findDetailedByBookingReference` to guarantee uniqueness.

### 24. Why didn't you put a `UNIQUE` constraint on `seat_id` or `student_id` in the `BOOKING` table?
Because a student or seat can have multiple historical `CANCELLED` bookings over time! Putting a plain `UNIQUE` constraint on `seat_id` or `student_id` would block a seat from ever being re-booked after a cancellation. Instead, row locking + transactional active-status checks enforce "at most one `CONFIRMED` booking per seat and per student."

### 25. What are Java Streams used for in this project?
In `SeatService.getAllSeatsWithOccupancy()` and `BookingService.searchBookings()`, Java Streams (`stream()`, `map()`, `filter()`, `collect(Collectors.toMap(...))`, `limit()`) cleanly transform entity lists into `SeatDto` and `BookingResponseDto` objects.

### 26. How do you configure the number of seats in the classroom?
`ClassroomProperties` binds properties prefixed with `classroom.*` from `application.properties` (`classroom.total-seats=40`, `classroom.seats-per-row=8`, `classroom.seat-prefix=S`). Changing `total-seats` on a fresh database automatically adjusts the initialized seat grid.

### 27. What automated tests did you implement?
We implemented 12 JUnit 5 & Spring Boot integration tests across `BookingServiceIntegrationTest` and `BookingControllerIntegrationTest`, covering: valid booking, booking an occupied seat, cancellation by reference and USN, rejecting unbooked seat cancellation, invalid student input, duplicate active USN booking, seat restoration after cancel, dashboard statistics updates, concurrent multi-threaded double-booking prevention, and MockMvc controller tests for all pages.

### 28. Why do tests use a separate `application-test.properties` profile?
`@ActiveProfiles("test")` points tests to an isolated in-memory H2 database (`jdbc:h2:mem:classroom_test_db`) with `create-drop`, ensuring test runs are fast, repeatable, and never corrupt the local persistent `./data/classroom_booking_db` file.

### 29. What happens if someone tries to cancel an already-cancelled booking?
`BookingManager.resolveBookingForCancellation` detects that the booking's `bookingStatus` is already `CANCELLED` and throws `InvalidCancellationException`, displaying a clear error alert without altering seat state.

### 30. What is `PESSIMISTIC_WRITE` vs `OPTIMISTIC` locking?
`PESSIMISTIC_WRITE` locks the database row (`SELECT ... FOR UPDATE`) immediately when read so concurrent transactions wait until the lock holder commits or rolls back. Optimistic locking (`@Version`) allows concurrent reads and fails at commit time with `OptimisticLockException`. Pessimistic write locking gives deterministic protection for high-contention seat booking.

### 31. How can the database be inspected during the viva demonstration?
Spring Boot's H2 Console is enabled at `http://localhost:8080/h2-console`. Using JDBC URL `jdbc:h2:file:./data/classroom_booking_db` and username `sa` (empty password), faculty can run `SELECT * FROM SEAT;`, `SELECT * FROM STUDENT;`, and `SELECT * FROM BOOKING;` live.

### 32. What future enhancements can be added to this system?
Multi-classroom support (`Room` entity), time-slot/timetable-based seat booking, student login authentication with college email/OTP, QR-code attendance check-in on confirmation receipts, and PDF/Excel attendance export.
