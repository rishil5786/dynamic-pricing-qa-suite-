# Sample Bug Report — Overbooking Race Condition

- **Bug ID:** BUG-104
- **Title:** Concurrent booking requests for last available room can bypass capacity check under READ_COMMITTED isolation
- **Severity:** High | **Priority:** P1
- **Environment:** Java 1.8, Spring Boot 2.7.18, H2/MySQL
- **Related Requirement:** REQ-04 (Prevent Overbooking)

## Steps to Reproduce
1. Seed `SUITE` with `totalCapacity = 1`.
2. Send two simultaneous `POST /api/bookings` requests for `SUITE` on `2026-12-28` to `2026-12-30` with `unitsBooked = 1`.

## Expected Result
- Request 1 succeeds with `201 Created`.
- Request 2 fails with `409 Conflict` (`Insufficient capacity`).

## Actual Result
- Under concurrent load without pessimistic row locking (`SELECT ... FOR UPDATE`), both transactions may read `alreadyBooked = 0` before either commits, resulting in 2 confirmed bookings for capacity 1.

## Recommended Corrective Action
- Add `@Lock(LockModeType.PESSIMISTIC_WRITE)` on `InventoryUnitRepository.findByUnitCode(...)` inside `BookingService.createBooking(...)` to serialize concurrent reservations per unit.
