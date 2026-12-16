# CLASSROOM SEAT BOOKING SYSTEM
## Java Micro Project Report
## Group 11
---

## 1. Cover Page

<div align="center">

### **JNN COLLEGE OF ENGINEERING, SHIVAMOGGA**
*(Affiliated to Visvesvaraya Technological University, Belagavi | Approved by AICTE, New Delhi)*

### **DEPARTMENT OF INFORMATION SCIENCE AND ENGINEERING (ISE)**

---

## **CLASSROOM SEAT BOOKING SYSTEM**

*A Java Micro Project Report submitted in partial fulfillment of the academic requirements for the Java Programming / Full-Stack Micro Project*

**Submitted By — Group 11**

| Sl. No. | Student Name | USN |
| :---: | :--- | :--- |
| 1 | **Arhaan Khan** | `4JN25IS021` |
| 2 | **Aditi** | `4JN25IS006` |
| 3 | **Ankitha** | `4JN25IS019` |

**Department:** Information Science and Engineering (ISE)  
**Academic Year:** 2026–2027

</div>

---

## 2. Certificate Template

<div align="center">

### **JNN COLLEGE OF ENGINEERING, SHIVAMOGGA**
**DEPARTMENT OF INFORMATION SCIENCE AND ENGINEERING**

### **CERTIFICATE**

</div>

This is to certify that the Java Micro Project entitled **"CLASSROOM SEAT BOOKING SYSTEM"** has been bonafide carried out by **Arhaan Khan (`4JN25IS021`)**, **Aditi (`4JN25IS006`)**, and **Ankitha (`4JN25IS019`)** of **Group 11**, students of the Department of Information Science and Engineering, JNN College of Engineering, Shivamogga, in partial fulfillment of the requirements for the Java Micro Project during the academic year 2026–2027.

<br>

| Signature of Faculty Guide | Signature of Head of Department |
| :--- | :--- |
| **Prof and Guided by: Dr Chethan G S ** | HOD:**Dr. Raghavendra Jingade** |
| Dept. of ISE, JNNCE, Shivamogga | Professor & Head, Dept. of ISE, JNNCE |

<br>

**External Examiners:**  
1. ___________________________  
2. ___________________________  

---

## 3. Acknowledgement

We express our sincere gratitude to the Management and Principal of **JNN College of Engineering, Shivamogga** for providing an encouraging academic environment and modern computing facilities to carry out this Java Micro Project.

We extend our heartfelt thanks to the Head of the Department of **Information Science and Engineering (ISE)** and our project faculty guide for their continuous guidance, valuable feedback, and encouragement throughout the design, development, and testing of the **Classroom Seat Booking System**.

Finally, we thank our teammates, classmates, and family members for their constant support and cooperation during every phase of this project.

— **Group 11** (*Arhaan Khan, Aditi, Ankitha*)

---

## 4. Abstract

Managing classroom seat allocation manually or through static spreadsheets frequently causes double-booking conflicts, inconsistent attendance records, and lack of real-time visibility into seat availability. The **Classroom Seat Booking System** is a full-stack web application developed using **Java**, **Spring Boot 3.5**, **Spring MVC**, **Spring Data JPA**, **Hibernate**, **Thymeleaf**, **Bootstrap 5**, and an **H2 persistent file database**.

The system models a configurable 40-seat smart classroom (`S01`–`S40`) with an interactive color-coded seat grid (**Green** = Available, **Red** = Booked, **Blue** = Currently Selected), real-time dashboard KPIs, server-side student input validation, unique booking reference generation (`CSB-YYYYMMDD-XXXX`), booking search and filtering, and safe booking cancellation. To prevent race conditions and double booking when multiple students attempt to reserve the same seat simultaneously, the service layer executes atomic database transactions protected by `PESSIMISTIC_WRITE` row-level locking and per-USN synchronization guards. Automated JUnit 5 integration tests and live browser verification confirm correctness, concurrency safety, and persistent storage across server restarts.

---

## 5. Introduction

In academic institutions, organized classroom seating is essential for laboratory sessions, coding workshops, internal assessments, and smart classroom sessions. Traditional paper registers or ad-hoc messaging lack concurrency control, live occupancy tracking, and structured booking verification.

