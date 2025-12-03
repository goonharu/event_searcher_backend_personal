package com.example.ssc.Booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByEvent_Id(Long eventId);

    long countByEvent_Id(Long eventId);

    @Query("SELECT t FROM Ticket t WHERE t.user.user_id = :userId")
    List<Ticket> findTicketsByUserId(@Param("userId") Integer userId);
}
