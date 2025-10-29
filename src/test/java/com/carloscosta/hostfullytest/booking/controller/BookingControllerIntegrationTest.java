package com.carloscosta.hostfullytest.booking.controller;

import com.carloscosta.hostfullytest.booking.controller.dto.BookingResponseDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.CreateBookingDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.RebookDTO;
import com.carloscosta.hostfullytest.booking.controller.dto.UpdateBookingDTO;
import com.carloscosta.hostfullytest.booking.domain.BookingService;
import com.carloscosta.hostfullytest.booking.domain.GuestDetails;
import com.carloscosta.hostfullytest.utils.BookingTestBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateBookingSuccessfully() throws Exception {
        final var createBookingDTO = new CreateBookingDTO(
                UUID.randomUUID(),
                ZonedDateTime.now(),
                ZonedDateTime.now().plusDays(3),
                new GuestDetails("Alicia", "Dessendre", "alicia@sandfall.co")
        );

        final var requestBody = objectMapper.writeValueAsString(createBookingDTO);

        final var responseJson = mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        final var responseObject = objectMapper.readValue(responseJson, BookingResponseDTO.class);

        final var persistedBooking = bookingService.getBookingById(responseObject.id());
        assertThat(persistedBooking).isPresent();
        final var booking = persistedBooking.orElseThrow();

        assertThat(booking.getPropertyId()).isEqualTo(createBookingDTO.propertyId());
        assertThat(booking.getStartDate()).isEqualTo(createBookingDTO.startDate());
        assertThat(booking.getEndDate()).isEqualTo(createBookingDTO.endDate());
        assertThat(booking.getGuestDetails()).isEqualTo(createBookingDTO.guestDetails());
    }

    @Test
    void createBookingShouldReturnBadRequestWhenInvalidInput() throws Exception {
        final var createBookingJson = """
                {
                    "propertyId": "invalid-uuid",
                    "startDate": "2023-10-10T14:00:00Z",
                    "endDate": "2023-10-15T11:00:00Z"
                }
                """;

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBookingJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteBookingShouldReturn404WhenNotFound() throws Exception {
        final var randomId = UUID.randomUUID();
        mockMvc.perform(delete("/bookings/{id}", randomId))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBookingShouldReturn404WhenAlreadyDeleted() throws Exception {
        var booking = BookingTestBuilder.newBuilder().build();
        booking = bookingService.createBooking(booking);
        final var id = booking.getId();

        mockMvc.perform(delete("/bookings/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/bookings/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelBookingShouldReturn204WhenCancelSuccessfuly() throws Exception {
        var booking = BookingTestBuilder.newBuilder()
                .build();

        booking = bookingService.createBooking(booking);
        final var id = booking.getId();

        mockMvc.perform(post("/bookings/{id}/cancel", id))
                .andExpect(status().isNoContent());

        final var canceledBooking = bookingService.getBookingById(id).orElseThrow();
        assertThat(canceledBooking.isCanceled()).isTrue();
    }

    @Test
    void cancelBookingShouldReturn422WhenAlreadyCanceled() throws Exception {
        var booking = BookingTestBuilder.newBuilder()
                .canceled()
                .build();

        booking = bookingService.createBooking(booking);
        final var id = booking.getId();

        mockMvc.perform(post("/bookings/{id}/cancel", id))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void findBookingByIdShouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(get("/bookings/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void findBookingByIdShouldReturnBookingWhenPresent() throws Exception {
        var booking = BookingTestBuilder.newBuilder().build();
        booking = bookingService.createBooking(booking);
        final var id = booking.getId();

        final var responseJson = mockMvc.perform(get("/bookings/{id}", id))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        final var responseObject = objectMapper.readValue(responseJson, BookingResponseDTO.class);
        assertThat(responseObject.id()).isEqualTo(id);
        assertThat(responseObject.propertyId()).isEqualTo(booking.getPropertyId());
        assertThat(responseObject.startDate()).isEqualTo(booking.getStartDate());
        assertThat(responseObject.endDate()).isEqualTo(booking.getEndDate());
        assertThat(responseObject.canceledAt()).isEqualTo(booking.getCanceledAt());
    }

    @Test
    void shouldUpdateBookingAndGuestDetails() throws Exception {
        final var existingBooking = BookingTestBuilder.newBuilder().build();
        final var createdBooking = bookingService.createBooking(existingBooking);

        final var updateBookingDTO = new UpdateBookingDTO(
                existingBooking.getStartDate().plusDays(10),
                existingBooking.getEndDate().plusDays(15),
                new GuestDetails("Bob", "Marley", "bob@andwailers.com")
        );

        final var requestBody = objectMapper.writeValueAsString(updateBookingDTO);
        mockMvc.perform(patch("/bookings/{id}", createdBooking.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNoContent());

        final var updatedBooking = bookingService.getBookingById(createdBooking.getId()).orElseThrow();
        assertThat(updatedBooking.getStartDate()).isEqualTo(updateBookingDTO.newStartDate());
        assertThat(updatedBooking.getEndDate()).isEqualTo(updateBookingDTO.newEndDate());
        assertThat(updatedBooking.getGuestDetails()).isEqualTo(updateBookingDTO.guestDetails());
    }

    @Test
    void shouldRebookBooking() throws Exception {
        var booking = BookingTestBuilder.newBuilder().canceled().build();
        booking = bookingService.createBooking(booking);
        final var id = booking.getId();

        final var newStartDate = ZonedDateTime.now().plusDays(20);
        final var newEndDate = ZonedDateTime.now().plusDays(25);

        final var rebookDTO = new RebookDTO(
                newStartDate,
                newEndDate
        );
        final var requestBody = objectMapper.writeValueAsString(rebookDTO);
        mockMvc.perform(post("/bookings/{id}/rebook", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNoContent());

        final var rebookedBooking = bookingService.getBookingById(id).orElseThrow();
        assertThat(rebookedBooking.getStartDate()).isEqualTo(newStartDate);
        assertThat(rebookedBooking.getEndDate()).isEqualTo(newEndDate);
        assertThat(rebookedBooking.isCanceled()).isFalse();
    }
}

