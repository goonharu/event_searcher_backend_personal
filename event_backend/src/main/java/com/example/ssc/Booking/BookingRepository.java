package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByEvent_Id(Long eventId);

    long countByEvent_Id(long id);

    boolean existsByEvent_IdAndSeat(Long eventId, String seat);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.event.id = :eventId AND t.seat = :seat")
    Optional<Ticket> lockSeat(@Param("eventId") Long eventId, @Param("seat") String seat);

    @Query("""
                SELECT DISTINCT t.event 
                FROM Ticket t 
                WHERE t.user.user_id = :userId
            """)
    List<Event> findEventsBookedByUser(@Param("userId") Integer userId);

}
