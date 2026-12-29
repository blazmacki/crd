package com.example.CarRental.app;


import com.example.CarRental.domain.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;


@Service
@AllArgsConstructor
public class ReservationService {
    private final InventoryRepository inventories;
    private final ReservationRepository reservations;
    private final Clock clock;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reservation reserve(CarType type, Instant start, int days) {
        // PostgreSQL stores microseconds
        var period = RentalPeriod.ofDays(start.truncatedTo(ChronoUnit.MICROS), days);
        if (start.isBefore(clock.instant())) {
            throw new IllegalArgumentException("start is in the past");
        }
        // Row lock held until commit: bookings of one type run one at a time
        var inventory = inventories.lockByType(type);
        var bookedPeriods = reservations.findOverlapping(type, period.start(), period.end()).stream()
                .map(r -> r.toDomain().period())
                .toList();
        if (AvailabilityPolicy.peakUsage(bookedPeriods, period) >= inventory.getCapacity()) {
            throw new NoCarAvailableException(type, period);
        }
        return reservations.save(ReservationEntity.of(type, period)).toDomain();
    }

    @Transactional
    public boolean cancel(UUID id) {
        var found = reservations.findById(id);
        found.ifPresent(reservations::delete);
        return found.isPresent();
    }
}
