package com.carloscosta.hostfullytest.booking.domain;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BookingBlockService {
    private final BookingBlockRepository bookingBlockRepository;

    public BookingBlock createBookingBlock(final BookingBlock bookingBlock) {
        return bookingBlockRepository.save(bookingBlock);
    }

    public BookingBlock updateBookingBlock(final BookingBlock bookingBlock) {
        return bookingBlockRepository.save(bookingBlock);
    }

    public void deleteBookingBlock(final BookingBlock bookingBlock) {
        bookingBlockRepository.delete(bookingBlock);
    }
}
