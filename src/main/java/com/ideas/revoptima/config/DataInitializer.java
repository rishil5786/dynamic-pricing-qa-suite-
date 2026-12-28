package com.ideas.revoptima.config;

import com.ideas.revoptima.model.InventoryUnit;
import com.ideas.revoptima.repository.InventoryUnitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedInventory(InventoryUnitRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(Arrays.asList(
                        new InventoryUnit("STANDARD", "HOTEL_ROOM", "Standard King Room", new BigDecimal("120.00"), 10),
                        new InventoryUnit("DELUXE", "HOTEL_ROOM", "Deluxe Ocean View", new BigDecimal("180.00"), 5),
                        new InventoryUnit("SUITE", "HOTEL_ROOM", "Executive Suite", new BigDecimal("300.00"), 3),
                        new InventoryUnit("ECONOMY_LOT", "PARKING_ZONE", "Airport Economy Lot", new BigDecimal("18.00"), 20),
                        new InventoryUnit("TERMINAL_GARAGE", "PARKING_ZONE", "Terminal Express Garage", new BigDecimal("35.00"), 8)
                ));
            }
        };
    }
}
