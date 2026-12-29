package com.example.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class BookingRepositoryTest {
    private final BookingRepository repository = new BookingRepository();

    @Test
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void secondUpdateOfSameBookingWaitsForFirst() throws Exception {
        var original = repository.save(
                new Booking(UUID.randomUUID(), "Ada", Booking.Status.CONFIRMED));
        var cancelled = new Booking(original.id(), "Ada", Booking.Status.CANCELLED);
        var firstEntered = new CountDownLatch(1);
        var releaseFirst = new CountDownLatch(1);
        var secondEntered = new CountDownLatch(1);
        var seenBySecond = new AtomicReference<Booking>();

        try (var executor = Executors.newFixedThreadPool(2)) {
            try {
                executor.submit(() -> repository.update(original.id(), current -> {
                    firstEntered.countDown();
                    await(releaseFirst);
                    return cancelled;
                }));
                assertTrue(firstEntered.await(5, TimeUnit.SECONDS));

                var second = executor.submit(() -> repository.update(original.id(), current -> {
                    seenBySecond.set(current);
                    secondEntered.countDown();
                    return current;
                }));
                assertFalse(secondEntered.await(500, TimeUnit.MILLISECONDS),
                        "second transition ran while the first was still in progress");

                releaseFirst.countDown();
                second.get(5, TimeUnit.SECONDS);
                assertSame(cancelled, seenBySecond.get());
            } finally {
                releaseFirst.countDown();
            }
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
