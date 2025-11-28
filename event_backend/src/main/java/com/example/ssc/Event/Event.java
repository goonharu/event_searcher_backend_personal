package com.example.ssc.Event;

import com.example.ssc.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "Events")
@Data                       // generates getters, setters, toString, equals, hashcode
@NoArgsConstructor          // generates empty constructor
@AllArgsConstructor         // generates constructor with all fields
@Builder
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true)
    private String name;

    private String description;
    private LocalDateTime startDate;
    private Integer maxSeats;
//    private List<String> seatTypes;
//    private List<Integer> prices;
//    private seatCategory seatCategory;

    @ManyToOne
    @JoinColumn(name = "user_id") //adds column to the table
    private User user;
}
