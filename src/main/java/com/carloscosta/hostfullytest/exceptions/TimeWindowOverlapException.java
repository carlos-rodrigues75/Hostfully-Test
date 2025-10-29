package com.carloscosta.hostfullytest.exceptions;

import com.carloscosta.hostfullytest.booking.domain.OverlappingTimeWindow;
import lombok.Getter;

import java.util.List;

public final class TimeWindowOverlapException extends DomainConstraintViolationException {
    @Getter
    private List<OverlappingTimeWindow> overlaps;

    public TimeWindowOverlapException(final List<OverlappingTimeWindow> overlaps) {
        super("Time window overlaps with existing bookings or booking blocks");
        this.overlaps = overlaps;
    }
}
