package com.example.ssc.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data                       // generates getters, setters, toString, equals, hashcode
@NoArgsConstructor          // generates empty constructor
@AllArgsConstructor         // generates constructor with all fields
@Builder
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "amount")
    private long amount;

    @Column(name = "stripe_id")
    private String stripeId;

    @Column(name = "stripe_url", columnDefinition = "TEXT")
    private String stripeUrl;

    @Column(name = "status")
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Automatically sets the timestamp when you save it
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

}
