package com.example.ssc.stage;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "locations")
@Data                       // generates getters, setters, toString, equals, hashcode
@NoArgsConstructor          // generates empty constructor
@AllArgsConstructor         // generates constructor with all fields
@Builder
public class Stages {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String fileName;

    private Integer maxSeats;

    private String city;
    private String country;
    private String description;

}
