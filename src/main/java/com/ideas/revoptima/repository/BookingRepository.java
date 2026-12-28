package com.ideas.revoptima.repository;

import com.ideas.revoptima.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT COALESCE(SUM(b.unitsBooked), 0) FROM Booking b " +
           "WHERE b.unitCode = :unitCode " +
           "AND b.status = 'CONFIRMED' " +
           "AND b.checkInDate < :checkOutDate " +
           "AND b.checkOutDate > :checkInDate")
    int countBookedUnitsForRange(@Param("unitCode") String unitCode,
                                 @Param("checkInDate") LocalDate checkInDate,
                                 @Param("checkOutDate") LocalDate checkOutDate);
}
