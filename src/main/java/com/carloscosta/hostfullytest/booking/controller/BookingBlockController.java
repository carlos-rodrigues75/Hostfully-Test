package com.carloscosta.hostfullytest.booking.controller;

import com.carloscosta.hostfullytest.booking.controller.dto.BookingBlockResponseDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.CreateBookingBlockDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.UpdateBookingBlockDTO;
import com.carloscosta.hostfullytest.booking.domain.BookingBlock;
import com.carloscosta.hostfullytest.booking.domain.BookingService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@RestController
@RequestMapping("/booking/blocks")
@AllArgsConstructor
public class BookingBlockController {
    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(CREATED)
    public BookingBlockResponseDTO createBookingBlock(@RequestBody final CreateBookingBlockDTO createBookingBlockDTO) {
        final var block = new BookingBlock(
                createBookingBlockDTO.propertyId(),
                createBookingBlockDTO.startDate(),
                createBookingBlockDTO.endDate()
        );

        final var createdBlock = bookingService.createBookingBlock(block);
        return BookingBlockResponseDTO.fromDomain(createdBlock);
    }

    @PutMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void updateBookingBlock(@PathVariable("id") UUID id,
                                   @RequestBody UpdateBookingBlockDTO updateBookingBlockDTO) {
        bookingService.updateBookingBlock(
                id,
                updateBookingBlockDTO.startDate(),
                updateBookingBlockDTO.endDate());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void deleteBookingBlock(@PathVariable("id") final UUID id) {
        bookingService.deleteBookingBlock(id);
    }
}
