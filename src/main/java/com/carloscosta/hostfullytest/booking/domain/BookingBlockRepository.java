package com.carloscosta.hostfullytest.booking.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookingBlockRepository extends JpaRepository<BookingBlock, UUID> {
}
