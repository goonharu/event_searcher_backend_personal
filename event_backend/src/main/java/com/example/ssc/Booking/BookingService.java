package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRequest;
import org.springframework.stereotype.Service;

@Service
public class BookingService {

    private BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public void bookEvent(BookingRequest body_request) {
        for (int i = 0; i< body_request.seat.size(); i++) {
            Ticket ticket = new Ticket();
            ticket.setEventName(body_request.eventName);
            ticket.setUsername(body_request.username);
            ticket.setSeat(body_request.seat.get(i));
            ticket.setEvent(body_request.eventId);
//            ticket.setUser(body_request.user);
            bookingRepository.save(ticket);
        }
    }
}
