package com.example.ssc.Booking;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") //ALlow access from other places
public class BookController {

    private BookingService bookingService;

    BookController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/book")
    public void bookEvent(@RequestBody BookingRequest bookingRequest) {
        bookingService.bookEvent(bookingRequest);
    }


}
