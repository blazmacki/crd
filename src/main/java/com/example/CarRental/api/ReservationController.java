package com.example.CarRental.api;

import com.example.CarRental.app.ReservationService;
import com.example.CarRental.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
@AllArgsConstructor
public class ReservationController {
    record ReserveRequest(@NotNull CarType type, @NotNull Instant start,
                          @Positive @Max(365) int days) {}

    private final ReservationService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Reservation reserve(@Valid @RequestBody ReserveRequest request) {
        return service.reserve(request.type(), request.start(), request.days());
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> cancel(@PathVariable UUID id) {
        return service.cancel(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
