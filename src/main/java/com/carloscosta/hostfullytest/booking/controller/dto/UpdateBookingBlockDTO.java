package com.carloscosta.hostfullytest.booking.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;

public record UpdateBookingBlockDTO(
        @NotNull
        @JsonProperty("start_date")
        ZonedDateTime startDate,
        @NotNull
        @JsonProperty("end_date")
        ZonedDateTime endDate
) {
}