The **Classroom Seat Booking System** delivers a modern, SaaS-styled web platform built on clean object-oriented and layered software engineering principles. Every operation—from viewing classroom capacity on the dashboard to clicking an available seat, submitting validated student details, receiving a printable confirmation receipt, searching historical records, and cancelling a reservation—is backed by persistent relational database transactions.

---

## 6. Problem Statement

Manual and non-transactional classroom seat allocation suffers from the following problems:
1. **Double Booking:** Two students can claim or be assigned the same seat simultaneously without row-level locking.
2. **Duplicate Student Bookings:** A single student may reserve multiple seats without automated USN checking.
3. **Invalid Cancellations:** Attempting to cancel unbooked seats or already-cancelled records causes data inconsistency.
4. **No Real-Time Visibility:** Students and faculty cannot see live seat availability, occupancy percentage, or seat occupant information instantly.
5. **Poor Record Traceability:** Lack of unique booking reference IDs and searchable booking logs makes verification slow.

---

## 7. Objectives

1. Develop a full-stack web application in Java and Spring Boot following clean layered MVC architecture.
2. Provide an interactive 40-seat classroom grid (`S01`–`S40`) with intuitive color coding (**Green** Available, **Red** Booked, **Blue** Selected).
3. Implement server-side validation and business rules for student Full Name, USN, Department, Semester (1–8), and Seat Number.
4. Prevent double booking and duplicate active student bookings using ACID database transactions and pessimistic locking.
5. Allow safe cancellation by Booking Reference or Student USN, strictly rejecting unbooked seats.
6. Provide a live Dashboard and a Booking Management portal with search by Name/USN and status filtering.
7. Persist all classroom seats, students, and bookings in an H2 file database across restarts.
8. Verify all functional and concurrency scenarios with automated JUnit 5 tests.

---

## 8. Existing System

In the existing manual/spreadsheet process:
- Faculty or coordinators circulate paper sign-up sheets or shared Google Forms/spreadsheets.
- Seat numbers are entered manually as text without validating whether a seat is already occupied.
- Checking remaining capacity requires manual counting.
- Cancellations require editing or deleting rows manually, risking accidental corruption of other students' entries.

**Disadvantages of Existing System:** Prone to human error, zero concurrency protection, slow search, no instant booking receipts, and poor user experience.

---

## 9. Proposed System

The proposed **Classroom Seat Booking System** automates the entire lifecycle:
- **Automatic Initialization:** Automatically seeds seats `S01`–`S40` on first launch while preserving existing bookings on subsequent restarts.
- **Interactive Seat Layout:** Displays a responsive 5 × 8 classroom grid with live hover tooltips, status filters, search, and inspector panel.
- **Transactional Booking Engine:** `BookingManager` validates all student details, locks the requested `Seat` row (`PESSIMISTIC_WRITE`), checks active USN rules, generates a unique `CSB-YYYYMMDD-XXXX` reference, and updates seat status atomically.
- **Safe Cancellation:** Verifies booking existence, active status, and booked seat state before releasing the seat back to `AVAILABLE`.
- **Live Analytics Dashboard & Management:** Automatically recalculates Total Seats, Available Seats, Booked Seats, and Booking Percentage after every action.

---

## 10. Hardware and Software Requirements

### Hardware Requirements (Minimum / Recommended)
- **Processor:** Intel Core i3 / AMD Ryzen 3 or higher (64-bit)
- **RAM:** 4 GB minimum (8 GB recommended)
- **Storage:** 500 MB free disk space (for JDK, Maven dependencies, and H2 database files)
- **Display:** 1280 × 720 resolution or higher

### Software Requirements
- **Operating System:** Windows 10/11, Linux, or macOS
- **Java Development Kit:** Java 17 LTS or newer LTS (verified on Oracle JDK 25.0.5.1 compiling with Java 17 target)
- **Build Tool:** Apache Maven 3.9.x (or included Maven Wrapper `mvnw.cmd` / `mvnw`)
- **Framework:** Spring Boot 3.5.16
- **Database:** H2 Database 2.3.x (Embedded Persistent File Storage)
- **Browser:** Google Chrome, Microsoft Edge, or Mozilla Firefox
- **IDE Compatibility:** Visual Studio Code, IntelliJ IDEA, or Eclipse

