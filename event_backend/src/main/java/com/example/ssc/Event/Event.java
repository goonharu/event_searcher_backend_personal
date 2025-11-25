package com.example.ssc.Event;

import com.example.ssc.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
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
    private String name;
    private String description;
    private LocalDate startDate;
    private Integer maxSeats;
//    private List<String> seatTypes;
//    private List<Integer> prices;
//    private seatCategory seatCategory;

    @ManyToOne
    @JoinColumn(name = "user_id") //adds column to the table
    private User user;
}
