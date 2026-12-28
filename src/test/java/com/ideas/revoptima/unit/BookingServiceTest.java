package com.ideas.revoptima.unit;

import com.ideas.revoptima.dto.BookingRequest;
import com.ideas.revoptima.exception.OverbookingException;
import com.ideas.revoptima.model.Booking;
import com.ideas.revoptima.model.BookingStatus;
import com.ideas.revoptima.model.InventoryUnit;
import com.ideas.revoptima.repository.BookingRepository;
import com.ideas.revoptima.repository.InventoryUnitRepository;
import com.ideas.revoptima.service.BookingService;
import com.ideas.revoptima.service.pricing.DynamicPricingService;
import com.ideas.revoptima.service.pricing.OccupancySurgeStrategy;
import com.ideas.revoptima.service.pricing.WeekendSurgeStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private InventoryUnitRepository inventoryUnitRepository;

    @Mock
    private BookingRepository bookingRepository;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        DynamicPricingService pricingService = new DynamicPricingService(
                Arrays.asList(new OccupancySurgeStrategy(), new WeekendSurgeStrategy()));
        bookingService = new BookingService(inventoryUnitRepository, bookingRepository, pricingService);
    }

    @Test
    @DisplayName("Creates confirmed booking when capacity is available")
    void createsBookingWhenCapacityAvailable() {
        InventoryUnit suite = new InventoryUnit("SUITE", "HOTEL_ROOM", "Executive Suite", new BigDecimal("300.00"), 3);
        when(inventoryUnitRepository.findByUnitCode("SUITE")).thenReturn(Optional.of(suite));
        when(bookingRepository.countBookedUnitsForRange(eq("SUITE"), any(), any())).thenReturn(1);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingRequest request = new BookingRequest();
        request.setUnitCode("SUITE");
        request.setGuestName("Alice Smith");
        request.setGuestEmail("alice@example.com");
        request.setCheckInDate(LocalDate.of(2026, 12, 28));
        request.setCheckOutDate(LocalDate.of(2026, 12, 30));
        request.setUnitsBooked(2);

        Booking saved = bookingService.createBooking(request);

        assertEquals(BookingStatus.CONFIRMED, saved.getStatus());
        assertEquals(new BigDecimal("1200.00"), saved.getTotalPrice());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    @DisplayName("Throws OverbookingException and does not save when requested units exceed capacity")
    void rejectsOverbooking() {
        InventoryUnit suite = new InventoryUnit("SUITE", "HOTEL_ROOM", "Executive Suite", new BigDecimal("300.00"), 3);
        when(inventoryUnitRepository.findByUnitCode("SUITE")).thenReturn(Optional.of(suite));
        when(bookingRepository.countBookedUnitsForRange(eq("SUITE"), any(), any())).thenReturn(2);

        BookingRequest request = new BookingRequest();
        request.setUnitCode("SUITE");
        request.setGuestName("Bob");
        request.setGuestEmail("bob@example.com");
        request.setCheckInDate(LocalDate.of(2026, 12, 28));
        request.setCheckOutDate(LocalDate.of(2026, 12, 30));
        request.setUnitsBooked(2);

        assertThrows(OverbookingException.class, () -> bookingService.createBooking(request));
        verify(bookingRepository, never()).save(any());
    }
}
