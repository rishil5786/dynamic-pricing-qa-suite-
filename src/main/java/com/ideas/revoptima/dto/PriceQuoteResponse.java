package com.ideas.revoptima.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PriceQuoteResponse {
    private final String unitCode;
    private final String unitName;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final long nights;
    private final int availableUnits;
    private final double occupancyPercentage;
    private final BigDecimal baseRate;
    private final BigDecimal dynamicNightlyRate;
    private final BigDecimal totalPrice;
    private final List<String> appliedRules;

    public PriceQuoteResponse(String unitCode, String unitName, LocalDate checkInDate, LocalDate checkOutDate,
                              long nights, int availableUnits, double occupancyPercentage,
                              BigDecimal baseRate, BigDecimal dynamicNightlyRate,
                              BigDecimal totalPrice, List<String> appliedRules) {
        this.unitCode = unitCode;
        this.unitName = unitName;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.nights = nights;
        this.availableUnits = availableUnits;
        this.occupancyPercentage = occupancyPercentage;
        this.baseRate = baseRate;
        this.dynamicNightlyRate = dynamicNightlyRate;
        this.totalPrice = totalPrice;
        this.appliedRules = appliedRules;
    }

    public String getUnitCode() { return unitCode; }
    public String getUnitName() { return unitName; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public long getNights() { return nights; }
    public int getAvailableUnits() { return availableUnits; }
    public double getOccupancyPercentage() { return occupancyPercentage; }
    public BigDecimal getBaseRate() { return baseRate; }
    public BigDecimal getDynamicNightlyRate() { return dynamicNightlyRate; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public List<String> getAppliedRules() { return appliedRules; }
}
