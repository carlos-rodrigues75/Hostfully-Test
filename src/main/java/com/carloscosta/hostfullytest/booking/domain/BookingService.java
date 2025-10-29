package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.exceptions.DomainConstraintViolationException;
import com.carloscosta.hostfullytest.exceptions.DomainObjectNotFoundException;
import com.carloscosta.hostfullytest.exceptions.TimeWindowOverlapException;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static java.time.ZonedDateTime.*;
import static java.util.function.Predicate.not;

/**
 * Service responsible to manage bookings and booking blocks.
 * <p></p>
 * The booking blocks management is also handled here due the coupling between bookings and booking blocks.
 * Having a single entry point for business logic simplify the understanding of the domain and its invariants.
 */
@Service
@AllArgsConstructor
@Slf4j
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BookingBlockRepository bookingBlockRepository;

    /**
     * Create a new booking, ensuring no overlapping bookings or blocks exist for the same property.
     *
     * @param booking the booking to be created, never null.
     * @return the created booking, with its ID populated.
     *
     * @throws DomainConstraintViolationException if the booking overlaps with existing bookings
     * or blocks for the same property
     *
     * @throws NullPointerException if the specified booking is null
     */
    public Booking createBooking(@NonNull final Booking booking) {
        checkOverlaps(booking.getId(), booking.getPropertyId(), booking.getStartDate(), booking.getEndDate());
        final var saved = bookingRepository.save(booking);
        log.info("Created booking {} for property {} ({} to {})", saved.getId(), saved.getPropertyId(), saved.getStartDate(), saved.getEndDate());
        return saved;
    }

    /**
     * Retrieve a booking by its unique identifier.
     *
     * @param id the booking ID to search for; must not be null.
     * @return an {@code Optional} containing the booking when found, otherwise empty.
     *
     * @throws NullPointerException if {@code id} is null
     */
    public Optional<Booking> getBookingById(final UUID id) {
        return bookingRepository.findById(id);
    }

    /**
     * Cancel an existing booking, if present. Cancelling marks the booking as cancelled at the current time.
     * <p>
     * If the booking does not exist, this method completes silently.
     * </p>
     *
     * @param id the booking ID to cancel; must not be null.
     *
     * @throws NullPointerException if {@code id} is null
     */
    public void cancelBooking(final UUID id) {
        bookingRepository.findById(id).ifPresentOrElse(booking -> {
            log.info("Cancelling booking {} (property {}, {} to {})", booking.getId(), booking.getPropertyId(), booking.getStartDate(), booking.getEndDate());
            booking.cancel(now());
            bookingRepository.save(booking);
            log.info("Booking {} cancelled", booking.getId());
        }, () -> {/* noop if not found */});
    }

    /**
     * Delete an existing booking if it exists and has not yet started.
     *
     * @param id the booking ID to delete; must not be null.
     *
     * @throws DomainObjectNotFoundException if no booking exists with the given ID
     * @throws DomainConstraintViolationException if the booking has already started and therefore is not deletable
     * @throws NullPointerException if {@code id} is null
     */
    public void deleteBooking(final UUID id) {
        final var booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot delete booking {}: not found", id);
                    return new DomainObjectNotFoundException();
                });

        if (!booking.isDeletable()) {
            log.warn("Cannot delete booking {}: already started (start={}, now={})", id, booking.getStartDate(), now());
            throw new DomainConstraintViolationException("Cannot delete a booking that has already started");
        }

        bookingRepository.deleteById(id);
        log.info("Deleted booking {}", id);
    }

    /**
     * Rebook (reschedule) an existing booking to a new time window, ensuring no overlaps occur.
     *
     * @param id the booking ID to rebook; must not be null.
     * @param newStartDate the new start date-time (inclusive); must not be null.
     * @param newEndDate the new end date-time (exclusive or inclusive according to domain rules); must not be null.
     *
     * @throws DomainObjectNotFoundException if the booking does not exist
     * @throws TimeWindowOverlapException if the new time window overlaps existing bookings or blocks for the same property
     * @throws NullPointerException if any argument is null
     */
    public void rebook(final UUID id, final ZonedDateTime newStartDate, final ZonedDateTime newEndDate) {
        final var booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot rebook booking {}: not found", id);
                    return new DomainObjectNotFoundException();
                });

        checkOverlaps(booking.getId(), booking.getPropertyId(), newStartDate, newEndDate);

        booking.rebook(newStartDate, newEndDate);
        bookingRepository.save(booking);
        log.info("Rebooked booking {} to new window {} - {}", booking.getId(), booking.getStartDate(), booking.getEndDate());
    }

    /**
     * Create a new booking block. A booking block reserves a time period for a property preventing bookings.
     * <p>
     * Note: Overlap checks are not performed here; ensure upstream validation if required by the domain.
     * </p>
     *
     * @param bookingBlock the booking block to create; must not be null.
     * @return the persisted booking block with its ID populated.
     *
     * @throws NullPointerException if {@code bookingBlock} is null
     */
    public BookingBlock createBookingBlock(final BookingBlock bookingBlock) {
        final var saved = bookingBlockRepository.save(bookingBlock);
        log.info("Created booking block {} for property {} ({} to {})", saved.getId(), saved.getPropertyId(), saved.getStartDate(), saved.getEndDate());
        return saved;
    }

    /**
     * Update an existing booking block's time window, ensuring the new window does not overlap
     * other bookings or booking blocks for the same property.
     *
     * @param blockId the block ID to update; must not be null.
     * @param newStartDate the new start date-time; must not be null.
     * @param newEndDate the new end date-time; must not be null.
     *
     * @throws DomainObjectNotFoundException if no block exists with the given ID
     * @throws TimeWindowOverlapException if the new window overlaps existing bookings or blocks
     * @throws NullPointerException if any argument is null
     */
    public void updateBookingBlock(final UUID blockId, final ZonedDateTime newStartDate, final ZonedDateTime newEndDate) {
        final var block = bookingBlockRepository.findById(blockId)
                .orElseThrow(() -> {
                    log.warn("Cannot update booking block {}: not found", blockId);
                    return new DomainObjectNotFoundException();
                });

        checkOverlaps(block.getId(), block.getPropertyId(), newStartDate, newEndDate);

        block.updateTimeWindow(newStartDate, newEndDate);
        bookingBlockRepository.save(block);
        log.info("Updated booking block {} to new window {} - {}", block.getId(), block.getStartDate(), block.getEndDate());
    }

    /**
     * Delete a booking block by its ID. If the block does not exist, the method completes silently.
     *
     * @param blockId the block ID to delete; must not be null.
     *
     * @throws NullPointerException if {@code blockId} is null
     */
    public void deleteBookingBlock(final UUID blockId) {
        bookingBlockRepository.deleteById(blockId);
        log.info("Deleted (if existed) booking block {}", blockId);
    }

    /**
     * Update an existing booking's time window and guest details, ensuring the (current) time window does not overlap
     * other bookings or blocks for the same property.
     * <p>
     * Note: The overlap check is performed before applying the new dates.
     * </p>
     *
     * @param id the booking ID to update; must not be null.
     * @param newStartDate the new start date-time; must not be null.
     * @param newEndDate the new end date-time; must not be null.
     * @param guestDetails the updated guest details; must not be null.
     *
     * @throws DomainObjectNotFoundException if no booking exists with the given ID
     * @throws TimeWindowOverlapException if the booking's time window overlaps others for the same property
     * @throws NullPointerException if any argument is null
     */
    public void updateBooking(final UUID id, final ZonedDateTime newStartDate, final ZonedDateTime newEndDate, final GuestDetails guestDetails) {
        final var booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot update booking {}: not found", id);
                    return new DomainObjectNotFoundException();
                });

        checkOverlaps(booking.getId(), booking.getPropertyId(), booking.getStartDate(), booking.getEndDate());

        booking.updateBooking(newStartDate, newEndDate, guestDetails);
        bookingRepository.save(booking);
        log.info("Updated booking {} to new window {} - {}", booking.getId(), booking.getStartDate(), booking.getEndDate());
    }

    private void checkOverlaps(final UUID id, final UUID propertyId, final ZonedDateTime startDate, final ZonedDateTime endDate) {
        final var overlaps = bookingRepository.findOverlappingTimeWindows(propertyId, startDate, endDate);

        final var filteredOverlaps = overlaps.stream()
                .filter(not(overlap -> overlap.entityId().equals(id)))
                .toList();

        if (!filteredOverlaps.isEmpty()) {
            log.warn("Found {} overlapping time window(s) for property {} ({} - {}), rejecting operation", filteredOverlaps.size(), propertyId, startDate, endDate);
            throw new TimeWindowOverlapException(filteredOverlaps);
        }
    }
}
