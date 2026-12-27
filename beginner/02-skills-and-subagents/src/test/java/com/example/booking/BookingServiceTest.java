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
    void cancelsAndPersistsBooking() {
        var original = service.create("Ada");
        var cancelled = service.cancel(original.id());
        assertEquals(original.id(), cancelled.id());
        assertEquals(original.customerName(), cancelled.customerName());
        assertEquals(Booking.Status.CANCELLED, cancelled.status());
        assertEquals(cancelled, service.get(original.id()));
    }

    @Test
    void cancellationIsIdempotent() {
        var original = service.create("Ada");
        assertEquals(service.cancel(original.id()), service.cancel(original.id()));
    }

    @Test
    void cannotCancelMissingBooking() {
        assertThrows(BookingNotFoundException.class, () -> service.cancel(UUID.randomUUID()));
    }

    @Test
    void reportsMissingBooking() {
        assertThrows(BookingNotFoundException.class, () -> service.get(UUID.randomUUID()));
    }
}
