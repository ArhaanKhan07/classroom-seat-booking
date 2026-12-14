# System Architecture, UML, ER & Data Flow Diagrams

**Project:** Classroom Seat Booking System  
**Institution:** JNN College of Engineering, Shivamogga — Dept. of Information Science & Engineering (ISE)  
**Group:** 11 (`Arhaan Khan - 4JN25IS021`, `Aditi - 4JN25IS006`, `Ankitha - 4JN25IS019`)

---

## 1. System Architecture Diagram

```mermaid
flowchart TB
    User["Student / Faculty Browser (HTML5, CSS3, Bootstrap 5, JS)"]
    subgraph Presentation["Presentation Layer (Spring MVC + Thymeleaf)"]
        HC["HomeController (/, /about)"]
        DC["DashboardController (/dashboard, /api/dashboard/stats)"]
        BC["BookingController (/seats, /book, /cancel, /bookings)"]
        GEH["GlobalExceptionHandler (@ControllerAdvice)"]
    end
    subgraph Service["Service & Domain Layer"]
        BO["«interface» BookingOperations"]
        BM["BookingManager (Validation, Locking, Book/Cancel)"]
        BS["BookingService (Search, Stats, Orchestration)"]
        SS["SeatService (Seat Map, Counts, ClassroomInfo)"]
    end
    subgraph Persistence["Persistence Layer (Spring Data JPA & Hibernate)"]
        SR["SeatRepository (PESSIMISTIC_WRITE)"]
        STR["StudentRepository (PESSIMISTIC_WRITE)"]
        BR["BookingRepository (JOIN FETCH Queries)"]
    end
    DB[("H2 Persistent File Database\n./data/classroom_booking_db.mv.db")]

    User <-->|HTTP GET / POST| Presentation
    HC --> BS
    HC --> SS
    DC --> BS
    DC --> SS
    BC --> BS
    BC --> SS
    BM -.implements.-> BO
    BS --> BM
    BS --> SS
    BM --> SR
    BM --> STR
    BM --> BR
    BS --> BR
    SS --> SR
    SS --> BR
    Persistence <-->|JDBC / SQL Transactions| DB
```

---

## 2. UML Use-Case Diagram

```mermaid
flowchart LR
    Student((Student))
    Coordinator((Faculty / Coordinator))

    subgraph System["Classroom Seat Booking System"]
        UC1([View Dashboard & Live Stats])
        UC2([View 40-Seat Classroom Layout])
        UC3([Select Available Seat])
        UC4([Submit Student Booking Form])
        UC5([Receive Booking Reference Receipt])
        UC6([Cancel Booking by Ref or USN])
        UC7([Search & Filter Bookings])
        UC8([View Booking Details])
        UC9([Inspect H2 Database Console])
    end

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    UC4 --> UC5
    Student --> UC6
    Student --> UC7
    Student --> UC8

    Coordinator --> UC1
    Coordinator --> UC2
    Coordinator --> UC7
    Coordinator --> UC8
    Coordinator --> UC6
    Coordinator --> UC9
```

---

## 3. UML Class Diagram

