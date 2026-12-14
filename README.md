# CLASSROOM SEAT BOOKING SYSTEM

A full-stack Java Micro Project built with **Spring Boot 3.5**, **Spring MVC**, **Spring Data JPA**, **Hibernate**, **H2 File Database**, **Thymeleaf**, and **Bootstrap 5**.

---

## Project Information

| Field | Details |
| :--- | :--- |
| **Project Name** | Classroom Seat Booking System |
| **College** | JNN College of Engineering, Shivamogga |
| **Department** | Information Science and Engineering (ISE) |
| **Project Type** | Java Micro Project |
| **Group Number** | Group 11 |

### Team Members
1. **Arhaan Khan** — USN: `4JN25IS021`
2. **Aditi** — USN: `4JN25IS006`
3. **Ankitha** — USN: `4JN25IS019`

---

## Key Features

1. **Real-Time Operations Dashboard (`/`, `/dashboard`):**
   - Live KPI cards: Total Classroom Seats (`40`), Available Seats, Booked Seats, and Booking Percentage.
   - Classroom metadata (`ISE Smart Classroom`, `Room ISE-204`, `5 Rows × 8 Seats`).
   - Live Seat Snapshot (`S01`–`S40`) and Recent Bookings table.
2. **Interactive 40-Seat Classroom Layout (`/seats`):**
   - Organized 8 × 5 grid (`S01` to `S40`) with status legend:
     - **Green** = Available
     - **Red** = Booked
     - **Blue** = Currently Selected
   - Filter by All / Available / Booked, quick seat search, and Seat Inspector panel.
3. **Student Seat Booking (`/book`) & Confirmation (`/bookings/confirm/{reference}`):**
   - Captures Student Full Name, USN / Student ID, Department, Semester (1–8), and Seat Number.
   - Generates a unique booking reference (`CSB-YYYYMMDD-XXXX`) with copy & print receipt support.
4. **Concurrency-Safe Double Booking & Duplicate Prevention:**
   - Uses `@Transactional(isolation = Isolation.READ_COMMITTED)` + `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) row locks on `Seat` and `Student` plus a per-USN synchronization guard.
   - Prevents two concurrent users from booking the same seat and blocks duplicate active bookings for the same student USN.
5. **Safe Booking Cancellation (`/cancel`):**
   - Cancel by Booking Reference or Student USN with optional pre-cancel verification preview.
   - Prevents cancellation of non-existent, already-cancelled, or unbooked seats.
6. **Booking Management (`/bookings`, `/bookings/{reference}`):**
   - Search by Student Name, search by USN, filter by Booking Status (`CONFIRMED` / `CANCELLED`), view details modal/receipt, or cancel directly.
7. **About Project (`/about`) & H2 Console (`/h2-console`):**
   - Displays academic metadata, team roster, and architecture overview.

---

## Project Structure

```text
classroom-seat-booking/
├── .mvn/wrapper/                  # Maven Wrapper files (mvnw / mvnw.cmd)
├── src/
│   ├── main/
│   │   ├── java/com/classroom/booking/
│   │   │   ├── config/            # ClassroomProperties, SeatDataInitializer
│   │   │   ├── controller/        # HomeController, DashboardController, BookingController
│   │   │   ├── dto/               # BookingRequestDto, CancelBookingRequestDto, Response/Stats/Seat DTOs
│   │   │   ├── entity/            # BaseEntity, Seat, Student, Booking
│   │   │   ├── exception/         # BookingException hierarchy & GlobalExceptionHandler
│   │   │   ├── model/             # SeatStatus, BookingStatus, ClassroomInfo
│   │   │   ├── repository/        # SeatRepository, StudentRepository, BookingRepository
│   │   │   ├── service/           # BookingOperations, BookingManager, BookingService, SeatService
│   │   │   └── ClassroomBookingApplication.java
│   │   └── resources/
│   │       ├── static/css/app.css
│   │       ├── static/js/app.js
│   │       ├── templates/         # dashboard, seats, book, booking-confirmation, cancel, bookings, booking-details, about, error
│   │       └── application.properties
│   └── test/
│       ├── java/com/classroom/booking/
│       │   ├── BookingServiceIntegrationTest.java
│       │   └── BookingControllerIntegrationTest.java
│       └── resources/application-test.properties
├── docs/
│   ├── project-report/PROJECT_REPORT.md
│   ├── presentation/Classroom_Seat_Booking_System_Presentation.pptx
│   ├── diagrams/SYSTEM_ARCHITECTURE_AND_UML.md
│   ├── viva-questions/VIVA_QUESTIONS_AND_ANSWERS.md
│   ├── viva-questions/DEMONSTRATION_GUIDE.md
│   └── screenshots/               # Actual screenshots of the running application
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

