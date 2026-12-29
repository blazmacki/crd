package com.example.CarRental.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RentalPeriodTests {

    private final Instant base = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void backToBackPeriodsDoNotOverlap() {
        var first = new RentalPeriod(base, base.plusSeconds(60));
        var second = new RentalPeriod(base.plusSeconds(60), base.plusSeconds(120));

        assertFalse(first.overlaps(second));
        assertFalse(second.overlaps(first));
    }

    @Test
    void periodsWithOneMinuteOverlapOverlap() {
        var first = new RentalPeriod(base, base.plusSeconds(120));
        var second = new RentalPeriod(base.plusSeconds(60), base.plusSeconds(180));

        assertTrue(first.overlaps(second));
        assertTrue(second.overlaps(first));
    }

    @Test
    void nestedPeriodOverlaps() {
        var outer = new RentalPeriod(base, base.plusSeconds(300));
        var inner = new RentalPeriod(base.plusSeconds(60), base.plusSeconds(120));

        assertTrue(outer.overlaps(inner));
        assertTrue(inner.overlaps(outer));
    }

    @Test
    void invalidDaysAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> RentalPeriod.ofDays(base, 0));
        assertThrows(IllegalArgumentException.class, () -> RentalPeriod.ofDays(base, -1));
    }

    @Test
    void periodMustHavePositiveDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> new RentalPeriod(base, base));
        assertThrows(IllegalArgumentException.class,
                () -> new RentalPeriod(base.plusSeconds(1), base));
    }
}
