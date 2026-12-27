package com.example.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    public record CreateBookingRequest(@NotBlank String customerName) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@Valid @RequestBody CreateBookingRequest request) {
        return service.create(request.customerName());
    }

    @PostMapping("/{id}/cancel")
    public Booking cancel(@PathVariable UUID id) {
        return service.cancel(id);
    }

    @GetMapping("/{id}")
    public Booking get(@PathVariable UUID id) {
        return service.get(id);
    }
}
