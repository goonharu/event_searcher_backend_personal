package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.model.Transaction;
import com.example.ssc.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "event_section_price")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventSectionPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "section_id", nullable = false)
    private String sectionId;

    @Column(nullable = false)
    private Integer price;
}