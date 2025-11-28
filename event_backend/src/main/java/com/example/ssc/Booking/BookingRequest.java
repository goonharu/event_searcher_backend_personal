package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.model.User;

import java.util.List;

public class BookingRequest {
    User user;
    String eventName;
    String username;
    List<String> seat;

    Event eventId;
}
