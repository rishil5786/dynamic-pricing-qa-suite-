package com.ideas.revoptima.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookingApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        jdbcTemplate.execute("DELETE FROM bookings");
    }

    @Test
    @DisplayName("GET /api/inventory returns seeded hotel rooms and parking zones")
    void listInventoryReturnsSeededUnits() {
        given()
            .when()
                .get("/api/inventory")
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(5))
                .body("unitCode", hasItems("STANDARD", "DELUXE", "SUITE", "ECONOMY_LOT", "TERMINAL_GARAGE"));
    }

    @Test
    @DisplayName("POST /api/bookings persists booking in SQL DB and DELETE cancels it")
    void createAndCancelBookingVerifiesSqlState() {
        String payload = "{"
                + "\"unitCode\":\"DELUXE\","
                + "\"guestName\":\"Rishi Test\","
                + "\"guestEmail\":\"rishi@example.com\","
                + "\"checkInDate\":\"2026-12-28\","
                + "\"checkOutDate\":\"2026-12-30\","
                + "\"unitsBooked\":2"
                + "}";

        Integer bookingId = given()
                .contentType(ContentType.JSON)
                .body(payload)
            .when()
                .post("/api/bookings")
            .then()
                .statusCode(201)
                .body("status", equalTo("CONFIRMED"))
                .body("unitCode", equalTo("DELUXE"))
                .extract()
                .path("id");

        // Direct SQL assertion on database state
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM bookings WHERE id = ? AND status = 'CONFIRMED'",
                Integer.class, bookingId);
        assertEquals(1, count);

        // Cancel booking via DELETE and verify SQL status update
        given()
            .when()
                .delete("/api/bookings/" + bookingId)
            .then()
                .statusCode(200)
                .body("status", equalTo("CANCELLED"));

        String statusInDb = jdbcTemplate.queryForObject(
                "SELECT status FROM bookings WHERE id = ?", String.class, bookingId);
        assertEquals("CANCELLED", statusInDb);
    }

    @Test
    @DisplayName("POST /api/bookings returns 409 Conflict on overbooking and writes nothing to SQL DB")
    void overbookingReturns409AndDoesNotPersist() {
        // SUITE has totalCapacity = 3
        String payload = "{"
                + "\"unitCode\":\"SUITE\","
                + "\"guestName\":\"Overbook Tester\","
                + "\"guestEmail\":\"qa@example.com\","
                + "\"checkInDate\":\"2026-12-28\","
                + "\"checkOutDate\":\"2026-12-29\","
                + "\"unitsBooked\":4"
                + "}";

        given()
                .contentType(ContentType.JSON)
                .body(payload)
            .when()
                .post("/api/bookings")
            .then()
                .statusCode(409)
                .body("error", containsString("Insufficient capacity"));

        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bookings", Integer.class);
        assertEquals(0, count);
    }
}
