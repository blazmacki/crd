package com.example.CarRental.domain;

import java.util.UUID;

public record Reservation(UUID id, CarType type, RentalPeriod period) {}

