package com.example.ssc.Event;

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
    public Event createEvent(@RequestBody EventRequest event) {
        System.out.println("Creating event");
        System.out.println("REQ startDate = " + event.startDate);
        return eventService.createEvent(event);
    }
}
