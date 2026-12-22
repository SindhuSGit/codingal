package com.test.repository;

import com.test.model.Booking;
import jakarta.inject.Singleton;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository {
    List<Long> findMostBookedRoomIds(LocalDate fromDate);
    List<Booking> saveAll(List<Booking> bookings);

}
