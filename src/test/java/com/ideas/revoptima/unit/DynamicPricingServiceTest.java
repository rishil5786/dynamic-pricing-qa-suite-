package com.ideas.revoptima.unit;

import com.ideas.revoptima.service.pricing.DynamicPricingService;
import com.ideas.revoptima.service.pricing.DynamicPricingService.PricingCalculation;
import com.ideas.revoptima.service.pricing.OccupancySurgeStrategy;
import com.ideas.revoptima.service.pricing.WeekendSurgeStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class DynamicPricingServiceTest {

    private DynamicPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new DynamicPricingService(
                Arrays.asList(new OccupancySurgeStrategy(), new WeekendSurgeStrategy()));
    }

    @Test
    @DisplayName("Weekday + low occupancy applies base rate with no surge rules")
    void weekdayLowOccupancyUsesBaseRate() {
        // 2026-12-28 is a Monday
        LocalDate checkIn = LocalDate.of(2026, 12, 28);
        LocalDate checkOut = LocalDate.of(2026, 12, 30);

        PricingCalculation calc = pricingService.calculatePrice(
                new BigDecimal("100.00"), checkIn, checkOut, 2, 10);

        assertEquals(new BigDecimal("100.00"), calc.getNightlyRate());
        assertEquals(new BigDecimal("200.00"), calc.getTotalPrice());
        assertEquals(2L, calc.getNights());
        assertTrue(calc.getAppliedRules().isEmpty());
    }

    @ParameterizedTest(name = "booked={0}/{1} -> expectedNightly={2}")
    @CsvSource({
            "7, 10, 100.00",   // 70% (< 80% boundary) -> no surge
            "8, 10, 120.00",   // 80% (exact boundary) -> +20%
            "9, 10, 135.00",   // 90% (exact boundary) -> +35%
            "10, 10, 135.00"   // 100% -> +35%
    })
    @DisplayName("Boundary Value Analysis for Occupancy Surge thresholds (80% and 90%)")
    void occupancyBoundaryThresholds(int booked, int capacity, String expectedNightly) {
        LocalDate monday = LocalDate.of(2026, 12, 28);
        LocalDate tuesday = LocalDate.of(2026, 12, 29);

        PricingCalculation calc = pricingService.calculatePrice(
                new BigDecimal("100.00"), monday, tuesday, booked, capacity);

        assertEquals(new BigDecimal(expectedNightly), calc.getNightlyRate());
    }

    @Test
    @DisplayName("Weekend check-in (Friday) + 80% occupancy stacks +20% and +15% surges")
    void weekendAndHighOccupancyStackCorrectly() {
        // 2027-01-01 is a Friday
        LocalDate friday = LocalDate.of(2027, 1, 1);
        LocalDate sunday = LocalDate.of(2027, 1, 3);

        PricingCalculation calc = pricingService.calculatePrice(
                new BigDecimal("100.00"), friday, sunday, 8, 10);

        // 100 * 1.20 * 1.15 = 138.00 per night; 2 nights = 276.00
        assertEquals(new BigDecimal("138.00"), calc.getNightlyRate());
        assertEquals(new BigDecimal("276.00"), calc.getTotalPrice());
        assertTrue(calc.getAppliedRules().contains("HIGH_OCCUPANCY_SURGE"));
        assertTrue(calc.getAppliedRules().contains("WEEKEND_SURGE"));
    }

    @Test
    @DisplayName("Rejects check-out date equal to or before check-in date")
    void rejectsInvalidDateRange() {
        LocalDate date = LocalDate.of(2026, 12, 28);
        assertThrows(IllegalArgumentException.class, () ->
                pricingService.calculatePrice(new BigDecimal("100.00"), date, date, 0, 10));
    }

    @Test
    @DisplayName("Rejects zero or negative base rate")
    void rejectsNonPositiveBaseRate() {
        LocalDate checkIn = LocalDate.of(2026, 12, 28);
        LocalDate checkOut = LocalDate.of(2026, 12, 29);
        assertThrows(IllegalArgumentException.class, () ->
                pricingService.calculatePrice(BigDecimal.ZERO, checkIn, checkOut, 0, 10));
    }
}
