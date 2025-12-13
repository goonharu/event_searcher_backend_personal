package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.Event.EventRepository;
import com.example.ssc.Event.SeatRepository;
import com.example.ssc.dto.EventSummaryDTO;
import com.example.ssc.model.Transaction;
import com.example.ssc.model.TransactionRepository;
import com.example.ssc.model.User;
import com.example.ssc.stripe.ProductRequest;
import com.example.ssc.stripe.StripeResponse;
import com.example.ssc.stripe.StripeService;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final TransactionRepository transactionRepository;
    private final StripeService stripeService;
    private final SeatRepository eventSectionPriceRepository;

    public BookingService(BookingRepository bookingRepository,
                          EventRepository eventRepository,
                          TransactionRepository transactionRepository,
                          StripeService stripeService,
                          SeatRepository eventSectionPriceRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.transactionRepository = transactionRepository;
        this.stripeService = stripeService;
        this.eventSectionPriceRepository = eventSectionPriceRepository;
    }

    @Transactional
    // similar to database procedure with
    // automatic rollback and automatic commits
    public StripeResponse bookEvent(BookingRequest body_request, User user) {

        // get event
        Event event = eventRepository.findById(body_request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event == null) {
            throw new RuntimeException("Event not found");
        }

        List<String> seats = body_request.getSeat();

        // price map: (section -> price)
        HashMap<String, Integer> ticketPrices = new HashMap<>();
        for (String seatName : seats) {
            String sectionId = seatName.substring(0, 2); // e.g. "A1"
            if (!ticketPrices.containsKey(sectionId)) {
                int price = eventSectionPriceRepository
                        .getTicketCategoryPrice(sectionId, event.getId());
                ticketPrices.put(sectionId, price);
            }
        }

        //  ticket-count map: (section -> tickets)
        HashMap<String, Integer> ticketCounts = new HashMap<>();
        for (String seatName : seats) {
            String sectionId = seatName.substring(0, 2);
            ticketCounts.put(sectionId, ticketCounts.getOrDefault(sectionId, 0) + 1);
        }

        // Create tickets
        ArrayList<Ticket> allTickets = new ArrayList<>();
        for (String seat : seats) {

            // Check if ticket seat is already taken EVERY iteration
            if (bookingRepository.existsByEvent_IdAndSeat(event.getId(), seat)) {
                throw new RuntimeException("Seat " + seat + " is already booked.");
            }

            String sectionId = seat.split("-")[0]; // "A1"
            int ticketPrice = ticketPrices.get(sectionId);

            Ticket ticket = Ticket.builder()
                    .seat(seat)
                    .event(event)
                    .user(user)
                    .price(BigDecimal.valueOf(ticketPrice))
                    .transaction(null)
                    .status("VALID")
                    .build();

            try {
                bookingRepository.save(ticket);
                allTickets.add(ticket);
            } catch (DataIntegrityViolationException e) {
                // Unique constraint (event_id, seat) was violated
                throw new RuntimeException("Seat " + seat + " is already booked.");
            }
        }

        // Build Stripe cart
        List<ProductRequest> cartItems = new ArrayList<>();
        long totalAmount = 0;
        for (String category : ticketCounts.keySet()) {
            long unitPrice = ticketPrices.get(category.substring(0, 2));
            long quantity = ticketCounts.get(category.substring(0, 2));

            ProductRequest productRequest = new ProductRequest();
            productRequest.setAmount(unitPrice * 100); // cents/satang
            productRequest.setQuantity(quantity);
            productRequest.setName("Ticket for " + category + " " + event.getName());
            productRequest.setCurrency("THB");

            totalAmount += unitPrice * quantity;
            cartItems.add(productRequest);
        }

        // LAST STEP, this creates the transaction, so no going back
        StripeResponse stripeResponse = stripeService.checkoutProducts(cartItems);

        // create transaction in application server
        Transaction transaction = Transaction.builder()
                .user(user)
                .amount(totalAmount)
                .status("PENDING")
                .stripeId(stripeResponse.getSessionId())
                .stripeUrl(stripeResponse.getSessionUrl())
                .build();

        // save it to database
        transactionRepository.save(transaction);

        // Attach transaction to tickets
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
