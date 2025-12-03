package com.example.ssc.Booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByEvent_Id(Long eventId);

    long countByEvent_Id(Long eventId);
}
