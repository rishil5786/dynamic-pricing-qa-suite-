package com.ideas.revoptima.model;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "inventory_units")
public class InventoryUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String unitCode;

    @Column(nullable = false)
    private String category; // HOTEL_ROOM or PARKING_ZONE

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseRate;

    @Column(nullable = false)
    private int totalCapacity;

    protected InventoryUnit() {
    }

    public InventoryUnit(String unitCode, String category, String name, BigDecimal baseRate, int totalCapacity) {
        this.unitCode = unitCode;
        this.category = category;
        this.name = name;
        this.baseRate = baseRate;
        this.totalCapacity = totalCapacity;
    }

    public Long getId() {
        return id;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }
}