---

## Windows PowerShell & VS Code Instructions

All commands below are written for **Windows PowerShell** inside VS Code Terminal or standalone PowerShell.

### 1. Check Java Version
```powershell
java -version
javac -version
```
*(Requires Java 17 or newer LTS, e.g., Java 17, 21, or 25.)*

### 2. Check Maven / Maven Wrapper Version
If Apache Maven is installed globally:
```powershell
mvn -version
```
Or use the included Maven Wrapper (works even if Maven is not installed globally):
```powershell
.\mvnw.cmd -version
```

### 3. Open the Project Folder
```powershell
cd C:\Users\hasan\.gemini\antigravity\scratch\classroom-seat-booking
code .
```

### 4. Install / Resolve Dependencies
```powershell
.\mvnw.cmd dependency:resolve
```
*(Or if using global Maven: `mvn dependency:resolve`)*

### 5. Run Automated Tests (JUnit 5 + Spring Boot)
```powershell
.\mvnw.cmd test
```

### 6. Build and Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
Or build the executable JAR and run it directly:
```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\classroom-seat-booking-1.0.0.jar
```
Wait until you see:
`Started ClassroomBookingApplication in ... seconds`

### 7. Open the Application in Your Browser
```powershell
Start-Process "http://localhost:8080"
```
Useful URLs:
- Dashboard: `http://localhost:8080/`
- Seat Layout: `http://localhost:8080/seats`
- Book a Seat: `http://localhost:8080/book`
- Cancel Booking: `http://localhost:8080/cancel`
- Booking Management: `http://localhost:8080/bookings`
- About Project: `http://localhost:8080/about`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/classroom_booking_db`, User: `sa`, Password: *(blank)*)

### 8. Stop the Application
In the PowerShell terminal running Spring Boot, press:
```text
Ctrl + C
```
If the process is running in the background or port 8080 is stuck:
```powershell
Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess | ForEach-Object { Stop-Process -Id $_ -Force }
```

---

## Troubleshooting Common Windows Errors

1. **`mvn : The term 'mvn' is not recognized`**
   - **Cause:** Apache Maven is not added to Windows `PATH`.
   - **Fix:** Use the bundled wrapper `.\mvnw.cmd spring-boot:run` and `.\mvnw.cmd test` instead of `mvn`.
2. **`Port 8080 was already in use`**
   - **Cause:** A previous instance of the application is still running.
   - **Fix:** Stop the process using the `Stop-Process` command above, or run on another port:
     ```powershell
     .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
     ```
3. **`Database may be already in use: Locked by another process`**
   - **Cause:** Two instances of the app (or an external tool) are accessing `./data/classroom_booking_db.mv.db` simultaneously.
   - **Fix:** Stop the other Java instance before starting a new one.
4. **Resetting All Demo Bookings to Fresh 40 Available Seats**
   - Stop the application (`Ctrl + C`), delete the `data/` folder, and restart:
     ```powershell
     Remove-Item -Recurse -Force .\data
     .\mvnw.cmd spring-boot:run
     ```
5. **Java Version Mismatch Error**
   - Verify `$env:JAVA_HOME` points to JDK 17+ (`C:\Program Files\Java\jdk-...`), or check `where.exe java`.

---

## Documentation Deliverables

- [Project Report (25 Sections)](docs/project-report/PROJECT_REPORT.md)
- [PowerPoint Presentation (12 Slides)](docs/presentation/Classroom_Seat_Booking_System_Presentation.pptx)
- [System Architecture, UML, ER & DFD Diagrams](docs/diagrams/SYSTEM_ARCHITECTURE_AND_UML.md)
- [32 Viva Questions & Answers](docs/viva-questions/VIVA_QUESTIONS_AND_ANSWERS.md)
- [Faculty Demonstration Script](docs/viva-questions/DEMONSTRATION_GUIDE.md)
- [Application Screenshots](docs/screenshots/)
