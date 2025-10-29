package com.carloscosta.hostfullytest.booking.domain;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Projection representing an overlapping booking or booking block time window.
 * Unifies bookings and blocks by exposing only id, startDate and endDate.
 */
public record OverlappingTimeWindow(
        UUID entityId,
        ZonedDateTime startDate,
        ZonedDateTime endDate
) {
}
