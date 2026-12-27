package com.example.booking;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private final BookingService service = new BookingService(new BookingRepository());

    @Test
    void createsConfirmedBooking() {
        var booking = service.create("  Ada  ");
        assertNotNull(booking.id());
        assertEquals("Ada", booking.customerName());
        assertEquals(Booking.Status.CONFIRMED, booking.status());
        assertEquals(booking, service.get(booking.id()));
    }

    @Test
    void rejectsBlankCustomer() {
        assertThrows(IllegalArgumentException.class, () -> service.create(" "));
    }

    @Test
    void rejectsNullCustomer() {
        var error = assertThrows(IllegalArgumentException.class, () -> service.create(null));
        assertEquals("Customer name is required", error.getMessage());
    }

    @Test
    void reportsMissingBooking() {
        assertThrows(BookingNotFoundException.class, () -> service.get(UUID.randomUUID()));
    }
}
