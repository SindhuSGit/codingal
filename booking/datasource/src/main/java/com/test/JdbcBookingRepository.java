package com.test;

import com.test.model.Booking;
import com.test.repository.BookingRepository;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface JdbcBookingRepository extends BookingRepository, CrudRepository<Booking, Long> {
    @Override
    @Query("""
        SELECT id FROM (
            SELECT id, RANK() OVER (ORDER BY COUNT(*) DESC) AS rnk
            FROM booking
            WHERE booking_date <= :date
            GROUP BY id
        ) ranked
        WHERE rnk = 1
        ORDER BY id
        """)
    List<Long> findMostBookedRoomIds(LocalDate date);

}
