package com.carloscosta.hostfullytest.booking.controller;

import com.carloscosta.hostfullytest.booking.controller.dto.BookingResponseDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.CreateBookingDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.RebookDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.UpdateBookingDTO;
import com.carloscosta.hostfullytest.booking.domain.Booking;
import com.carloscosta.hostfullytest.booking.domain.BookingService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@RestController
@RequestMapping("/bookings")
@AllArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(CREATED)
    public BookingResponseDTO createBooking(@Valid @RequestBody CreateBookingDTO createBookingDTO) {
        final var booking = new Booking(
                createBookingDTO.propertyId(),
                createBookingDTO.startDate(),
                createBookingDTO.endDate(),
                null,
                createBookingDTO.guestDetails()
        );

        final var createdBooking = bookingService.createBooking(booking);
        return BookingResponseDTO.fromDomain(createdBooking);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void updateBooking(
            @PathVariable("id") final UUID id,
            @Valid @RequestBody UpdateBookingDTO updateBookingDTO) {
        bookingService.updateBooking(id, updateBookingDTO.newStartDate(), updateBookingDTO.newEndDate(), updateBookingDTO.guestDetails());
    }

    @PostMapping("/{id}/cancel")
    @ResponseStatus(NO_CONTENT)
    public void cancelBooking(@PathVariable("id") final UUID id) {
        bookingService.cancelBooking(id);
    }

    @PostMapping("/{id}/rebook")
    @ResponseStatus(NO_CONTENT)
    public void rebook(@PathVariable("id") final UUID id,
                                       @Validated @RequestBody final RebookDTO rebookDTO) {
        bookingService.rebook(id, rebookDTO.newStartDate(), rebookDTO.newEndDate());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void deleteBooking(@PathVariable("id") final UUID id) {
        bookingService.deleteBooking(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable("id") final UUID id) {
        final var booking = bookingService.getBookingById(id);
        return booking.map(BookingResponseDTO::fromDomain)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
