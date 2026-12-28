package com.ideas.revoptima.service.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PricingStrategy {
    /**
     * Returns the multiplier to apply (e.g., 1.20 for +20% surge, 1.00 for no change).
     */
    BigDecimal multiplier(LocalDate checkInDate, double occupancyRate);

    String ruleName();
}
