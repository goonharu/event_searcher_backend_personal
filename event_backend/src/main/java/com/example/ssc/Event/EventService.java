package com.example.ssc.Event;

import com.example.ssc.Booking.BookingRepository;
import com.example.ssc.dto.EventSearchRequest;
import com.example.ssc.dto.EventSearchResultDTO;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import com.example.ssc.stage.Stages;
import com.example.ssc.stage.StagesRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                    ratio,
                    event.getStage().getCity(),
                    event.getStage().getCountry()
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
                    ratio,
                    event.getStage().getCity(),
                    event.getStage().getCountry()
            ));
        }

        list.sort((a, b) -> a.getStartDate().compareTo(b.getStartDate()));
        return list;
    }

    public List<EventSummaryDTO> getHostedEvents(Integer userId) {

        List<Event> events = eventRepository.findHostedEvents(userId);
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
                    ratio,
                    event.getStage().getCity(),
                    event.getStage().getCountry()
            ));
        }

        return list;
    }

    public List<EventSearchResultDTO> searchEvents(EventSearchRequest req) {

        // Convert req → Map<String, String> for Specifications
        Map<String, String> filters = new HashMap<>();

        if (req.getCity() != null && !req.getCity().isEmpty())
            filters.put("city", req.getCity());

        if (req.getCountry() != null && !req.getCountry().isEmpty())
            filters.put("country", req.getCountry());

        if (req.getName() != null && !req.getName().isEmpty())
            filters.put("q", req.getName());

        // Query events
        List<Event> events = eventRepository.findAll(
                EventSpecifications.buildSpecs(filters)
        );

        // Build DTO results
        List<EventSearchResultDTO> results = new ArrayList<>();

        for (Event event : events) {
            EventSearchResultDTO dto = new EventSearchResultDTO();

            dto.setId(event.getId());
            dto.setName(event.getName());
            dto.setDescription(event.getDescription());
            dto.setStartDate(event.getStartDate());

            dto.setCity(event.getStage().getCity());
            dto.setCountry(event.getStage().getCountry());
            dto.setMaxSeats(event.getMaxSeats());

            long booked = bookingRepository.countByEvent_Id(event.getId());
            dto.setBookedSeats(booked);

            results.add(dto);
        }

        return results;
    }

}