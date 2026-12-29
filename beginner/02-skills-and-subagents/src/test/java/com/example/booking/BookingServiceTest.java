package com.example.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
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
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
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
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void concurrentCancellationsReturnSameCancelledInstance() throws Exception {
        var original = service.create("Ada");
        int threads = 16;
        var start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(threads)) {
            var futures = IntStream.range(0, threads)
                    .mapToObj(i -> executor.submit(() -> {
                        start.await();
                        return service.cancel(original.id());
                    }))
                    .toList();
            start.countDown();

            var stored = futures.getFirst().get(5, TimeUnit.SECONDS);
            assertEquals(Booking.Status.CANCELLED, stored.status());
            for (var future : futures) {
                assertSame(stored, future.get(5, TimeUnit.SECONDS));
            }
            assertSame(stored, service.get(original.id()));
        }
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
