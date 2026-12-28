package com.ideas.revoptima.service;

import com.ideas.revoptima.dto.BookingRequest;
import com.ideas.revoptima.dto.PriceQuoteResponse;
import com.ideas.revoptima.exception.OverbookingException;
import com.ideas.revoptima.exception.ResourceNotFoundException;
import com.ideas.revoptima.model.Booking;
import com.ideas.revoptima.model.InventoryUnit;
import com.ideas.revoptima.repository.BookingRepository;
import com.ideas.revoptima.repository.InventoryUnitRepository;
import com.ideas.revoptima.service.pricing.DynamicPricingService;
import com.ideas.revoptima.service.pricing.DynamicPricingService.PricingCalculation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService {

    private final InventoryUnitRepository inventoryUnitRepository;
    private final BookingRepository bookingRepository;
    private final DynamicPricingService pricingService;

    public BookingService(InventoryUnitRepository inventoryUnitRepository,
                          BookingRepository bookingRepository,
                          DynamicPricingService pricingService) {
        this.inventoryUnitRepository = inventoryUnitRepository;
        this.bookingRepository = bookingRepository;
        this.pricingService = pricingService;
    }

    public List<InventoryUnit> listInventory() {
        return inventoryUnitRepository.findAll();
    }

    public PriceQuoteResponse getQuote(String unitCode, LocalDate checkInDate, LocalDate checkOutDate) {
        InventoryUnit unit = inventoryUnitRepository.findByUnitCode(unitCode)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory unit not found: " + unitCode));

        int booked = bookingRepository.countBookedUnitsForRange(unitCode, checkInDate, checkOutDate);
        int available = Math.max(0, unit.getTotalCapacity() - booked);

        PricingCalculation calc = pricingService.calculatePrice(
                unit.getBaseRate(), checkInDate, checkOutDate, booked, unit.getTotalCapacity());

        return new PriceQuoteResponse(
                unit.getUnitCode(),
                unit.getName(),
                checkInDate,
                checkOutDate,
                calc.getNights(),
                available,
                calc.getOccupancyPercentage(),
                unit.getBaseRate(),
                calc.getNightlyRate(),
                calc.getTotalPrice(),
                calc.getAppliedRules()
        );
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {
        InventoryUnit unit = inventoryUnitRepository.findByUnitCode(request.getUnitCode())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory unit not found: " + request.getUnitCode()));

        if (request.getCheckOutDate() == null || request.getCheckInDate() == null
                || !request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new IllegalArgumentException("checkOutDate must be after checkInDate");
        }

        int alreadyBooked = bookingRepository.countBookedUnitsForRange(
                request.getUnitCode(), request.getCheckInDate(), request.getCheckOutDate());
        int available = unit.getTotalCapacity() - alreadyBooked;

        if (request.getUnitsBooked() > available) {
            throw new OverbookingException(
                    "Insufficient capacity for " + request.getUnitCode() + ". Requested: "
                            + request.getUnitsBooked() + ", Available: " + Math.max(0, available));
        }

        PricingCalculation calc = pricingService.calculatePrice(
                unit.getBaseRate(), request.getCheckInDate(), request.getCheckOutDate(),
                alreadyBooked, unit.getTotalCapacity());

        BigDecimal totalForAllUnits = calc.getTotalPrice()
                .multiply(BigDecimal.valueOf(request.getUnitsBooked()));

        Booking booking = new Booking(
                unit.getUnitCode(),
                request.getGuestName(),
                request.getGuestEmail(),
                request.getCheckInDate(),
                request.getCheckOutDate(),
                request.getUnitsBooked(),
                calc.getNightlyRate(),
                totalForAllUnits
        );
        return bookingRepository.save(booking);
    }

    public Booking getBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }

    @Transactional
    public Booking cancelBooking(Long id) {
        Booking booking = getBooking(id);
        booking.cancel();
        return bookingRepository.save(booking);
    }
}
