package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByEvent_Id(Long eventId);

    long countByEvent_Id(long id);

    boolean existsByEvent_IdAndSeat(Long eventId, String seat);

    @Query("""
            SELECT DISTINCT t.event
            FROM Ticket t
            WHERE t.user.user_id = :userId
           """)
    List<Event> findEventsBookedByUser(@Param("userId") Integer userId);
}
