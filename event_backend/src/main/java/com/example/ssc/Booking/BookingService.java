package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRepository;
import com.example.ssc.Event.EventRequest;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    public List<EventSummaryDTO> getBookedEvents(Integer userId) {

        List<Ticket> tickets = bookingRepository.findTicketsByUserId(userId);

        Set<Long> eventIds = tickets.stream()
            .map(ticket -> ticket.getEvent().getId())
            .collect(Collectors.toSet());

        List<EventSummaryDTO> result = new ArrayList<>();

        for (Long eventId : eventIds) {

            Event event = eventRepository.findById(eventId).orElse(null);
            if (event == null) continue;

            long bookedSeats = bookingRepository.countByEvent_Id(eventId);
            int maxSeats = event.getMaxSeats() != null ? event.getMaxSeats() : 0;

            double ratio = (maxSeats > 0) ? (double) bookedSeats / maxSeats : 0.0;

            result.add(
                    new EventSummaryDTO(
                            event.getId(),
                            event.getName(),
                            event.getDescription(),
                            event.getStartDate() != null ? event.getStartDate().toString() : null,
                            maxSeats,
                            bookedSeats,
                            ratio
                    )
            );

        }
        return result;
    }

}
