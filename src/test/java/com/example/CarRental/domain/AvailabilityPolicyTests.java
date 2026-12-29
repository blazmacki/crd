package com.example.CarRental.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AvailabilityPolicyTests {
    private static RentalPeriod days(int from, int to) {
        var base = Instant.parse("2030-01-01T10:00:00Z");
        return new RentalPeriod(base.plusSeconds(from * 86_400L), base.plusSeconds(to * 86_400L));
    }

    private static int peak(RentalPeriod window, RentalPeriod... booked) {
        return AvailabilityPolicy.peakUsage(List.of(booked), window);
    }

    @Test
    void noBookingsMeansNoUsage() {
        assertEquals(0, peak(days(0, 1)));
    }

    @Test
    void backToBackBookingsUseOneCar() {
        assertEquals(1, peak(days(0, 2), days(0, 1), days(1, 2)));
    }

    @Test
    void nestedBookingsUseTwoCars() {
        assertEquals(2, peak(days(0, 5), days(0, 5), days(1, 2)));
    }

    @Test
    void adjacentBookingDoesNotOverlap() {
        assertEquals(0, peak(days(1, 2), days(0, 1), days(2, 3)));
    }

    @Test
    void oneSecondOverlapCounts() {
        var window = days(1, 2);
        var early = new RentalPeriod(days(0, 1).start(), window.start().plusSeconds(1));
        assertEquals(1, peak(window, early));
    }

    @Test
    void rejectsZeroAndNegativeDays() {
        var start = days(0, 1).start();
        assertThrows(IllegalArgumentException.class, () -> RentalPeriod.ofDays(start, 0));
        assertThrows(IllegalArgumentException.class, () -> RentalPeriod.ofDays(start, -1));
    }
}
