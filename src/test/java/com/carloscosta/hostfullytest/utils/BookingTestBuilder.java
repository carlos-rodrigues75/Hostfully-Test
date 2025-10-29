package com.carloscosta.hostfullytest.utils;

import com.carloscosta.hostfullytest.booking.domain.Booking;
import com.carloscosta.hostfullytest.booking.domain.GuestDetails;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Test builder for Booking domain objects.
 *
 * The usage of the builder os preferred in tests to avoid coupling tests to the constructor signature,
 * making changes in the Booking class simpler to implement.
 */
public final class BookingTestBuilder {
    private UUID propertyId = UUID.randomUUID();
    private ZonedDateTime startDate = ZonedDateTime.now().plusDays(1);
    private ZonedDateTime endDate = startDate.plusDays(3);
    private ZonedDateTime canceledAt = null;
    private GuestDetails guestDetails = new GuestDetails("Gustave", "Eiffel", "gustave@sandfall.co");

    private BookingTestBuilder() {
    }

    public static BookingTestBuilder newBuilder() {
        return new BookingTestBuilder();
    }

    public BookingTestBuilder withPropertyId(final UUID propertyId) {
        this.propertyId = propertyId;
        return this;
    }

    /**
     * Set the booking time window (start and end).
     */
    public BookingTestBuilder withTimeWindow(final ZonedDateTime start, final ZonedDateTime end) {
        this.startDate = start;
        this.endDate = end;
        return this;
    }

    /**
     * Mark the booking as canceled at now().
     */
    public BookingTestBuilder canceled() {
        this.canceledAt = ZonedDateTime.now();
        return this;
    }

    /**
     * Mark the booking as canceled at the specified date.
     */
    public BookingTestBuilder canceled(final ZonedDateTime canceledAt) {
        this.canceledAt = canceledAt;
        return this;
    }

    public BookingTestBuilder withGuestDetails(final GuestDetails guestDetails) {
        this.guestDetails = guestDetails;
        return this;
    }

    public Booking build() {
        return new Booking(propertyId, startDate, endDate, canceledAt, guestDetails);
    }
}
