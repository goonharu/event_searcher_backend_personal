package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRepository;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.Transaction;
import com.example.ssc.model.TransactionRepository; // Import created in Step 1
import com.example.ssc.model.User;
import com.example.ssc.stripe.ProductRequest;
import com.example.ssc.stripe.StripeResponse;
import com.example.ssc.stripe.StripeService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final TransactionRepository transactionRepository; // Add this
    private final StripeService stripeService; // Add this

    // Update Constructor
    public BookingService(BookingRepository bookingRepository,
                          EventRepository eventRepository,
                          TransactionRepository transactionRepository,
                          StripeService stripeService) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.transactionRepository = transactionRepository;
        this.stripeService = stripeService;
    }

    @Transactional
    public StripeResponse bookEvent(BookingRequest body_request, User user) {
        // get event
        Event event = eventRepository
                .findById(body_request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));


        // NEED TO CHANGE, but event price is not defined yet
        //long unitPrice = event.getPrice().longValue();
        long unitPrice = 10;
        long quantity = body_request.getSeat().size();
        long totalAmount = unitPrice * quantity;

        ProductRequest productRequest = new ProductRequest();
        productRequest.setAmount(unitPrice * 100); // Multiplying by 100 for cents/satang if needed
        productRequest.setQuantity(quantity);
        productRequest.setName("Ticket for " + event.getName());
        productRequest.setCurrency("THB"); // Or event.getCurrency()

        StripeResponse stripeResponse = stripeService.checkoutProducts(productRequest);

        Transaction transaction = Transaction.builder()
                .user(user)
                .amount(totalAmount)
                .status("PENDING")
                .stripeId(stripeResponse.getSessionId()) // Save the session ID to track later
                .stripeUrl(stripeResponse.getSessionUrl())
                .build();


        transactionRepository.save(transaction);

        // create and save tickets
        for (String seatName : body_request.getSeat()) {

            bookingRepository.lockSeat(event.getId(), seatName);
            // CHECK BEFORE BOOKING
            if (bookingRepository.existsByEvent_IdAndSeat(body_request.getEventId(), seatName)) {
                throw new RuntimeException("Seat " + seatName + " is already booked for this event.");
            }

            Ticket ticket = Ticket.builder()
                    .seat(seatName)
                    .event(event)
                    .user(user)
                    .price(null) // <- .price(event.price) NEED TO CHANGE LATER
                    .transaction(transaction) // LINK THE TICKET TO THE TRANSACTION
                    .status("VALID")
                    .build();

            bookingRepository.save(ticket);
        }

        return stripeResponse;
    }

    public List<Ticket> getTicketsList(Long eventId) {
        return bookingRepository.findByEvent_Id(eventId);
    }

    public List<EventSummaryDTO> getBookedEvents(Integer userId) {
        List<Event> events = bookingRepository.findEventsBookedByUser(userId);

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

        return list;
    }

}
