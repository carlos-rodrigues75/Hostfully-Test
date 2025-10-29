package com.carloscosta.hostfullytest.booking.controller.dto;

import com.carloscosta.hostfullytest.booking.domain.GuestDetails;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.NonNull;
import org.springframework.validation.annotation.Validated;

import java.time.ZonedDateTime;
import java.util.UUID;

public record CreateBookingDTO(
        @NotNull
        @JsonProperty("property_id")
        UUID propertyId,
        @NotNull
        @JsonProperty("start_date")
        ZonedDateTime startDate,
        @NotNull
        @JsonProperty("end_date")
        ZonedDateTime endDate,
        @NotNull
        @JsonProperty("guest_details")
        @Valid
        GuestDetails guestDetails
) {
}
