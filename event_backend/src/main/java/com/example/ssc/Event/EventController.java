package com.example.ssc.Event;

import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Event createEvent(
            @RequestBody EventRequest body,
            @AuthenticationPrincipal User user
    ) {
        System.out.println(user.getUser_id());
        System.out.println(body);
        return eventService.createEvent(body, user);
    }
}
