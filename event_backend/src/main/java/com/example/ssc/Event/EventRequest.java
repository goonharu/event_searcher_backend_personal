package com.example.ssc.Event;

import java.time.LocalDate;
import java.util.List;


public class EventRequest {
    public String name;
    public String description;
    public LocalDate date;
    public int maxSeats;
    public List<seatCategory> seats;
}
