package com.example.ssc.Event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {
    List<Event> findByStartDateAfter(LocalDateTime now);

//    List<Event> findByUser_User_Id(Integer userId);
    @Query("SELECT e FROM Event e WHERE e.user.user_id = :userId")
    List<Event> findHostedEvents(@Param("userId") Integer userId);

}

