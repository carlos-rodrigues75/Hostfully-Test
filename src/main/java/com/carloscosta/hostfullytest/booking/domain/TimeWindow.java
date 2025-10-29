package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.exceptions.DomainConstraintViolationException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.ZonedDateTime;

/**
 * Represent a time window with a start and end date.
 * <p></p>
 * This class is meant to be just an implementation detail of Booking, acting as a value object.
 */
@Embeddable
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public final class TimeWindow {
    @Column
    @Getter
    private ZonedDateTime startDate;
    @Column
    @Getter
    private ZonedDateTime endDate;

    TimeWindow(@NonNull final ZonedDateTime startDate, @NonNull final ZonedDateTime endDate) {
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new DomainConstraintViolationException("Booking start date must be before end date");
        }

        this.startDate = startDate;
        this.endDate = endDate;
    }
}
