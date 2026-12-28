package com.ideas.revoptima.dto;

import javax.validation.constraints.*;
import java.time.LocalDate;

public class BookingRequest {

    @NotBlank(message = "unitCode is required")
    private String unitCode;

    @NotBlank(message = "guestName is required")
    private String guestName;

    @NotBlank(message = "guestEmail is required")
    @Email(message = "guestEmail must be valid")
    private String guestEmail;

    @NotNull(message = "checkInDate is required")
    private LocalDate checkInDate;

    @NotNull(message = "checkOutDate is required")
    private LocalDate checkOutDate;

    @Min(value = 1, message = "unitsBooked must be at least 1")
    private int unitsBooked = 1;

    public String getUnitCode() { return unitCode; }
    public void setUnitCode(String unitCode) { this.unitCode = unitCode; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public int getUnitsBooked() { return unitsBooked; }
    public void setUnitsBooked(int unitsBooked) { this.unitsBooked = unitsBooked; }
}
