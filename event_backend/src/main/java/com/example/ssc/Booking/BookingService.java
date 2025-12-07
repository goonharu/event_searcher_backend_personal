package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRepository;
import com.example.ssc.Event.SeatRepository;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.Transaction;
import com.example.ssc.model.TransactionRepository; // Import created in Step 1
import com.example.ssc.model.User;
import com.example.ssc.model.UserRepository;
import com.example.ssc.stripe.ProductRequest;
import com.example.ssc.stripe.StripeResponse;
import com.example.ssc.stripe.StripeService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.ArrayList;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final TransactionRepository transactionRepository;
    private final StripeService stripeService;
    private final SeatRepository eventSectionPriceRepository;

    // Update Constructor
    public BookingService(BookingRepository bookingRepository,
                          EventRepository eventRepository,
                          TransactionRepository transactionRepository,
                          StripeService stripeService, SeatRepository eventSectionPriceRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.transactionRepository = transactionRepository;
        this.stripeService = stripeService;
        this.eventSectionPriceRepository = eventSectionPriceRepository;
    }

    @Transactional
    public StripeResponse bookEvent(BookingRequest body_request, User user) {
        // get event
        Event event = eventRepository
                .findById(body_request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        List<String> seats = body_request.getSeat();


        // hashmap, (seat category -> to price)
        HashMap<String, Integer> ticketPrices = new HashMap<>();
        for (String seatName : seats) {
            if (ticketPrices.get(seatName.substring(0, 2)) == null) {
                ticketPrices.put(seatName.substring(0, 2), eventSectionPriceRepository
                        .getTicketCategoryPrice(seatName.substring(0, 2), event.getId()));
            }
        }

        // hashmap, (seat category -> to number of tickets with that category)
        HashMap<String, Integer> ticketCounts = new HashMap<>();
        for (String seatName : seats) {
            if (ticketCounts.get(seatName.substring(0, 2)) == null) {
                ticketCounts.put(seatName.substring(0, 2), 1);
            } else {
                ticketCounts.put(
                        seatName.substring(0, 2),
                        ticketCounts.get(seatName.substring(0, 2)) + 1);
            }
        }

        // create the tickets and put them in the database
        ArrayList<Ticket> allTickets = new ArrayList<>();
        for (String seat : seats) {
            Optional<Ticket> locked = bookingRepository.lockSeat(event.getId(), seat);

            // lock seat to prevent double booking
            if (locked.isPresent()) {
                throw new RuntimeException("Seat " + seat + " is already booked.");
            }

            // double check if seat is already booked
            if (bookingRepository.existsByEvent_IdAndSeat(event.getId(), seat)) {
                throw new RuntimeException("Seat " + seat + " is already booked.");
            }

            int ticketPrice = ticketPrices.get(seat.split("-")[0]);

            Ticket ticket = Ticket.builder()
                    .seat(seat)
                    .event(event)
                    .user(user)
                    .price(BigDecimal.valueOf(ticketPrice))
                    .transaction(null) //null for now,
                    .status("VALID")
                    .build();
            bookingRepository.save(ticket);
            allTickets.add(ticket);
        }

        List<ProductRequest> cartItems = new ArrayList<>();
        long totalAmount = 0;
        for (String category : ticketCounts.keySet()) {
            long unitPrice = ticketPrices.get(category.substring(0, 2));
            long quantity = ticketCounts.get(category.substring(0, 2));

            ProductRequest productRequest = new ProductRequest();
            productRequest.setAmount(unitPrice * 100); // Multiplying by 100 for cents/satang if needed
            productRequest.setQuantity(quantity);
            productRequest.setName("Ticket for " + category + " " + event.getName());
            productRequest.setCurrency("THB"); // Or event.getCurrency()

            totalAmount += unitPrice * quantity;
            cartItems.add(productRequest);
        }


        StripeResponse stripeResponse = stripeService.checkoutProducts(cartItems);

        Transaction transaction = Transaction.builder()
                .user(user)
                .amount(totalAmount)
                .status("PENDING")
                .stripeId(stripeResponse.getSessionId()) // Save the session ID to track later
                .stripeUrl(stripeResponse.getSessionUrl())
                .build();


        transactionRepository.save(transaction);

        for (Ticket ticket : allTickets) {
            ticket.setTransaction(transaction);
        }
        bookingRepository.saveAll(allTickets);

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
                    ratio,
                    event.getStage().getCity(),
                    event.getStage().getCountry()
            ));
        }

        return list;
    }

}
