package com.ideas.revoptima.service.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class OccupancySurgeStrategy implements PricingStrategy {

    @Override
    public BigDecimal multiplier(LocalDate checkInDate, double occupancyRate) {
        if (occupancyRate >= 0.90) {
            return new BigDecimal("1.35");
        }
        if (occupancyRate >= 0.80) {
            return new BigDecimal("1.20");
        }
        return BigDecimal.ONE;
    }

    @Override
    public String ruleName() {
        return "HIGH_OCCUPANCY_SURGE";
    }
}
