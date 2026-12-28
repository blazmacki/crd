package com.example.CarRental.domain;

public class NoCarAvailableException extends RuntimeException {
    public NoCarAvailableException(CarType type, RentalPeriod period) {
        super("No " + type + " available from " + period.start() + " to " + period.end());
    }
}
