package com.carloscosta.hostfullytest.booking.domain;

import com.carloscosta.hostfullytest.exceptions.DomainConstraintViolationException;
import com.carloscosta.hostfullytest.exceptions.DomainObjectNotFoundException;
import com.carloscosta.hostfullytest.exceptions.TimeWindowOverlapException;
import com.carloscosta.hostfullytest.utils.BookingTestBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.time.ZonedDateTime.now;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingBlockRepository bookingBlockRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldThrowExceptionWhenCreateBookingOverlapsExistingBooking() {
        final var booking = BookingTestBuilder.newBuilder().build();
        final var overlap = new OverlappingTimeWindow(UUID.randomUUID(), booking.getStartDate(), booking.getEndDate());
        when(bookingRepository.findOverlappingTimeWindows(booking.getPropertyId(), booking.getStartDate(), booking.getEndDate()))
                .thenReturn(List.of(overlap));

        assertThatThrownBy(() -> bookingService.createBooking(booking))
                .isInstanceOf(TimeWindowOverlapException.class);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldCreateBookingWhenNoOverlap() {
        final var booking = BookingTestBuilder.newBuilder().build();
        when(bookingRepository.findOverlappingTimeWindows(booking.getPropertyId(), booking.getStartDate(), booking.getEndDate()))
                .thenReturn(List.of());
        when(bookingRepository.save(booking)).thenReturn(booking);

        bookingService.createBooking(booking);

        verify(bookingRepository).save(booking);
    }

    @Test
    void shouldReturnEmptyOptionalWhenGetBookingByIdNotFound() {
        final var id = UUID.randomUUID();
        when(bookingRepository.findById(id)).thenReturn(Optional.empty());

        final var result = bookingService.getBookingById(id);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnBookingWhenGetBookingByIdFound() {
        final var booking = BookingTestBuilder.newBuilder().build();
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.of(booking));

        final var result = bookingService.getBookingById(id);

        assertThat(result).contains(booking);
    }

    @Test
    void shouldCancelBookingWhenActiveBookingFound() {
        final var booking = BookingTestBuilder.newBuilder().build();
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        bookingService.cancelBooking(id);

        assertThat(booking.isCanceled()).isTrue();

        final var captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());

        final var savedBlock = captor.getValue();
        assertThat(savedBlock.isCanceled()).isTrue();
    }

    @Test
    void shouldDoNothingWhenCancelBookingNotFound() {
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.empty());

        assertThatCode(() -> bookingService.cancelBooking(id)).doesNotThrowAnyException();
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenCancelingAlreadyCanceledBooking() {
        final var booking = BookingTestBuilder.newBuilder().canceled().build();
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancelBooking(id))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot cancel a canceled booking");

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenDeleteBookingNotFound() {
        final var id = UUID.randomUUID();
        when(bookingRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.deleteBooking(id))
                .isInstanceOf(DomainObjectNotFoundException.class);

        verify(bookingRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowExceptionWhenDeleteBookingAlreadyStarted() {
        final var start = now().minusDays(1);
        final var end = start.plusDays(2);
        final var booking = BookingTestBuilder.newBuilder().withTimeWindow(start, end).build();
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.deleteBooking(id))
                .isInstanceOf(DomainConstraintViolationException.class)
                .hasMessage("Cannot delete a booking that has already started");

        verify(bookingRepository, never()).deleteById(any());
    }

    @Test
    void shouldDeleteBookingWhenNotStarted() {
        final var start = now().plusDays(2);
        final var end = start.plusDays(2);
        final var booking = BookingTestBuilder.newBuilder().withTimeWindow(start, end).build();
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.of(booking));

        bookingService.deleteBooking(id);

        verify(bookingRepository).deleteById(id);
    }

    @Test
    void shouldThrowExceptionWhenRebookingNotFound() {
        final var id = UUID.randomUUID();

        when(bookingRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.rebook(id, now().plusDays(10), now().plusDays(12)))
                .isInstanceOf(DomainObjectNotFoundException.class);
    }

    @Test
    void shouldThrowExceptionWhenRebookingOverlapsExistingBooking() {
        final var original = BookingTestBuilder.newBuilder().canceled().build();
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(10);
        final var newEnd = newStart.plusDays(3);

        final var overlap = new OverlappingTimeWindow(UUID.randomUUID(), original.getStartDate(), original.getEndDate());
        when(bookingRepository.findById(id)).thenReturn(Optional.of(original));
        when(bookingRepository.findOverlappingTimeWindows(original.getPropertyId(), newStart, newEnd))
                .thenReturn(List.of(overlap));

        assertThatThrownBy(() -> bookingService.rebook(id, newStart, newEnd))
                .isInstanceOf(TimeWindowOverlapException.class);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldNotThrowExceptionWhenRebookingOnlyOverlapsWithItself() {
        final var original = BookingTestBuilder.newBuilder().canceled().build();
        original.setId(UUID.randomUUID());
        final var id = original.getId();
        final var newStart = now().plusDays(10);
        final var newEnd = newStart.plusDays(2);

        final var overlap = new OverlappingTimeWindow(original.getId(), original.getStartDate(), original.getEndDate());
        when(bookingRepository.findById(id)).thenReturn(Optional.of(original));
        when(bookingRepository.findOverlappingTimeWindows(original.getPropertyId(), newStart, newEnd))
                .thenReturn(List.of(overlap));

        bookingService.rebook(id, newStart, newEnd);

        verify(bookingRepository).save(any());
    }

    @Test
    void shouldRebookBookingWhenValid() {
        final var original = BookingTestBuilder.newBuilder().canceled().build();
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(10);
        final var newEnd = newStart.plusDays(2);
        when(bookingRepository.findById(id)).thenReturn(Optional.of(original));
        when(bookingRepository.findOverlappingTimeWindows(original.getPropertyId(), newStart, newEnd))
                .thenReturn(List.of());

        bookingService.rebook(id, newStart, newEnd);

        final var captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        final var savedBooking = captor.getValue();

        assertThat(savedBooking.getId()).isEqualTo(original.getId());
        assertThat(original.getStartDate()).isEqualTo(newStart);
        assertThat(original.getEndDate()).isEqualTo(newEnd);
        assertThat(original.isCanceled()).isFalse();
    }

    @Test
    void shouldCreateBookingBlock() {
        final var block = new BookingBlock(UUID.randomUUID(), now().plusDays(3), now().plusDays(5));
        when(bookingBlockRepository.save(block)).thenReturn(block);

        bookingService.createBookingBlock(block);

        verify(bookingBlockRepository).save(block);
    }

    @Test
    void shouldThrowExceptionWhenUpdateBookingBlockNotFound() {
        final var id = UUID.randomUUID();
        when(bookingBlockRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.updateBookingBlock(id, now().plusDays(2), now().plusDays(3)))
                .isInstanceOf(DomainObjectNotFoundException.class);
    }

    @Test
    void shouldThrowExceptionWhenUpdateBookingBlockOverlapsExistingBooking() {
        final var block = new BookingBlock(UUID.randomUUID(), now().plusDays(3), now().plusDays(6));
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(4);
        final var newEnd = newStart.plusDays(2);

        final var overlap = new OverlappingTimeWindow(UUID.randomUUID(), block.getStartDate(), block.getEndDate());
        when(bookingBlockRepository.findById(id)).thenReturn(Optional.of(block));
        when(bookingRepository.findOverlappingTimeWindows(block.getPropertyId(), newStart, newEnd))
                .thenReturn(List.of(overlap));

        assertThatThrownBy(() -> bookingService.updateBookingBlock(id, newStart, newEnd))
                .isInstanceOf(TimeWindowOverlapException.class);

        verify(bookingBlockRepository, never()).save(any());
    }

    @Test
    void shouldNotThrowExceptionWhenUpdateBookingBlockOnlyOverlapsWithItself() {
        final var block = new BookingBlock(UUID.randomUUID(), now().plusDays(3), now().plusDays(6));
        block.setId(UUID.randomUUID());
        final var newStart = now().plusDays(4);
        final var newEnd = newStart.plusDays(2);

        final var overlap = new OverlappingTimeWindow(block.getId(), block.getStartDate(), block.getEndDate());
        when(bookingBlockRepository.findById(block.getId())).thenReturn(Optional.of(block));

        when(bookingRepository.findOverlappingTimeWindows(block.getPropertyId(), newStart, newEnd))
                .thenReturn(List.of(overlap));
        bookingService.updateBookingBlock(block.getId(), newStart, newEnd);
        verify(bookingBlockRepository).save(any());
    }

    @Test
    void shouldUpdateBookingBlockWhenValid() {
        final var block = new BookingBlock(UUID.randomUUID(), now().plusDays(3), now().plusDays(6));
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(7);
        final var newEnd = newStart.plusDays(2);

        when(bookingBlockRepository.findById(id)).thenReturn(Optional.of(block));
        when(bookingRepository.findOverlappingTimeWindows(block.getPropertyId(), newStart, newEnd))
                .thenReturn(List.of());

        bookingService.updateBookingBlock(id, newStart, newEnd);

        final var captor = ArgumentCaptor.forClass(BookingBlock.class);
        verify(bookingBlockRepository).save(captor.capture());
        final var savedBlock = captor.getValue();

        assertThat(savedBlock.getStartDate()).isEqualTo(newStart);
        assertThat(savedBlock.getEndDate()).isEqualTo(newEnd);
    }

    @Test
    void shouldDeleteBookingBlock() {
        final var id = UUID.randomUUID();
        bookingService.deleteBookingBlock(id);
        verify(bookingBlockRepository).deleteById(id);
    }

    @Test
    void shouldThrowExceptionWhenUpdateBookingNotFound() {
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(5);
        final var newEnd = newStart.plusDays(2);
        final var guestDetails = new GuestDetails("Anna", "Smith", "anna@example.com");

        when(bookingRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.updateBooking(id, newStart, newEnd, guestDetails))
                .isInstanceOf(DomainObjectNotFoundException.class);
    }

    @Test
    void shouldThrowExceptionWhenUpdateBookingOverlapsExistingBooking() {
        final var original = BookingTestBuilder.newBuilder().build(); // active booking
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(7);
        final var newEnd = newStart.plusDays(3);
        final var guestDetails = new GuestDetails("Ben", "Kenobi", "ben@example.com");

        final var overlap = new OverlappingTimeWindow(UUID.randomUUID(), original.getStartDate(), original.getEndDate());
        when(bookingRepository.findById(id)).thenReturn(Optional.of(original));
        when(bookingRepository.findOverlappingTimeWindows(original.getPropertyId(), original.getStartDate(), original.getEndDate()))
                .thenReturn(List.of(overlap));

        assertThatThrownBy(() -> bookingService.updateBooking(id, newStart, newEnd, guestDetails))
                .isInstanceOf(TimeWindowOverlapException.class);

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldNotThrowExceptionWhenUpdateBookingOnlyOverlapsWithItself() {
        final var original = BookingTestBuilder.newBuilder().build();
        original.setId(UUID.randomUUID());
        final var id = original.getId();
        final var newStart = now().plusDays(8);
        final var newEnd = newStart.plusDays(4);
        final var guestDetails = new GuestDetails("Cara", "Dune", "cara@example.com");

        final var overlap = new OverlappingTimeWindow(original.getId(), original.getStartDate(), original.getEndDate());
        when(bookingRepository.findById(id)).thenReturn(Optional.of(original));
        when(bookingRepository.findOverlappingTimeWindows(original.getPropertyId(), original.getStartDate(), original.getEndDate()))
                .thenReturn(List.of(overlap));

        bookingService.updateBooking(id, newStart, newEnd, guestDetails);

        verify(bookingRepository).save(any());
    }

    @Test
    void shouldUpdateBookingWhenValid() {
        final var original = BookingTestBuilder.newBuilder().build();
        final var id = UUID.randomUUID();
        final var newStart = now().plusDays(9);
        final var newEnd = newStart.plusDays(2);
        final var guestDetails = new GuestDetails("Dana", "Scully", "dana@example.com");

        when(bookingRepository.findById(id)).thenReturn(Optional.of(original));
        when(bookingRepository.findOverlappingTimeWindows(original.getPropertyId(), original.getStartDate(), original.getEndDate()))
                .thenReturn(List.of());

        bookingService.updateBooking(id, newStart, newEnd, guestDetails);

        final var captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        final var saved = captor.getValue();

        assertThat(saved.getStartDate()).isEqualTo(newStart);
        assertThat(saved.getEndDate()).isEqualTo(newEnd);
        assertThat(saved.getGuestDetails()).isEqualTo(guestDetails);
    }
}
