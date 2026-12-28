package com.example.CarRental.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record RentalPeriod(Instant start, Instant end) {
    public RentalPeriod {
        Objects.requireNonNull(start);
        Objects.requireNonNull(end);
        if (!end.isAfter(start)) throw new IllegalArgumentException("end must be after start");
    }

    public static RentalPeriod ofDays(Instant start, int days) {
        return new RentalPeriod(start, start.plus(Duration.ofDays(days)));
    }

    public boolean overlaps(RentalPeriod other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}
