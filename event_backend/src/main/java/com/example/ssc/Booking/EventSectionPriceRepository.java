package com.example.ssc.Booking;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventSectionPriceRepository extends JpaRepository<EventSectionPrice, Long> {

    @Query(value = "SELECT e.price FROM EventSectionPrice as e WHERE :p_event_id = e.id AND :p_section_id = e.sectionId")
    int getTicketCategoryPrice(@Param("p_section_id") String p_section_id,
                                             @Param("p_event_id") long p_event_id);
}
