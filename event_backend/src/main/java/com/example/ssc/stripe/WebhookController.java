package com.example.ssc.stripe;

import com.example.ssc.model.Transaction;
import com.example.ssc.model.TransactionRepository;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*; // Includes RestController

@RestController
@RequestMapping("/api/webhook")
public class WebhookController {

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    private final TransactionRepository transactionRepository;

    public WebhookController(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @PostMapping
    public ResponseEntity<String> createWebhook(@RequestBody String payload,
                                                @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Signature");
        }

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
            System.out.println(session);
            if (session != null) {
                String stripeSessionId = session.getId();

                Transaction transaction = transactionRepository.findByStripeId(stripeSessionId);

                if (transaction == null) {
                    System.out.println("Transaction not found for Stripe Session ID: " + stripeSessionId);
                    return ResponseEntity.ok("Transaction not found, but webhook received");
                }

                transaction.setStatus("PAID");
                transactionRepository.save(transaction);
            }
        }
        return ResponseEntity.ok("Received Webhook");
    }
}