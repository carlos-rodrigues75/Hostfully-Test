package com.carloscosta.hostfullytest.booking.controller.dto;

import com.carloscosta.hostfullytest.booking.domain.Booking;
import com.carloscosta.hostfullytest.booking.domain.GuestDetails;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.ZonedDateTime;
import java.util.UUID;

public record BookingResponseDTO(
        @JsonProperty("id")
        UUID id,
        @JsonProperty("property_id")
        UUID propertyId,
        @JsonProperty("start_date")
        ZonedDateTime startDate,
        @JsonProperty("end_date")
        ZonedDateTime endDate,
        @JsonProperty("canceled_at")
        ZonedDateTime canceledAt,
        @JsonProperty("guest_details")
        GuestDetails guestDetails
) {

    public static BookingResponseDTO fromDomain(final Booking booking) {
        return new BookingResponseDTO(
                booking.getId(),
                booking.getPropertyId(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getCanceledAt(),
                booking.getGuestDetails());
    }
}
