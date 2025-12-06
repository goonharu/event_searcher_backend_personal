package com.example.ssc.Event;

import com.example.ssc.model.User;
import com.example.ssc.stage.Stages;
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

    @ManyToOne
    @JoinColumn(name = "stage_id")
    private Stages stage;

    private Integer maxSeats;

    @ManyToOne
    @JoinColumn(name = "user_id") //adds column to the table
    private User user;
}
