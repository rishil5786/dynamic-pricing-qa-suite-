package com.ideas.revoptima.service.pricing;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class DynamicPricingService {

    private final List<PricingStrategy> strategies;

    public DynamicPricingService(List<PricingStrategy> strategies) {
        this.strategies = strategies;
    }

    public PricingCalculation calculatePrice(BigDecimal baseRate, LocalDate checkInDate, LocalDate checkOutDate,
                                             int bookedUnits, int totalCapacity) {
        if (baseRate == null || baseRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base rate must be greater than zero");
        }
        if (checkInDate == null || checkOutDate == null || !checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException("checkOutDate must be after checkInDate");
        }
        if (totalCapacity <= 0) {
            throw new IllegalArgumentException("totalCapacity must be positive");
        }

        double occupancyRate = Math.min(1.0, Math.max(0.0, (double) bookedUnits / totalCapacity));
        BigDecimal nightlyRate = baseRate;
        List<String> appliedRules = new ArrayList<>();

        for (PricingStrategy strategy : strategies) {
            BigDecimal factor = strategy.multiplier(checkInDate, occupancyRate);
            if (factor.compareTo(BigDecimal.ONE) > 0) {
                nightlyRate = nightlyRate.multiply(factor);
                appliedRules.add(strategy.ruleName());
            }
        }

        nightlyRate = nightlyRate.setScale(2, RoundingMode.HALF_UP);
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        BigDecimal totalPrice = nightlyRate.multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);

        return new PricingCalculation(nightlyRate, totalPrice, nights, occupancyRate * 100.0, appliedRules);
    }

    public static class PricingCalculation {
        private final BigDecimal nightlyRate;
        private final BigDecimal totalPrice;
        private final long nights;
        private final double occupancyPercentage;
        private final List<String> appliedRules;

        public PricingCalculation(BigDecimal nightlyRate, BigDecimal totalPrice, long nights,
                                  double occupancyPercentage, List<String> appliedRules) {
            this.nightlyRate = nightlyRate;
            this.totalPrice = totalPrice;
            this.nights = nights;
            this.occupancyPercentage = occupancyPercentage;
            this.appliedRules = appliedRules;
        }

        public BigDecimal getNightlyRate() { return nightlyRate; }
        public BigDecimal getTotalPrice() { return totalPrice; }
        public long getNights() { return nights; }
        public double getOccupancyPercentage() { return occupancyPercentage; }
        public List<String> getAppliedRules() { return appliedRules; }
    }
}
