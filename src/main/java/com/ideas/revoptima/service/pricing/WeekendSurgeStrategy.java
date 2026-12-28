package com.ideas.revoptima.service.pricing;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Component
public class WeekendSurgeStrategy implements PricingStrategy {

    @Override
    public BigDecimal multiplier(LocalDate checkInDate, double occupancyRate) {
        DayOfWeek day = checkInDate.getDayOfWeek();
        if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY) {
            return new BigDecimal("1.15");
        }
        return BigDecimal.ONE;
    }

    @Override
    public String ruleName() {
        return "WEEKEND_SURGE";
    }
}
