package com.test.utility;

import com.test.model.Booking;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CSVReaderTest {

    @Test
    void readsBookingsFromClasspathResource() throws Exception {
        List<Booking> bookings = new CSVReader().read();

        assertEquals(5, bookings.size());
    }
}