package com.test.controller;

import com.test.model.Booking;
import com.test.repository.BookingRepository;
import com.test.utility.CSVReader;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import jakarta.validation.Valid;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;

@Controller("/bookings")
@Secured(SecurityRule.IS_AUTHENTICATED)
public class BookingController {
    private static final Logger LOG = LoggerFactory.getLogger(BookingController.class);
    private final BookingRepository bookingRepository;
    private final CSVReader csvReader;

    BookingController(BookingRepository bookingRepository, CSVReader csvReader) {
        this.bookingRepository = bookingRepository;
        this.csvReader = csvReader;
    }

    @Post("/booking")
    HttpResponse<List<Booking>> createBooking(@Body @Valid Booking booking) {
        try {
            List<Booking> bookings = csvReader.read();
             return HttpResponse.created(bookingRepository.saveAll(bookings));


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

//        LOG.info("Calling Retrieve Booking info");
//        try {
//            return HttpResponse.created(bookingRepository.saveAll(Collections.singletonList(booking)));
//        } catch (Exception e) {
//            LOG.error("Exception occurred {}", e.getMessage());
//        }
      // return HttpResponse.created(Collections.emptyList());
    }

    @Get()
    List<Long> getTopBookedRooms() {
        return bookingRepository.findMostBookedRoomIds(LocalDate.now());
    }
}
