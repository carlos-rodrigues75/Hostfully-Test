package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.exceptions.DomainConstraintViolationException;
import com.carloscosta.hostfullytest.utils.BookingTestBuilder;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static java.time.ZonedDateTime.now;
import static org.assertj.core.api.Assertions.*;

class BookingTest {
    @Test
    void shouldThrowExceptionWhenCancelingWithNullCanceledAt() {
        final var booking = BookingTestBuilder.newBuilder().build();

        assertThatThrownBy(() -> booking.cancel(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldThrowExceptionWhenCancelingACanceledBooking() {
        final var booking = BookingTestBuilder.newBuilder()
                .canceled()
                .build();

        assertThatThrownBy(() -> booking.cancel(now()))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot cancel a canceled booking");
    }

    @Test
    void shouldThrowExceptionWhenCancelingABookingAfterTheStartDate() {
        final var booking = BookingTestBuilder.newBuilder()
                .withTimeWindow(now().minusDays(2), now().plusDays(2))
                .build();

        assertThatThrownBy(() -> booking.cancel(now()))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot cancel a booking that has already started");
    }

    @Test
    void shouldCancelBookingWhenCanceledAtIsNotNull() {
        final var booking = BookingTestBuilder.newBuilder().build();

        assertThatCode(() -> booking.cancel(now()))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowExceptionWhenCreatingBookingWithStartAfterEnd() {
        assertThatThrownBy(() -> new Booking(
                UUID.randomUUID(),
                now().plusDays(5),
                now(),
                null,
                new GuestDetails("Esquie", "", "")))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Booking start date must be before end date");
    }

    @Test
    void shouldThrowExceptionWhenUpdatingCanceledBooking() {
        final var booking = BookingTestBuilder.newBuilder().build();
        ;
        booking.cancel(now());

        assertThatThrownBy(() -> booking.updateBooking(
                now().plusDays(1),
                now().plusDays(2),
                booking.getGuestDetails()))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot update a canceled booking");
    }

    @Test
    void shouldThrowExceptionWhenRebookingAnActiveBooking() {
        final var booking = BookingTestBuilder.newBuilder().build();

        assertThatThrownBy(() -> booking.rebook(
                now().plusDays(10),
                now().plusDays(15)))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot rebook an active booking");
    }

    @Test
    void shouldThrowExceptionWhenRebookingToADateInThePast() {
        final var booking = BookingTestBuilder.newBuilder()
                .canceled()
                .build();

        assertThatThrownBy(() -> booking.rebook(
                now().minusDays(1),
                now().plusDays(15)))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot rebook to a start date in the past");
    }

    @Test
    void shouldUpdateTimeWindowAndUncancelBookingWhenRebooking() {
        final var booking = BookingTestBuilder.newBuilder().build();
        booking.cancel(now());

        assertThatCode(() -> booking.rebook(
                now().plusDays(10),
                now().plusDays(15)))
                .doesNotThrowAnyException();

        assertThat(booking.isCanceled()).isFalse();
    }

    @Test
    void shouldAllowDeletionOfNotStartedBookings() {
        final var startDate = now().plusDays(5);
        final var endDate = startDate.plusDays(3);
        final var booking = BookingTestBuilder.
                newBuilder()
                .withTimeWindow(startDate, endDate)
                .build();

        final var isDeletable = booking.isDeletable();

        assertThat(isDeletable).isTrue();
    }

    @Test
    void shouldNotAllowDeletionOfAlreadyStartedBookings() {
        final var startDate = now().minusDays(1);
        final var endDate = startDate.plusDays(3);
        final var booking = BookingTestBuilder.
                newBuilder()
                .withTimeWindow(startDate, endDate)
                .build();

        final var isDeletable = booking.isDeletable();

        assertThat(isDeletable).isFalse();
    }
}