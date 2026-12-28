# RevOptima QA — Dynamic Pricing Engine & Automated Test Pyramid

**RevOptima** is a full-stack **Hospitality & Airport Car Park Revenue Optimization** web application paired with a **3-tier automated testing framework** built with Java, Spring Boot, JPA/Hibernate, REST Assured, Selenium WebDriver, JUnit 5, Maven, JaCoCo, and CI/CD.

It simulates a real-world revenue management system—calculating dynamic room and parking rates from live occupancy and day-of-week rules while enforcing overbooking protection—and demonstrates how to test it using the **Testing Pyramid** (70% Unit → 20% API/SQL Integration → 10% Selenium UI E2E).

---

## What This Project Does

### 1. Dynamic Pricing & Reservation Engine (System Under Test)
- **Inventory Management:** Manages both **Hotel Rooms** (`STANDARD`, `DELUXE`, `SUITE`) and **Airport Parking Zones** (`ECONOMY_LOT`, `TERMINAL_GARAGE`) in an H2 (MySQL-compatible) relational database.
- **OOP Pricing Strategy Engine (`PricingStrategy`):**
  - `OccupancySurgeStrategy`: Applies a **+20%** surge when occupancy reaches **≥ 80%** and **+35%** when occupancy reaches **≥ 90%**.
  - `WeekendSurgeStrategy`: Applies a **+15%** surge for Friday and Saturday check-ins.
  - Rules stack cleanly and return the applied rule names in every price quote.
- **Overbooking Protection & Lifecycle:** Validates date ranges (`checkOut > checkIn`), prevents reservations exceeding remaining capacity (`HTTP 409 Conflict`), and supports booking lookup and cancellation (`CONFIRMED` → `CANCELLED`).
- **Web Portal (`HTML5 / CSS3 / Vanilla JS`):** Lets users select a room or parking zone, fetch a live dynamic price quote via `fetch()`, and submit a reservation with real-time confirmation or error feedback.

### 2. 3-Tier Automated Test Pyramid
| Layer | Tools | Scope | Test Classes |
| :--- | :--- | :--- | :--- |
| **Layer 1: Unit (~70%)** | JUnit 5, Mockito | Pricing strategies, Boundary Value Analysis (`70%`, `80%`, `90%`, `100%` occupancy), invalid dates/rates, overbooking guards | `DynamicPricingServiceTest` (8), `BookingServiceTest` (2) |
| **Layer 2: API + SQL DB (~20%)** | REST Assured, Spring `JdbcTemplate` | HTTP status codes (`200`, `201`, `409`), JSON payloads, and direct SQL assertions verifying database state | `BookingApiIntegrationTest` (3) |
| **Layer 3: UI / E2E (~10%)** | Selenium WebDriver 4, Page Object Model, Headless Chrome | Critical browser journeys (live quote + booking confirmation, overbooking UI error banner) using explicit `WebDriverWait` | `BookingFlowUiIT` (2) |

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/inventory` | List all seeded hotel rooms and airport parking zones |
| `GET` | `/api/pricing/quote?unitCode=...&checkIn=YYYY-MM-DD&checkOut=YYYY-MM-DD` | Calculate live dynamic nightly/total rate and applied pricing rules |
| `POST` | `/api/bookings` | Create a reservation (returns `201 Created` or `409 Conflict` if overbooked) |
| `GET` | `/api/bookings/{id}` | Retrieve booking details by ID |
| `DELETE` | `/api/bookings/{id}` | Cancel an existing booking (`status = CANCELLED`) |

---

## Project Structure
```text
revoptima-qa/
├── .github/workflows/ci.yml          # GitHub Actions CI pipeline
├── Jenkinsfile                       # Jenkins declarative CI pipeline
├── docs/
│   ├── test-plan.md                  # Test strategy & Requirement Traceability Matrix (RTM)
│   ├── test-cases.csv                # 11 manual/automated test cases (BVA & Equivalence Partitioning)
│   └── bug-report-sample.md          # Sample P1 concurrency/overbooking defect report
├── src/main/
│   ├── java/com/ideas/revoptima/
│   │   ├── config/                   # Database seed initializer
│   │   ├── controller/               # REST API controller
│   │   ├── dto/                      # Request/response DTOs
│   │   ├── exception/                # GlobalExceptionHandler & custom exceptions
│   │   ├── model/                    # JPA entities (InventoryUnit, Booking)
│   │   ├── repository/               # Spring Data JPA repositories
│   │   └── service/                  # BookingService & OOP DynamicPricingService
│   └── resources/
│       ├── application.properties    # H2 (MySQL mode) & server config
│       └── static/                   # HTML5/CSS3/JS booking portal
└── src/test/java/com/ideas/revoptima/
    ├── unit/                         # JUnit 5 + Mockito unit tests (*Test.java)
    ├── api/                          # REST Assured + SQL integration tests (*Test.java)
    └── ui/                           # Selenium POM & E2E tests (*IT.java)
```

---

## Tech Stack
- **Language & Backend:** Java 1.8, Spring Boot 2.7.18, Spring Data JPA, Hibernate, Bean Validation
- **Database:** H2 (MySQL compatibility mode)
- **Frontend:** HTML5, CSS3, JavaScript (Fetch API)
- **Testing:** JUnit 5, Mockito, REST Assured 5.3.0, Selenium WebDriver 4.9.1, WebDriverManager 5.9.2
- **Build, Coverage & CI/CD:** Maven, JaCoCo 0.8.11, GitHub Actions, Jenkins

---

## How to Run

### Prerequisites
- **JDK 8+**
- **Maven 3.8+**
- **Google Chrome** (for Selenium E2E tests via `mvn verify`)

### Commands
```bash
# 1. Run fast Unit + API/SQL Integration tests & generate JaCoCo coverage report
mvn test

# 2. Run the full suite including Selenium UI E2E tests (headless Chrome)
mvn verify

# 3. Start the web application locally (http://localhost:8080)
mvn spring-boot:run
```

---

## Test & Coverage Reports
After running `mvn verify`:
- **JaCoCo Code Coverage:** `target/site/jacoco/index.html`
- **Unit & API Test Reports:** `target/surefire-reports/`
- **Selenium UI E2E Reports:** `target/failsafe-reports/`
- **QA Documentation:** [Test Plan](docs/test-plan.md) | [Test Cases](docs/test-cases.csv) | [Sample Bug Report](docs/bug-report-sample.md)