---

## 11. Technology Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | Java 17+ | Core object-oriented business logic & concurrency safety |
| **Backend Framework** | Spring Boot 3.5.16, Spring MVC | Embedded Tomcat server, dependency injection, web routing |
| **Persistence / ORM** | Spring Data JPA, Hibernate 6.6 | Entity mapping, JPQL queries, `PESSIMISTIC_WRITE` locks |
| **Validation** | Jakarta Bean Validation (`hibernate-validator`) | Declarative DTO constraints (`@NotBlank`, `@Pattern`, `@Min`, `@Max`) |
| **Database** | H2 Database (File Mode) | Persistent storage (`./data/classroom_booking_db.mv.db`) + Web Console |
| **View Engine** | Thymeleaf 3.1 | Server-side HTML5 templates and reusable layout fragments |
| **Frontend UI** | HTML5, CSS3, Bootstrap 5.3, Bootstrap Icons, JavaScript | Responsive SaaS layout, interactive 40-seat grid, modals, print receipt |
| **Build & Test** | Apache Maven 3.9, JUnit 5, Spring Boot Test, MockMvc | Dependency management, packaging, and automated integration tests |

---

## 12. System Architecture

The application follows a **4-Tier Layered Architecture**:

1. **Presentation Layer (`controller/`, `templates/`, `static/`):**
   - `HomeController`, `DashboardController`, and `BookingController` map HTTP routes (`/`, `/dashboard`, `/seats`, `/book`, `/bookings/confirm/{ref}`, `/cancel`, `/bookings`, `/about`).
   - `GlobalExceptionHandler` (`@ControllerAdvice`) catches domain and runtime exceptions cleanly and renders `error.html`.
2. **Service & Domain Layer (`service/`):**
   - `BookingOperations` interface defines core booking contracts.
   - `BookingManager` implements validation, concurrency locking, booking creation, and cancellation rules.
   - `BookingService` and `SeatService` coordinate search, filtering, seat occupancy DTO mapping, and dashboard analytics.
3. **Persistence Layer (`repository/`, `entity/`):**
   - `SeatRepository`, `StudentRepository`, and `BookingRepository` extend `JpaRepository` with `JOIN FETCH` and `@Lock(LockModeType.PESSIMISTIC_WRITE)` queries.
4. **Database Layer (`./data/classroom_booking_db`):**
   - Stores `STUDENT`, `SEAT`, and `BOOKING` tables persistently on disk.

*(See [SYSTEM_ARCHITECTURE_AND_UML.md](../diagrams/SYSTEM_ARCHITECTURE_AND_UML.md) for full Mermaid diagrams.)*

---

## 13. UML Use-Case Diagram

Primary actors: **Student** and **Faculty / Coordinator**.
- **Student Use Cases:** View Dashboard, View 40-Seat Classroom Layout, Select Available Seat, Submit Booking Form, Receive Unique Booking Reference, Cancel Booking (by Ref/USN), Search/Filter Bookings, View Booking Receipt.
- **Faculty / Coordinator Use Cases:** Monitor Classroom Occupancy Metrics, Audit Booking Management Table, Cancel Invalid/Expired Bookings, Inspect H2 Database Console.

