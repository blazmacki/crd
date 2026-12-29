package com.example.CarRental.app;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.CarRental.domain.*;
import java.time.Instant;
import java.util.Collections;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ReservationIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer db = new PostgreSQLContainer("postgres:17");

    private static final Instant START = Instant.parse("2090-01-01T10:00:00Z");

    @Autowired ReservationService service;
    @Autowired ReservationRepository reservations;
    @Autowired MockMvc mvc;

    @BeforeEach
    void clean() {
        reservations.deleteAll();
    }

    @Test
    void onlyOneConcurrentRequestGetsTheLastVan() throws Exception {
        Callable<Boolean> attempt = () -> {
            try {
                service.reserve(CarType.VAN, START, 1);
                return true;
            } catch (NoCarAvailableException e) {
                return false;
            }
        };
        try (var executor = Executors.newFixedThreadPool(8)) {
            int successes = 0;
            for (var result : executor.invokeAll(Collections.nCopies(20, attempt))) {
                if (result.get()) successes++;
            }
            assertEquals(1, successes);
        }
    }

    @Test
    void typesAreLimitedIndependentlyAndCancellingFreesACar() {
        var van = service.reserve(CarType.VAN, START, 2);
        assertThrows(NoCarAvailableException.class,
                () -> service.reserve(CarType.VAN, START, 1));
        assertDoesNotThrow(() -> service.reserve(CarType.SUV, START, 1));

        assertTrue(service.cancel(van.id()));
        assertDoesNotThrow(() -> service.reserve(CarType.VAN, START, 1));
    }

    @Test
    void rejectsPastStart() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserve(CarType.SEDAN, Instant.EPOCH, 1));
    }

    @Test
    void apiReturnsCreatedThenConflictAndRejectsInvalidInput() throws Exception {
        var body = """
                {"type":"VAN","start":"2090-01-01T10:00:00Z","days":1}""";
        mvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("\"days\":1", "\"days\":0")))
                .andExpect(status().isBadRequest());
    }
}
