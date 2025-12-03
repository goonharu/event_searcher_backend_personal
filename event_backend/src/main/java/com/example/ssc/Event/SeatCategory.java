package com.example.ssc.Event;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seat_category")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seatCatName;
    private int seatPrice;
    private int seatCount;

    @ManyToOne
    @JoinColumn(name="event_id")
    private Event event;
}