package com.example.ssc.Booking;

import com.example.ssc.Event.Event;
import com.example.ssc.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Ticket")
@Data                       // generates getters, setters, toString, equals, hashcode
@NoArgsConstructor          // generates empty constructor
@AllArgsConstructor         // generates constructor with all fields
@Builder
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String eventName;
    private String username;
    private String seat;

    @ManyToOne
    @JoinColumn(name = "event_id") //Creates Fk
    private Event event;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
