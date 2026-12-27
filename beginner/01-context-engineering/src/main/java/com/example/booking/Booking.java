package com.example.booking;

import java.util.UUID;

public record Booking(UUID id, String customerName, Status status) {
    public enum Status { CONFIRMED, CANCELLED }
}
