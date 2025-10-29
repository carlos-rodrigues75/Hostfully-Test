package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Represents a block of booking dates for a property.
 * <p></p>
 * Property owner or manager can specific range of days during which no guest can make
 * a booking (e.g. the owner wants to use the property for themselves, or the property manager needs to
 * schedule the repainting of a few rooms).
 * <p> </p>
 * Although similar to Booking, BookingBlock is not cancellable and does not track guest details.
 */
@Entity
@Table(name = "booking_blocks")
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@SQLRestriction("deleted_at is null")
@SQLDelete(sql = "UPDATE booking_blocks SET deleted_at = CURRENT_TIMESTAMP WHERE id = ? AND version = ?")
public class BookingBlock extends BaseEntity {
    @Column
    @Getter
    private UUID propertyId;

    @Embedded
    private TimeWindow timeWindow;

    public BookingBlock(final UUID propertyId,
                        final ZonedDateTime startDate,
                        final ZonedDateTime endDate) {
        this.propertyId = propertyId;
        this.timeWindow = new TimeWindow(startDate, endDate);
    }

    public ZonedDateTime getStartDate() {
        return timeWindow.getStartDate();
    }

    public ZonedDateTime getEndDate() {
        return timeWindow.getEndDate();
    }

    public void updateTimeWindow(ZonedDateTime newStartDate, ZonedDateTime newEndDate) {
        this.timeWindow = new TimeWindow(newStartDate, newEndDate);
    }
}
