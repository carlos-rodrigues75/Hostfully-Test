package com.carloscosta.hostfullytest.booking.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;
import java.util.UUID;

public record CreateBookingBlockDTO(
        @NotNull
        @JsonProperty("property_id")
        UUID propertyId,
        @NotNull
        @JsonProperty("start_date")
        ZonedDateTime startDate,
        @NotNull
        @JsonProperty("end_date")
        ZonedDateTime endDate
) {
}
