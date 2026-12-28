package com.example.CarRental.app;

import com.example.CarRental.domain.CarType;
import com.example.CarRental.domain.RentalPeriod;
import com.example.CarRental.domain.Reservation;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
public class ReservationEntity {
    @Id
    private UUID id;
    @Enumerated(EnumType.STRING)

    private CarType carType;

    private Instant startAt;

    private Instant endAt;


    static ReservationEntity of(CarType type, RentalPeriod period) {
        var entity = new ReservationEntity();
        entity.id = UUID.randomUUID();
        entity.carType = type;
        entity.startAt = period.start();
        entity.endAt = period.end();
        return entity;
    }

    Reservation toDomain() {
        return new Reservation(id, carType, new RentalPeriod(startAt, endAt));
    }
}
