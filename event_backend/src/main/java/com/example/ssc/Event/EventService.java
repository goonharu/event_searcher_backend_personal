package com.example.ssc.Event;

import com.example.ssc.Booking.BookingRepository;
import com.example.ssc.Booking.Ticket;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;
    @Autowired
    private BookingRepository bookingRepository;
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

    public List<EventSummaryDTO> getPopularEvents() {

        List<Event> events = eventRepository.findAll();
        List<EventSummaryDTO> popularList = new ArrayList<>();

        for (Event event : events) {
            long bookedSeats = bookingRepository.countByEvent_Id(event.getId());

            int maxSeats = event.getMaxSeats() != null ? event.getMaxSeats() : 0;

            double ratio = (maxSeats > 0) ? (double) bookedSeats / maxSeats : 0.0;

            popularList.add(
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
        popularList.sort((e1, e2) -> Double.compare(e2.getPopularityRatio(), e1.getPopularityRatio()));
        return popularList;
    }

    public List<EventSummaryDTO> getUpComingEvents() {
        LocalDateTime now = LocalDateTime.now();

        List<Event> events = eventRepository.findByStartDateAfter(now);
        List<EventSummaryDTO> result = new ArrayList<>();

        for (Event event : events) {
            long bookedSeats = bookingRepository.countByEvent_Id(event.getId());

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

        result.sort((e1, e2) -> e1.getStartDate().compareTo(e2.getStartDate()));
        return result;
    }

    public List<EventSummaryDTO> getHostedEvents(Integer userId) {
        List<Event> events = eventRepository.findByUser_User_Id(userId);
        List<EventSummaryDTO> result = new ArrayList<>();

        for (Event event : events) {
            long bookedSeats = bookingRepository.countByEvent_Id(event.getId());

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
