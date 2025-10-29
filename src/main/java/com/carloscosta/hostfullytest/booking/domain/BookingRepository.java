package com.carloscosta.hostfullytest.booking.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    @Query(value = """
            select 
                new com.carloscosta.hostfullytest.booking.domain.OverlappingTimeWindow(
                    b.id as entityId,
                    b.timeWindow.startDate as startDate,
                    b.timeWindow.endDate as endDate
                )
            from Booking b
            where b.propertyId = :propertyId
              and b.canceledAt is null
              and b.deletedAt is null
              and b.timeWindow.startDate <= :endDate
              and b.timeWindow.endDate >= :startDate
            union all
            select new com.carloscosta.hostfullytest.booking.domain.OverlappingTimeWindow(
                    bb.id as entityId,
                    bb.timeWindow.startDate as startDate,
                    bb.timeWindow.endDate as endDate
                )
            from BookingBlock bb
            where bb.propertyId = :propertyId
              and bb.timeWindow.startDate <= :endDate
              and bb.timeWindow.endDate >= :startDate
            """)
    List<OverlappingTimeWindow> findOverlappingTimeWindows(@Param("propertyId") UUID propertyId,
                                                           @Param("startDate") ZonedDateTime startDate,
                                                           @Param("endDate") ZonedDateTime endDate);
}
