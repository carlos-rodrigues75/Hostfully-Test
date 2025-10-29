package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.utils.BookingTestBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Import(BookingService.class)
class BookingRepositoryIntegrationTest {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingService bookingService;
    @Autowired
    private BookingBlockRepository bookingBlockRepository;

    @Test
    void shouldReturnEmptyWhenNoBookings() {
        final var propertyId = UUID.randomUUID();
        final var start = ZonedDateTime.now();
        final var end = start.plusDays(2);

        final var overlaps = bookingRepository.findOverlappingTimeWindows(propertyId, start, end);
        assertThat(overlaps).isEmpty();
    }

    @Test
    void shouldOverlapTrueWhenOverlapWithExistingBooking() {
        final var propertyId = UUID.randomUUID();
        final var existing = BookingTestBuilder.newBuilder()
                .withPropertyId(propertyId)
                .withTimeWindow(ZonedDateTime.now().plusDays(1), ZonedDateTime.now().plusDays(5))
                .build();
        bookingRepository.save(existing);

        final var overlapStart = existing.getStartDate().plusDays(1);
        final var overlapEnd = existing.getEndDate().plusDays(1);

        assertThat(bookingRepository.findOverlappingTimeWindows(propertyId, overlapStart, overlapEnd))
                .singleElement()
                .satisfies(overlappingTimeWindow -> {
                    assertThat(overlappingTimeWindow.entityId()).isEqualTo(existing.getId());
                    assertThat(overlappingTimeWindow.startDate()).isEqualTo(existing.getStartDate());
                    assertThat(overlappingTimeWindow.endDate()).isEqualTo(existing.getEndDate());
                });
    }

    @Test
    void shouldOverlapReturnWhenOverlapWithExistingBlock() {
        final var propertyId = UUID.randomUUID();
        final var existingBlock = new BookingBlock(
                propertyId,
                ZonedDateTime.now().plusDays(1),
                ZonedDateTime.now().plusDays(5));

        bookingBlockRepository.save(existingBlock);

        final var overlapStart = existingBlock.getStartDate().plusDays(1);
        final var overlapEnd = existingBlock.getEndDate().plusDays(1);

        assertThat(bookingRepository.findOverlappingTimeWindows(propertyId, overlapStart, overlapEnd))
                .singleElement()
                .satisfies(overlappingTimeWindow -> {
                    assertThat(overlappingTimeWindow.entityId()).isEqualTo(existingBlock.getId());
                    assertThat(overlappingTimeWindow.startDate()).isEqualTo(existingBlock.getStartDate());
                    assertThat(overlappingTimeWindow.endDate()).isEqualTo(existingBlock.getEndDate());
                });
    }

    @Test
    void shouldDetectOverlapForAdjacentBoundary() {
        final var propertyId = UUID.randomUUID();
        final var existing = BookingTestBuilder.newBuilder()
                .withPropertyId(propertyId)
                .withTimeWindow(ZonedDateTime.now().plusDays(1), ZonedDateTime.now().plusDays(5))
                .build();
        bookingRepository.save(existing);

        final var adjacentStart = existing.getEndDate();
        final var adjacentEnd = adjacentStart.plusDays(2);

        assertThat(bookingRepository.findOverlappingTimeWindows(propertyId, adjacentStart, adjacentEnd))
                .singleElement()
                .satisfies(overlappingTimeWindow -> {
                    assertThat(overlappingTimeWindow.entityId()).isEqualTo(existing.getId());
                    assertThat(overlappingTimeWindow.startDate()).isEqualTo(existing.getStartDate());
                    assertThat(overlappingTimeWindow.endDate()).isEqualTo(existing.getEndDate());
                });
    }

    @Test
    void shouldOverlapReturnEmptyWhenOverlapWithBookingFromOtherProperty() {
        final var propertyA = UUID.randomUUID();
        final var propertyB = UUID.randomUUID();

        final var existing = BookingTestBuilder.newBuilder()
                .withPropertyId(propertyA)
                .withTimeWindow(ZonedDateTime.now().plusDays(1), ZonedDateTime.now().plusDays(3))
                .build();
        bookingService.createBooking(existing);

        assertThat(bookingRepository.findOverlappingTimeWindows(propertyB, existing.getStartDate(), existing.getEndDate()))
                .isEmpty();
    }

    @Test
    void shouldOverlapReturnOverlapsForBothBookingsAndBlocks() {
        final var propertyId = UUID.randomUUID();
        final var existingBooking = BookingTestBuilder.newBuilder()
                .withPropertyId(propertyId)
                .withTimeWindow(ZonedDateTime.now().plusDays(1), ZonedDateTime.now().plusDays(3))
                .build();
        bookingService.createBooking(existingBooking);

        final var existingBlock = new BookingBlock(
                propertyId,
                ZonedDateTime.now().plusDays(4),
                ZonedDateTime.now().plusDays(6));
        bookingBlockRepository.save(existingBlock);

        final var overlapStart = ZonedDateTime.now().plusDays(2);
        final var overlapEnd = ZonedDateTime.now().plusDays(5);

        final var overlaps = bookingRepository.findOverlappingTimeWindows(propertyId, overlapStart, overlapEnd);
        assertThat(overlaps).hasSize(2)
                .extracting("entityId")
                .containsExactlyInAnyOrder(existingBooking.getId(), existingBlock.getId());

    }
}

