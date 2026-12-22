package com.test.controller;

import com.test.model.Booking;
import com.test.repository.BookingRepository;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Replaces;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MicronautTest
@Property(name = "flyway.datasources.default.enabled", value = "false")
@Property(name = "datasources.default.enabled", value = "false")
class BookingControllerHttpTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void getTopBookedRoomsReturnsSuccessWithApiKey() {
        HttpRequest<?> request = HttpRequest.GET("/bookings").header("X-API-Key", "12345");

        var response = client.toBlocking().exchange(request, String.class);

        assertEquals(HttpStatus.OK, response.getStatus());
    }

    @Test
    void getTopBookedRoomsRequiresAuthentication() {
        HttpClientResponseException exception = assertThrows(HttpClientResponseException.class,
                () -> client.toBlocking().exchange(HttpRequest.GET("/bookings"), String.class));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }

    @Test
    void createBookingReturnsCreatedForValidBooking() {
        Booking booking = new Booking(null, "valid", LocalDate.of(2026, 1, 15));
        HttpRequest<Booking> request = HttpRequest.POST("/bookings/booking", booking)
                .header("X-API-Key", "12345");

        var response = client.toBlocking().exchange(request, String.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
    }

    @Test
    void createBookingRejectsNullOrBlankName() {
        for (String name : new String[]{null, "", " "}) {
            Booking invalidBooking = new Booking(null, name, LocalDate.of(2026, 1, 15));
            HttpRequest<Booking> request = HttpRequest.POST("/bookings/booking", invalidBooking)
                    .header("X-API-Key", "12345");

            HttpClientResponseException exception = assertThrows(HttpClientResponseException.class,
                    () -> client.toBlocking().exchange(request, String.class));

            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        }
    }

    @Factory
    static class TestRepositoryFactory {
        @Singleton
        @Replaces(BookingRepository.class)
        BookingRepository bookingRepository() {
            return new BookingRepository() {
                @Override
                public List<Long> findMostBookedRoomIds(LocalDate fromDate) {
                    return List.of();
                }

                @Override
                public List<Booking> saveAll(List<Booking> bookings) {
                    return bookings;
                }
            };
        }
    }
}