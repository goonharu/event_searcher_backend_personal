package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRepository;
import com.example.ssc.Event.EventRequest;
import com.example.ssc.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public BookingService(BookingRepository bookingRepository, EventRepository eventRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    public void bookEvent(BookingRequest body_request, User user) {
        for (int i = 0; i< body_request.seat.size(); i++) {
            Ticket ticket = new Ticket();
            ticket.setUsername(body_request.username);
            ticket.setSeat(body_request.seat.get(i));
            ticket.setEvent(eventRepository.findById(body_request.getEventId()).orElseThrow(() -> new RuntimeException("Event not found")));
            ticket.setUser(user);
            bookingRepository.save(ticket);
        }
    }

    public List<Ticket> getTicketsList(Long eventId) {
//        System.out.println(bookingRepository.fin);
        List<Ticket> ret = bookingRepository.findByEvent_Id(eventId);
        System.out.println(ret.size());
        return ret;
    }

}
