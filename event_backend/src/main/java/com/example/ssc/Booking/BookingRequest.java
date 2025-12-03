package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.model.User;
import lombok.Data;

import java.util.List;

@Data
public class BookingRequest {
    String eventName;
    String username;
    List<String> seat;
    Long eventId;
}
