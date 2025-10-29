package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.BaseEntity;
import com.carloscosta.hostfullytest.exceptions.DomainConstraintViolationException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.time.ZonedDateTime;
import java.util.UUID;

import static java.time.ZonedDateTime.now;

/**
 * Class representing a booking made by a guest for a property.
 * <p></p>
 * This includes details about the property being booked, the time window of the booking,
 * whether the booking has been canceled, and methods to manage the booking lifecycle.
 * <p></p>
 * Although similar to BookingBlock, it was modeled to better isolate the concepts. But
 * modeling them together as a single entity is also a valid approach and would make some common methods
 * simpler to maintain and test.
 */
@Entity
@Table(name = "bookings")
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@SQLRestriction("deleted_at is null")
@SQLDelete(sql = "UPDATE bookings SET deleted_at = CURRENT_TIMESTAMP WHERE id = ? AND version = ?")
//TODO: Add a way to handle concurrency of bookings for the same property.
public class Booking extends BaseEntity {
    @Column
    @Getter
    private UUID propertyId;

    @Embedded
    private TimeWindow timeWindow;

    @JdbcTypeCode(SqlTypes.JSON)
    @Getter
    private GuestDetails guestDetails;

    @Column
    @Getter
    private ZonedDateTime canceledAt;

    public Booking(@NonNull final UUID propertyId,
                   final ZonedDateTime startDate,
                   final ZonedDateTime endDate,
                   final ZonedDateTime canceledAt,
                   final GuestDetails guestDetails) {
        this.propertyId = propertyId;
        this.timeWindow = new TimeWindow(startDate, endDate);
        this.canceledAt = canceledAt;
        this.guestDetails = guestDetails;
    }

    public void cancel(@NonNull final ZonedDateTime canceledAt) {
        if (isCanceled()) {
            throw new DomainConstraintViolationException("Cannot cancel a canceled booking");
        }

        if (canceledAt.isAfter(this.timeWindow.getStartDate())) {
            throw new DomainConstraintViolationException("Cannot cancel a booking that has already started");
        }

        this.canceledAt = canceledAt;
    }

    /**
     * Check if a booking can be deleted, considering if its already started or not.
     *
     * @return true if the booking can be deleted, false otherwise.
     */
    public boolean isDeletable() {
        return getStartDate().isAfter(now());
    }

    public boolean isCanceled() {
        return this.canceledAt != null;
    }

    public boolean isUpdatable() {
        return !isCanceled();
    }

    public void rebook(final ZonedDateTime newStartDate, final ZonedDateTime newEndDate) {
        if (!isCanceled()) {
            throw new DomainConstraintViolationException("Cannot rebook an active booking");
        }

        if (newStartDate.isBefore(now())) {
            throw new DomainConstraintViolationException("Cannot rebook to a start date in the past");
        }

        this.timeWindow = new TimeWindow(newStartDate, newEndDate);
        this.canceledAt = null;
    }

    public void updateBooking(final ZonedDateTime startDate, final ZonedDateTime endDate, final GuestDetails guestDetails) {
        if (isCanceled()) {
            throw new DomainConstraintViolationException("Cannot update a canceled booking");
        }

        if (startDate.isBefore(now())) {
            throw new DomainConstraintViolationException("Cannot update to a start date in the past");
        }

        this.timeWindow = new TimeWindow(startDate, endDate);
        this.guestDetails = guestDetails;
    }

    public ZonedDateTime getStartDate() {
        return this.timeWindow.getStartDate();
    }

    public ZonedDateTime getEndDate() {
        return this.timeWindow.getEndDate();
    }
}
