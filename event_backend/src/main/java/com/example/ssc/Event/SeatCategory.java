package com.example.ssc.Event;

import jakarta.persistence.*;

@Entity
public class seatCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    String seatCatName;
    int seatPrice;
    int seatCount;

    @ManyToOne
    @JoinColumn(name="event_id")
    private Event event;
}