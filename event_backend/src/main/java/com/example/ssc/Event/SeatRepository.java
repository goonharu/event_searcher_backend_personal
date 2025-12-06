package com.example.ssc.Event;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface SeatRepository extends JpaRepository<SeatZones, Long> {
    List<SeatZones> findAllByEventId(Long eventId);
}
