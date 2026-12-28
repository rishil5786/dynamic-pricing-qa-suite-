# RevOptima QA — Test Plan

## 1. Objective
Verify the functional correctness, dynamic pricing accuracy, database integrity, and end-to-end user experience of the **RevOptima** hotel & airport car park dynamic pricing and reservation system.

## 2. Test Strategy (The Testing Pyramid)
Following IDeaS engineering best practices (*"Achieving the Right Testing Pyramid"*):
- **Unit Tests (~70%):** JUnit 5 + Mockito (`*Test.java`) covering OOP pricing strategies, boundary thresholds (80%, 90% occupancy), date validation, and overbooking guards.
- **API & DB Integration Tests (~20%):** REST Assured + `JdbcTemplate` (`BookingApiIntegrationTest.java`) verifying REST contracts (`200`, `201`, `400`, `409`) and SQL persistence.
- **UI / E2E Tests (~10%):** Selenium WebDriver (`*IT.java`) using Page Object Model for critical browser workflows.

## 3. Requirement Traceability Matrix (Summary)
| Req ID | Requirement | Test Layer | Automated Test |
| :--- | :--- | :--- | :--- |
| REQ-01 | Base rate applies below 80% occupancy on weekdays | Unit | `DynamicPricingServiceTest` |
| REQ-02 | +20% surge at >=80% occupancy, +35% at >=90% | Unit | `DynamicPricingServiceTest` |
| REQ-03 | +15% weekend surge on Friday/Saturday check-in | Unit | `DynamicPricingServiceTest` |
| REQ-04 | Prevent overbooking and return HTTP 409 Conflict | Unit + API | `BookingServiceTest`, `BookingApiIntegrationTest` |
| REQ-05 | Persist confirmed bookings & cancellations in SQL | API + DB | `BookingApiIntegrationTest` |
| REQ-06 | End-to-end quote & booking flow in browser | UI (Selenium) | `BookingFlowUiIT` |
