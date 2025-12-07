package com.example.ssc.Event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface SeatRepository extends JpaRepository<SeatZones, Long> {
    List<SeatZones> findAllByEventId(Long eventId);

    @Query("SELECT e.price FROM SeatZones e WHERE e.event.id = :p_event_id AND e.sectionId = :p_section_id")
    int getTicketCategoryPrice(@Param("p_section_id") String p_section_id,
                               @Param("p_event_id") long p_event_id);
}
