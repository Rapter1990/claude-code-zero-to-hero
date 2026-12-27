package com.example.booking;

import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class BookingRepository {
    private final ConcurrentMap<UUID, Booking> bookings = new ConcurrentHashMap<>();

    public Optional<Booking> findById(UUID id) {
        return Optional.ofNullable(bookings.get(id));
    }

    public Booking update(UUID id, java.util.function.UnaryOperator<Booking> transition) {
        return bookings.compute(id, (key, current) -> {
            if (current == null) {
                throw new BookingNotFoundException(id);
            }
            return transition.apply(current);
        });
    }

    public Booking save(Booking booking) {
        bookings.put(booking.id(), booking);
        return booking;
    }
}