```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        #onCreate()
        #onUpdate()
    }

    class Seat {
        -Long seatId
        -String seatNumber
        -SeatStatus status
        +isAvailable() boolean
        +isBooked() boolean
        +markBooked() void
        +markAvailable() void
    }

    class Student {
        -Long id
        -String fullName
        -String usn
        -String department
        -Integer semester
    }

    class Booking {
        -Long id
        -String bookingReference
        -Student student
        -Seat seat
        -LocalDateTime bookingDate
        -BookingStatus bookingStatus
        +isConfirmed() boolean
        +cancel() void
    }

    class SeatStatus {
        <<enumeration>>
        AVAILABLE
        BOOKED
    }

    class BookingStatus {
        <<enumeration>>
        CONFIRMED
        CANCELLED
    }

    class BookingOperations {
        <<interface>>
        +getAvailableSeats() List~Seat~
        +validateBookingOperation(BookingRequestDto) void
        +bookSeat(BookingRequestDto) BookingResponseDto
        +cancelBooking(String) BookingResponseDto
    }

    class BookingManager {
        -SeatRepository seatRepository
        -StudentRepository studentRepository
        -BookingRepository bookingRepository
        +getAvailableSeats() List~Seat~
        +validateBookingOperation(BookingRequestDto) void
        +bookSeat(BookingRequestDto) BookingResponseDto
        +cancelBooking(String) BookingResponseDto
        +cancelBookingBySeatNumber(String) BookingResponseDto
    }

    class BookingService {
        -BookingManager bookingManager
        -BookingRepository bookingRepository
        -SeatService seatService
        +bookSeat(BookingRequestDto) BookingResponseDto
        +cancelBooking(String) BookingResponseDto
        +searchBookings(String, String, BookingStatus) List~BookingResponseDto~
        +getDashboardStats() DashboardStatsDto
    }

    class SeatService {
        -SeatRepository seatRepository
        -BookingRepository bookingRepository
        +getAllSeatsWithOccupancy() List~SeatDto~
        +getAvailableSeats() List~Seat~
        +countTotalSeats() long
        +countAvailableSeats() long
        +countBookedSeats() long
    }

    BaseEntity <|-- Seat
    BaseEntity <|-- Student
    BaseEntity <|-- Booking
    Seat --> SeatStatus
    Booking --> BookingStatus
    Booking "*" --> "1" Student : student_id
    Booking "*" --> "1" Seat : seat_id
    BookingOperations <|.. BookingManager
    BookingService --> BookingManager
    BookingService --> SeatService
```

---

## 4. Database Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    STUDENT {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR usn UK
        VARCHAR department
        INT semester
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    SEAT {
        BIGINT id PK
        VARCHAR seat_number UK
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    BOOKING {
        BIGINT id PK
        VARCHAR booking_reference UK
        BIGINT student_id FK
        BIGINT seat_id FK
        TIMESTAMP booking_date
        VARCHAR booking_status
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    STUDENT ||--o{ BOOKING : "makes"
    SEAT ||--o{ BOOKING : "reserved_in"
```

---

## 5. Data Flow Diagrams (DFD)

### Level 0 DFD (Context Diagram)

```mermaid
flowchart LR
    Student["Student / User"] -->|Seat Selection, Booking Form, Cancel Request, Search Query| System(("0.0\nClassroom Seat\nBooking System"))
    System -->|Live Seat Map, Confirmation Receipt, Stats, Error Alerts| Student
    System <-->|Read/Write Seats, Students, Bookings| DB[("H2 Database")]
```

### Level 1 DFD (Core Processes)

```mermaid
flowchart TB
    Student["Student / User"]

    P1(("1.0\nView Dashboard &\nSeat Availability"))
    P2(("2.0\nValidate Input &\nConcurrency Lock"))
    P3(("3.0\nConfirm Booking &\nGenerate Reference"))
    P4(("4.0\nVerify & Cancel\nBooking"))
    P5(("5.0\nSearch & Filter\nBookings"))

    D1[("D1: SEAT")]
    D2[("D2: STUDENT")]
    D3[("D3: BOOKING")]

    Student -->|Open Home / Seats| P1
    D1 -->|Seat Status S01..S40| P1
    D3 -->|Recent Bookings & Counts| P1
    P1 -->|Dashboard KPIs & Grid| Student

    Student -->|Name, USN, Dept, Sem, Seat| P2
    P2 -->|Check Seat & Active USN| D1
    P2 -->|Check Active Student| D3
    P2 -->|Validated Request| P3
    P3 -->|Update Status = BOOKED| D1
    P3 -->|Save/Update Student| D2
    P3 -->|Insert CONFIRMED Booking| D3
    P3 -->|Booking Reference CSB-...| Student

    Student -->|Reference or USN| P4
    D3 -->|Verify CONFIRMED Booking| P4
    D1 -->|Verify Seat = BOOKED| P4
    P4 -->|Status = CANCELLED| D3
    P4 -->|Status = AVAILABLE| D1
    P4 -->|Cancellation Receipt| Student

    Student -->|Name / USN / Status Filter| P5
    D3 -->|Matching Records| P5
    D2 -->|Student Info| P5
    P5 -->|Filtered Table| Student
```
