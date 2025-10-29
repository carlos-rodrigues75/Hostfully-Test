package com.carloscosta.hostfullytest.booking.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;

public record RebookDTO(
        @NotNull
        @JsonProperty("new_start_date")
        ZonedDateTime newStartDate,
        @NotNull
        @JsonProperty("new_end_date")
        ZonedDateTime newEndDate
) {
}
