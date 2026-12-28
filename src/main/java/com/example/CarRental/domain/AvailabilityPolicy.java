package com.example.CarRental.domain;

import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.TreeMap;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public final class AvailabilityPolicy {
    public static int peakUsage(List<RentalPeriod> booked, RentalPeriod window) {
        var changes = new TreeMap<Instant, Integer>();
        for (var period : booked) {
            if (!period.overlaps(window)) continue;
            // a return and a pickup at the same instant cancel each other out
            changes.merge(period.start(), 1, Integer::sum);
            changes.merge(period.end(), -1, Integer::sum);
        }
        int active = 0;
        int peak = 0;
        for (int change : changes.values()) {
            active += change;
            peak = Math.max(peak, active);
        }
        return peak;
    }
}
