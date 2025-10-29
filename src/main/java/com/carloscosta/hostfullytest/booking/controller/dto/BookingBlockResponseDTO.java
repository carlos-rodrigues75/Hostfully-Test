package com.carloscosta.hostfullytest.booking.controller.dto;

import com.carloscosta.hostfullytest.booking.domain.Booking;
import com.carloscosta.hostfullytest.booking.domain.BookingBlock;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.ZonedDateTime;
import java.util.UUID;

public record BookingBlockResponseDTO(
        @JsonProperty("id")
        UUID id,
        @JsonProperty("property_id")
        UUID propertyId,
        @JsonProperty("start_date")
        ZonedDateTime startDate,
        @JsonProperty("end_date")
        ZonedDateTime endDate
) {

    public static BookingBlockResponseDTO fromDomain(final BookingBlock bookingBlock) {
        return new BookingBlockResponseDTO(
                bookingBlock.getId(),
                bookingBlock.getPropertyId(),
                bookingBlock.getStartDate(),
                bookingBlock.getEndDate());
    }
}
