package com.example.ssc.Event;

import com.example.ssc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;

@Repository
@Service
public class EventService{

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;
//    private Seats seats;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

//    public SeatRepository seatRepository(SeatRepository seatRepository) {
//        this.seatRepository = seatRepository;
//    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElse(null);
    }

    public Event createEvent(EventRequest body_request, User user) {
        Event event = new Event();
        event.setName(body_request.name);
        event.setDescription(body_request.description);
        event.setStartDate(body_request.startDate);
        event.setMaxSeats(body_request.maxSeats);
        event.setUser(user);
        return eventRepository.save(event);
    }

}
