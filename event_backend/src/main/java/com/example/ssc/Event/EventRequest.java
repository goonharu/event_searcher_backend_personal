package com.example.ssc.Event;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public class EventRequest {
    public String name;
    public String description;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    public LocalDateTime startDate;
    public int maxSeats;
    public List<seatCategory> seats;
}
