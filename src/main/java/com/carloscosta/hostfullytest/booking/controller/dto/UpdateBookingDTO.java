package com.carloscosta.hostfullytest.booking.controller.dto;

import com.carloscosta.hostfullytest.booking.domain.GuestDetails;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;

public record UpdateBookingDTO(
    @NotNull
    @JsonProperty("new_start_date")
    ZonedDateTime newStartDate,
    @NotNull
    @JsonProperty("new_end_date")
    ZonedDateTime newEndDate,
    @NotNull
    @Valid
    @JsonProperty("guest_details")
    GuestDetails guestDetails
) {
}
