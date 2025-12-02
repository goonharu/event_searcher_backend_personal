package com.example.ssc.Event;

import com.example.ssc.model.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/")
@CrossOrigin(origins = "*")
public class CreateEvent {

    private EventService eventService;

    public CreateEvent(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/createEvents")
    public Event createEvent(
            @RequestBody EventRequest event,
            @AuthenticationPrincipal User user
    ) {
        System.out.println("Creating event");
        System.out.println("REQ startDate = " + event.startDate);
        return eventService.createEvent(event, user);
    }
}
