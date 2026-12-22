package com.test.controller;

import com.test.model.Booking;
import com.test.repository.BookingRepository;
import com.test.utility.CSVReader;
import io.micronaut.http.HttpStatus;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingControllerTest {

    private static final LocalDate BOOKING_DATE = LocalDate.of(2026, 1, 15);

    @Test
    void createBookingReturnsCreatedResponseWithPersistedBookings() {
        List<Booking> csvBookings = List.of(new Booking(null, "CSV booking", BOOKING_DATE));
        List<Booking> persistedBookings = List.of(new Booking(1L, "CSV booking", BOOKING_DATE));
        StubCSVReader csvReader = new StubCSVReader(csvBookings, null);
        FakeBookingRepository repository = new FakeBookingRepository();
        repository.savedBookings = persistedBookings;
        BookingController controller = new BookingController(repository, csvReader);

        var response = controller.createBooking(new Booking(null, "request", BOOKING_DATE));

        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertEquals(persistedBookings, response.getBody().orElseThrow());
        assertEquals(csvBookings, repository.bookingsToSave);
        assertEquals(1, csvReader.readCalls);
    }

    @Test
    void createBookingWrapsCsvReadFailure() {
        IOException ioException = new IOException("CSV unavailable");
        FakeBookingRepository repository = new FakeBookingRepository();
        BookingController controller = new BookingController(repository, new StubCSVReader(null, ioException));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controller.createBooking(new Booking(null, "request", BOOKING_DATE)));

        assertSame(ioException, exception.getCause());
        assertEquals(0, repository.saveCalls);
    }

    @Test
    void createBookingPropagatesRepositoryFailure() {
        IllegalStateException failure = new IllegalStateException("Database unavailable");
        FakeBookingRepository repository = new FakeBookingRepository();
        repository.saveFailure = failure;
        BookingController controller = new BookingController(repository,
                new StubCSVReader(List.of(new Booking(null, "CSV booking", BOOKING_DATE)), null));

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> controller.createBooking(new Booking(null, "request", BOOKING_DATE)));

        assertSame(failure, exception);
        assertEquals(1, repository.saveCalls);
    }

    @Test
    void getTopBookedRoomsReturnsRepositoryResultsForToday() {
        FakeBookingRepository repository = new FakeBookingRepository();
        repository.topBookedRoomIds = List.of(10L, 20L);
        BookingController controller = new BookingController(repository, new StubCSVReader(List.of(), null));
        LocalDate today = LocalDate.now();

        List<Long> roomIds = controller.getTopBookedRooms();

        assertEquals(List.of(10L, 20L), roomIds);
        assertEquals(today, repository.queryDate);
    }

    @Test
    void getTopBookedRoomsReturnsEmptyListWhenRepositoryHasNoResults() {
        FakeBookingRepository repository = new FakeBookingRepository();
        repository.topBookedRoomIds = List.of();
        BookingController controller = new BookingController(repository, new StubCSVReader(List.of(), null));

        assertEquals(List.of(), controller.getTopBookedRooms());
    }

    @Test
    void getTopBookedRoomsPropagatesRepositoryFailure() {
        IllegalStateException failure = new IllegalStateException("Database unavailable");
        FakeBookingRepository repository = new FakeBookingRepository();
        repository.queryFailure = failure;
        BookingController controller = new BookingController(repository, new StubCSVReader(List.of(), null));

        IllegalStateException exception = assertThrows(IllegalStateException.class, controller::getTopBookedRooms);

        assertSame(failure, exception);
    }

    private static final class StubCSVReader extends CSVReader {
        private final List<Booking> bookings;
        private final IOException failure;
        private int readCalls;

        private StubCSVReader(List<Booking> bookings, IOException failure) {
            this.bookings = bookings;
            this.failure = failure;
        }

        @Override
        public List<Booking> read() throws IOException {
            readCalls++;
            if (failure != null) {
                throw failure;
            }
            return bookings;
        }
    }

    private static final class FakeBookingRepository implements BookingRepository {
        private List<Booking> bookingsToSave;
        private List<Booking> savedBookings = List.of();
        private List<Long> topBookedRoomIds = List.of();
        private LocalDate queryDate;
        private RuntimeException saveFailure;
        private RuntimeException queryFailure;
        private int saveCalls;

        @Override
        public List<Long> findMostBookedRoomIds(LocalDate fromDate) {
            queryDate = fromDate;
            if (queryFailure != null) {
                throw queryFailure;
            }
            return topBookedRoomIds;
        }

        @Override
        public List<Booking> saveAll(List<Booking> bookings) {
            saveCalls++;
            bookingsToSave = bookings;
            if (saveFailure != null) {
                throw saveFailure;
            }
            return savedBookings;
        }
    }
}