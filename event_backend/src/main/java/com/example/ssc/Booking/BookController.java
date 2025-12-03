package com.example.ssc.Booking;


import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") //ALlow access from other places
public class BookController {

    private final BookingService bookingService;


    @PostMapping("/book")
    public void bookEvent(
            @RequestBody BookingRequest bookingRequest,
            @AuthenticationPrincipal User user
    ) {
        bookingService.bookEvent(bookingRequest, user);
    }

    @GetMapping("/my")
    public List<EventSummaryDTO> getMyBookedEvents(
            @AuthenticationPrincipal User user
    ) {
        return bookingService.getBookedEvents(user.getUser_id());
    }


    @GetMapping("/getTickets")
    public List<Ticket> getTickets(@RequestParam long eventID) {
        List<Ticket> ret = bookingService.getTicketsList(eventID);
        System.out.println(eventID);
        System.out.println(ret.size());
        return ret;
    }

}
