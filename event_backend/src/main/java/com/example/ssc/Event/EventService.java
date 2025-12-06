package com.example.ssc.Event;

import com.example.ssc.Booking.BookingRepository;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import com.example.ssc.stage.Stages;
import com.example.ssc.stage.StagesRepository;
import jakarta.transaction.Transactional;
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

    @Autowired
    private StagesRepository stagesRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElse(null);
    }

    @Transactional
    public void createEvent(EventRequest body_request, User user) {

        Stages stage = stagesRepository.findById(body_request.stadiumId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid stadium ID"));

        Event event = new Event();
        event.setName(body_request.name);
        event.setDescription(body_request.description);
        event.setStartDate(body_request.startDate);
        event.setMaxSeats(stage.getMaxSeats());
        event.setStage(stage);
        event.setUser(user);

        eventRepository.save(event);

        // save each zone (A1, A2, B1...) + price
        body_request.sectionPrices.forEach((sectionId, price) -> {
            SeatZones z = new SeatZones();
            z.setSectionId(sectionId);
            z.setPrice(price);
            z.setEvent(event);
            seatRepository.save(z);
        });
    }

    public List<SeatZones> getSeatingPrices(Long eventId) {
        return seatRepository.findAllByEventId(eventId);
    }

    // ---------------- POPULAR EVENTS ----------------
    public List<EventSummaryDTO> getPopularEvents() {
        List<Event> events = eventRepository.findAll();
        List<EventSummaryDTO> list = new ArrayList<>();

        for (Event event : events) {
            long booked = bookingRepository.countByEvent_Id(event.getId());
            int maxSeats = event.getMaxSeats() != null ? event.getMaxSeats() : 0;

            double ratio = maxSeats > 0 ? (double) booked / maxSeats : 0;

            list.add(new EventSummaryDTO(
                    event.getId(),
                    event.getName(),
                    event.getDescription(),
                    event.getStartDate().toString(),
                    maxSeats,
                    booked,
                    ratio
            ));
        }

        list.sort((a, b) -> Double.compare(b.getPopularityRatio(), a.getPopularityRatio()));
        return list;
    }

    // ---------------- UPCOMING EVENTS ----------------
    public List<EventSummaryDTO> getUpComingEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> events = eventRepository.findByStartDateAfter(now);
        List<EventSummaryDTO> list = new ArrayList<>();

        for (Event event : events) {
            long booked = bookingRepository.countByEvent_Id(event.getId());
            int maxSeats = event.getMaxSeats() != null ? event.getMaxSeats() : 0;

            double ratio = maxSeats > 0 ? (double) booked / maxSeats : 0;

            list.add(new EventSummaryDTO(
                    event.getId(),
                    event.getName(),
                    event.getDescription(),
                    event.getStartDate().toString(),
                    maxSeats,
                    booked,
                    ratio
            ));
        }

        list.sort((a, b) -> a.getStartDate().compareTo(b.getStartDate()));
        return list;
    }

//    // ---------------- HOSTED EVENTS ----------------
//    public List<EventSummaryDTO> getHostedEvents(Integer userId) {
//        List<Event> events = eventRepository.findByUser_User_Id(userId);
//        List<EventSummaryDTO> list = new ArrayList<>();
//
//        for (Event event : events) {
//            long booked = bookingRepository.countByEvent_Id(event.getId());
//            int maxSeats = event.getMaxSeats() != null ? event.getMaxSeats() : 0;
//
//            double ratio = maxSeats > 0 ? (double) booked / maxSeats : 0;
//
//            list.add(new EventSummaryDTO(
//                    event.getId(),
//                    event.getName(),
//                    event.getDescription(),
//                    event.getStartDate().toString(),
//                    maxSeats,
//                    booked,
//                    ratio
//            ));
//        }
//        return list;
//    }
}