# Faculty Demonstration Guide (Step-by-Step Script)

**Project:** Classroom Seat Booking System  
**College:** JNN College of Engineering, Shivamogga | Dept. of ISE | Group 11  
**Duration:** ~5–7 Minutes

---

## Pre-Demo Checklist
1. Open the project folder in **Visual Studio Code** (`classroom-seat-booking`).
2. Start the application from PowerShell using:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(Or `java -jar target\classroom-seat-booking-1.0.0.jar` after packaging.)*
3. Wait until the console logs:
   `Started ClassroomBookingApplication ...`
4. Open a browser to `http://localhost:8080`.

---

## Step 1: Home / Dashboard Overview (`http://localhost:8080`)
- **What to show:** Point out the SaaS navigation sidebar, topbar (`CLASSROOM SEAT BOOKING SYSTEM`), the 4 live KPI cards (**Total Classroom Seats: 40**, **Available Seats**, **Booked Seats**, **Booking Percentage**), the **Classroom Information** card (`ISE Smart Classroom`, `ISE-204`), the **Live Seat Snapshot**, and the **Recent Bookings** table.
- **Key talking point:** *"All metrics are dynamically computed from the H2 database in real time and update immediately after every booking or cancellation."*

## Step 2: Interactive Classroom Seat Layout (`http://localhost:8080/seats`)
- **What to show:** Click **Classroom Seats** in the sidebar. Show the 40 seats (`S01`–`S40`) arranged in 5 rows × 8 columns below the Smart Board podium, along with the color legend (**Green = Available**, **Red = Booked**, **Blue = Currently Selected**).
- **Action:**
  1. Use the filter buttons (`All`, `Available`, `Booked`) and the quick seat search (`S10`).
  2. Click an available green seat (e.g., `S10`). Point out that it turns **Blue** and the **Seat Inspector** panel updates with row/column coordinates.
  3. Click **Proceed to Booking Form** (`/book?seat=S10`).

## Step 3: Student Seat Booking & Validation (`/book`)
- **What to show:**
  1. **Validation Test (Optional quick demo):** Click **Confirm Seat Booking** with empty name/USN to show meaningful server-side validation feedback.
  2. **Valid Booking:** Enter:
     - Full Name: `Arhaan Khan`
     - USN: `4JN25IS021`
     - Department: `Information Science and Engineering (ISE)`
     - Semester: `3`
     - Seat: `S10`
  3. Submit the form -> show the **Booking Confirmation** receipt (`/bookings/confirm/CSB-...`) with the unique reference number, **Copy Reference** button, and **Print Receipt** option.

## Step 4: Double Booking & Duplicate Student Prevention
- **What to show:**
  1. Go to `/seats` and click the **Red (Booked)** seat `S10` -> show that the Seat Inspector blocks booking it again and displays the occupant's Name, USN, and Reference.
  2. Go to `/book`, select another available seat (e.g., `S11`), enter the **same USN (`4JN25IS021`)**, and submit -> show the conflict error preventing duplicate active bookings for the same student!
  3. Book `S11` for **Aditi (`4JN25IS006`)** and `S12` for **Ankitha (`4JN25IS019`)** to populate multiple active bookings.
- **Key talking point:** *"Even if two students click submit at the exact same millisecond, `BookingManager` uses `@Transactional` with `PESSIMISTIC_WRITE` row-level database locking so only one succeeds."*

## Step 5: Booking Management (`http://localhost:8080/bookings`)
- **What to show:**
  1. Show the summary counters and the full booking table.
  2. Search by Student Name (`Ankitha`) or USN (`4JN25IS006`).
  3. Filter by Booking Status (`Confirmed` / `Cancelled`).
  4. Click **View** on any row to open the **Booking Details** modal, and show the full receipt link.

## Step 6: Cancel Booking (`http://localhost:8080/cancel`)
- **What to show:**
  1. Enter an invalid reference (`CSB-000000`) and click **Verify Booking** -> show that unbooked/non-existent bookings cannot be cancelled.
  2. Enter Aditi's Booking Reference (or USN `4JN25IS006`), click **Verify Booking** to preview the active booking, then click **Confirm Cancellation**.
  3. Show the green **Cancellation Confirmation** card and click **View Updated Dashboard** to show that `Booked Seats` decreased, `Available Seats` increased, and `S11` is **Green (Available)** again!

## Step 7: Persistence & H2 Console Proof (`http://localhost:8080/h2-console`)
- **What to show:**
  1. Stop the Spring Boot server (`Ctrl + C`), restart it, and refresh `/dashboard` -> show that all bookings remain intact (stored in `./data/classroom_booking_db.mv.db`).
  2. Optionally open `/h2-console`, connect with JDBC URL `jdbc:h2:file:./data/classroom_booking_db` (user `sa`, blank password), and query `SELECT * FROM BOOKING;` and `SELECT * FROM SEAT;`.
  3. Finish on `/about` showing JNNCE, ISE Department, Group 11 team members, and layered architecture, and run `.\mvnw.cmd test` in PowerShell to show all 12 automated JUnit 5 tests passing.
