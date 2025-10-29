package com.carloscosta.hostfullytest.booking.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record GuestDetails(
        @NotNull
        @JsonProperty("first_name")
        String firstName,
        @NotNull
        @JsonProperty("last_name")
        String lastName,
        @NotNull
        @Email
        @JsonProperty("email")
        String email) {
}
