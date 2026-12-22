package com.test.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.micronaut.data.annotation.GeneratedValue;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Serdeable
@MappedEntity("booking")
@JsonPropertyOrder({"id", "name", "booking_date"})
public record Booking(@Id @GeneratedValue @Nullable Long id,
                      @NotBlank String name, LocalDate booking_date) {
}