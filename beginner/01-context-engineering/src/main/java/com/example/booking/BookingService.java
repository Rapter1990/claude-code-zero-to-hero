package com.example.booking;

import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository repository;

    public BookingService(BookingRepository repository) {
        this.repository = repository;
    }

    public Booking create(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        return repository.save(new Booking(UUID.randomUUID(),
                customerName.strip(), Booking.Status.CONFIRMED));
    }

    public Booking get(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
    }
}
