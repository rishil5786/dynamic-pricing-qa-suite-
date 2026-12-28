package com.ideas.revoptima.repository;

import com.ideas.revoptima.model.InventoryUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryUnitRepository extends JpaRepository<InventoryUnit, Long> {
    Optional<InventoryUnit> findByUnitCode(String unitCode);
}