*(Visual diagram available in [SYSTEM_ARCHITECTURE_AND_UML.md](../diagrams/SYSTEM_ARCHITECTURE_AND_UML.md#2-uml-use-case-diagram).)*

---

## 14. Class Diagram

Key classes and OOP relationships:
- **`BaseEntity` (`@MappedSuperclass`)** -> inherited by **`Seat`**, **`Student`**, and **`Booking`** (provides automatic `createdAt` & `updatedAt` auditing).
- **`Seat`**: `seatId`, `seatNumber`, `status` (`SeatStatus`), encapsulation helpers `isAvailable()`, `markBooked()`, `markAvailable()`.
- **`BookingOperations` (Interface)** -> implemented by **`BookingManager`** (Abstraction & Polymorphism).
- **`BookingException` (Abstract Base Class)** -> extended by `SeatNotFoundException`, `SeatAlreadyBookedException`, `DuplicateStudentBookingException`, `BookingNotFoundException`, `InvalidCancellationException`, `InvalidStudentDataException`.

*(Visual class diagram available in [SYSTEM_ARCHITECTURE_AND_UML.md](../diagrams/SYSTEM_ARCHITECTURE_AND_UML.md#3-uml-class-diagram).)*

---

## 15. Database ER Diagram

Three normalized relational tables with Primary Keys, Foreign Keys, Unique Constraints, and Indexes:
- **`STUDENT` (`id` PK, `full_name`, `usn` UNIQUE, `department`, `semester`)**
- **`SEAT` (`id` PK, `seat_number` UNIQUE, `status`)**
- **`BOOKING` (`id` PK, `booking_reference` UNIQUE, `student_id` FK -> `STUDENT.id`, `seat_id` FK -> `SEAT.id`, `booking_date`, `booking_status`)**

Cardinality:
- One `STUDENT` (1) makes Zero-or-Many `BOOKING` records (0..*), with application/transactional guarantee of at most **1 active `CONFIRMED`** booking at any time.
- One `SEAT` (1) participates in Zero-or-Many `BOOKING` records (0..*), with database-locked guarantee of at most **1 active `CONFIRMED`** booking at any time.

*(Visual ER diagram available in [SYSTEM_ARCHITECTURE_AND_UML.md](../diagrams/SYSTEM_ARCHITECTURE_AND_UML.md#4-database-entity-relationship-er-diagram).)*

---

## 16. Data Flow Diagram (DFD)

- **Level 0 (Context DFD):** Shows data exchange between Student/User, the Classroom Seat Booking System (`0.0`), and the H2 Database.
- **Level 1 DFD:** Breaks the system into 5 processes:
  - `1.0` View Dashboard & Seat Availability
  - `2.0` Validate Input & Acquire Concurrency Lock
  - `3.0` Confirm Booking & Generate Reference
  - `4.0` Verify & Cancel Booking
  - `5.0` Search & Filter Bookings

*(Visual Level 0 and Level 1 DFDs available in [SYSTEM_ARCHITECTURE_AND_UML.md](../diagrams/SYSTEM_ARCHITECTURE_AND_UML.md#5-data-flow-diagrams-dfd).)*

---

## 17. Module Descriptions

1. **Dashboard Module (`DashboardController`, `BookingService`, `dashboard.html`):** Aggregates total/available/booked seat counts, computes booking percentage, displays room metadata (`ISE-204`), live seat snapshot, and 6 most recent bookings.
2. **Seat Layout Module (`BookingController`, `SeatService`, `seats.html`, `app.js`):** Renders 40 interactive seats (`S01`–`S40`) in 5 × 8 layout with filter buttons, seat search, live blue selection highlight, and occupant inspector for red seats.
3. **Booking & Concurrency Module (`BookingManager`, `BookingOperations`, `book.html`, `booking-confirmation.html`):** Validates student inputs, locks the `Seat` row with `PESSIMISTIC_WRITE`, checks duplicate active USN bookings, persists `Student` and `Booking`, updates `Seat` to `BOOKED`, and issues a printable confirmation receipt.
4. **Cancellation Module (`BookingManager`, `cancel.html`):** Supports lookup preview and cancellation by either Booking Reference (`CSB-...`) or Student USN (`4JN25IS...`), rejecting non-existent, already-cancelled, or unbooked seats.
5. **Booking Management Module (`BookingController`, `BookingRepository`, `bookings.html`, `booking-details.html`):** Provides server-side search by student name, search by USN, status filtering (`Confirmed` / `Cancelled`), quick detail modal, full receipt view, and one-click cancellation.
6. **Exception & Initialization Module (`GlobalExceptionHandler`, `SeatDataInitializer`, `ClassroomProperties`):** Handles all domain/HTTP errors cleanly and seeds `S01`–`S40` only when the `SEAT` table is empty.

---

## 18. Implementation Details

- **Package Structure:** `com.classroom.booking.{config, controller, dto, entity, exception, model, repository, service}`
- **Concurrency Strategy:**
  ```java
  synchronized (normalizedUsn.intern()) {
      Seat seat = seatRepository.findBySeatNumberForUpdate(normalizedSeat)
              .orElseThrow(() -> new SeatNotFoundException(normalizedSeat));
      if (!seat.isAvailable() || bookingRepository.existsBySeatSeatNumberIgnoreCaseAndBookingStatus(
              normalizedSeat, BookingStatus.CONFIRMED)) {
          throw new SeatAlreadyBookedException(seat.getSeatNumber());
      }
      ...
  }
  ```
- **Unique Reference Generation:** `CSB-yyyyMMdd-XXXX` verified against existing records before persisting.
- **Persistent H2 Configuration:** `jdbc:h2:file:./data/classroom_booking_db` with `spring.jpa.hibernate.ddl-auto=update` and externalized `${DB_PASSWORD:}` (zero hardcoded passwords).

---

## 19. Application Screenshots

### 19.1 Classroom Operations Dashboard
![Classroom Operations Dashboard](../screenshots/01-dashboard.png)
*Figure 19.1: Real-time Dashboard showing 40 total seats, 38 available, 2 booked (5.0%), Classroom Information, Live Seat Snapshot, and Recent Bookings.*

### 19.2 Interactive 40-Seat Classroom Layout
![Interactive 40-Seat Classroom Layout](../screenshots/02-classroom-seat-layout.png)
*Figure 19.2: Classroom Seat Selection grid (`S01`–`S40`) with Green (Available), Red (Booked), and Blue (Currently Selected `S05`) states plus Seat Inspector.*

### 19.3 Student Seat Booking Form
![Student Seat Booking Form](../screenshots/03-student-booking-form.png)
*Figure 19.3: Student Booking Form with validated fields and synced Quick Seat Picker.*

### 19.4 Booking Confirmation Receipt
![Booking Confirmation Receipt](../screenshots/04-booking-confirmation.png)
*Figure 19.4: Confirmation page displaying unique Booking Reference (`CSB-20261215-1448`), Copy Reference, and Print Receipt controls.*

### 19.5 Cancel Booking & Confirmation
![Cancel Booking Confirmation](../screenshots/05-cancel-booking.png)
*Figure 19.5: Cancel Booking portal confirming cancellation of `CSB-20261215-4708` and releasing seat `S14` back to Available.*

### 19.6 Booking Management (Search & Filter)
![Booking Management](../screenshots/06-booking-management.png)
*Figure 19.6: Booking Management table with search by Student Name/USN, Status Filter, Details Modal, and Cancel actions.*

### 19.7 About Project & Team Profile
![About Project](../screenshots/07-about-project.png)
*Figure 19.7: About Project page presenting JNNCE Shivamogga, Dept. of ISE, Group 11 team members, and layered architecture.*

---

## 20. Test Cases and Results

All 12 automated JUnit 5 & Spring Boot integration tests (`BookingServiceIntegrationTest` — 9 tests; `BookingControllerIntegrationTest` — 3 tests) executed and **passed (0 failures, 0 errors, 0 skipped)**, complemented by full end-to-end browser verification on `http://localhost:8080`.

| Test ID | Test Case Description | Expected Result | Observed Result | Status |
| :---: | :--- | :--- | :--- | :---: |
| TC-01 | Initial classroom seed & valid booking (`S05`, `4JN25IS021`) | 40 seats created; booking `CONFIRMED`; `S05` becomes `BOOKED` | Passed (`CSB-...` generated) | **PASS** |
| TC-02 | Attempt booking already-booked seat (`S10`) | Throws `SeatAlreadyBookedException` | Rejected with conflict error | **PASS** |
| TC-03 | Cancel active booking by reference and by USN | Status becomes `CANCELLED`; seat returns to `AVAILABLE` | Both reference & USN cancelled | **PASS** |
| TC-04 | Attempt cancelling unbooked seat (`S20`) or unknown ref | Throws `InvalidCancellationException` / `BookingNotFoundException` | Rejected safely | **PASS** |
| TC-05 | Submit blank name, invalid USN, empty dept, invalid sem (9), unknown seat (`S99`) | Throws `InvalidStudentDataException` / `SeatNotFoundException` | All 5 invalid inputs rejected | **PASS** |
| TC-06 | Duplicate active booking for same USN (`4JN25IS006`) | Throws `DuplicateStudentBookingException` | Rejected with existing seat info | **PASS** |
| TC-07 | Seat availability & re-booking after cancellation (`S07`) | `S07` returns to available list and can be booked by another student | Restored and re-booked cleanly | **PASS** |
| TC-08 | Dashboard statistics accuracy after 2 bookings & 1 cancel | 40 -> 38 avail / 2 booked (5.0%) -> 39 avail / 1 booked (2.5%) | Exact metrics verified | **PASS** |
| TC-09 | Concurrent 2-thread booking race on same seat (`S25`) | Strictly 1 succeeds, 1 fails with `SeatAlreadyBookedException` | 1 confirmed, 1 rejected | **PASS** |
| TC-10 | MockMvc rendering of all 7 web UI routes | HTTP `200 OK` on `/`, `/dashboard`, `/seats`, `/book`, `/cancel`, `/bookings`, `/about` | All 7 pages rendered | **PASS** |
| TC-11 | Web POST booking & validation error rendering | Valid POST redirects to `/bookings/confirm/CSB-*`; invalid POST shows errors | Verified via MockMvc & Browser | **PASS** |
| TC-12 | Database persistence across server restart | Restart detects 40 existing seats & preserves previous bookings | Verified on live server restart | **PASS** |

---

## 21. Advantages

1. **Zero Double Booking:** Database `PESSIMISTIC_WRITE` row locks eliminate concurrent seat booking conflicts.
2. **Real-Time Visibility:** Instant dashboard analytics and interactive color-coded classroom grid.
3. **Data Integrity:** Enforces one active seat per student USN and blocks cancellation of unbooked seats.
4. **Persistent & Zero-Setup:** Embedded H2 file database requires no external MySQL/PostgreSQL installation for college demos.
5. **Responsive Professional UI:** Works cleanly on laptops, projectors, tablets, and mobile phones.

---

## 22. Limitations

1. Configured for a single classroom (`ISE-204`) at a time (though seat count is configurable).
2. Does not enforce login/password authentication (designed intentionally for frictionless local academic demonstration).
3. Does not split bookings by separate lecture time slots or calendar dates.

---

## 23. Future Enhancements

1. **Multi-Room Support:** Allow selecting across multiple classrooms and labs (`ISE-204`, `ISE-Lab-1`, etc.).
2. **Time-Slot Scheduling:** Support hourly timetable slots and recurring semester bookings.
3. **QR Code Check-In:** Embed scannable QR codes on booking confirmation receipts for automated attendance.
4. **Role-Based Authentication:** Integrate college email / Spring Security login for students and faculty admins.
5. **Report Exports:** Export daily seat occupancy reports to PDF and Excel (`.xlsx`).

---

## 24. Conclusion

The **Classroom Seat Booking System** successfully fulfills all functional, architectural, and reliability objectives of the Java Micro Project. Built with Spring Boot 3.5, Spring MVC, Spring Data JPA, Hibernate, Thymeleaf, Bootstrap 5, and persistent H2 storage, the application delivers a production-grade SaaS user experience while maintaining clean, readable, object-oriented Java code suitable for second-year Information Science and Engineering students. All core business rules, concurrency safeguards, persistence across restarts, and 12 automated tests have been thoroughly executed and verified.

---

## 25. References

1. Spring Boot 3.5 Reference Documentation — https://docs.spring.io/spring-boot/
2. Spring Data JPA Reference Documentation — https://docs.spring.io/spring-data/jpa/reference/
3. Hibernate ORM User Guide — https://hibernate.org/orm/documentation/
4. Thymeleaf Official Documentation — https://www.thymeleaf.org/documentation.html
5. H2 Database Engine Documentation — https://www.h2database.com/html/main.html
6. Bootstrap 5 Documentation — https://getbootstrap.com/docs/5.3/
7. JUnit 5 User Guide — https://junit.org/junit5/docs/current/user-guide/
