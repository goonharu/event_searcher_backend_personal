package com.example.ssc.Event;

import com.example.ssc.dto.EventSearchRequest;
import com.example.ssc.dto.EventSearchResultDTO;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/event")
@CrossOrigin(origins = "*")
public class EventController {

    private EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public List<Event> getEvents() {
        return eventService.findAll();
    }

    @GetMapping("/events/{id}/getSeatingPrice")
    public ResponseEntity<List<SeatZones>> getSeatingPrice(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getSeatingPrices(id));
    }

    @GetMapping("/events/{id}")
    public Event getEventById(@PathVariable Long id) {
        return eventService.getEventById(id);
    }

    @GetMapping("/popular")
    public List<EventSummaryDTO> getPopularEvents() {
        return eventService.getPopularEvents();
    }

    @GetMapping("/upcoming")
    public List<EventSummaryDTO> getUpcomingEvents() {
        return eventService.getUpComingEvents();
    }

    @GetMapping("/hostedEvents")
    public List<EventSummaryDTO> getMyEvents(
            @AuthenticationPrincipal User user
    ) {
        return eventService.getHostedEvents(user.getUser_id());
    }

    @PostMapping("/create")
    public ResponseEntity<?> createEvent(
            @RequestBody EventRequest body,
            @AuthenticationPrincipal User user
    ) {
        eventService.createEvent(body, user);
        return ResponseEntity.ok("Event created");
    }

    @GetMapping("/search")
    public ResponseEntity<List<EventSearchResultDTO>> searchEvents(@RequestParam Map<String, String> filters) {
        List<EventSearchResultDTO> results = eventService.searchEvents(filters);
        return ResponseEntity.ok(results);
    }
}
