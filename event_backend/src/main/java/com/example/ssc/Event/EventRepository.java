package com.example.ssc.Event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByStartDateAfter(LocalDateTime now);

    @Query("SELECT e FROM Event e WHERE e.user.user_id = :userId")
    List<Event> findByUser_User_Id(Integer userId);
}

