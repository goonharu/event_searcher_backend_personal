//package com.example.ssc.Event;
//
//import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//@Entity
//@Table(name = "Seats")
//@Data                       // generates getters, setters, toString, equals, hashcode
//@NoArgsConstructor          // generates empty constructor
//@AllArgsConstructor         // generates constructor with all fields
//@Builder
//public class Seats {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private long id;
//    private String name;
//    private Integer price;
//    private Integer capacity;
//
//    @ManyToOne
//    @JoinColumn(name = "event_id") //adds column to the table
//    private Event event;
//
//    @ManyToOne
//    @JoinColumn(name = "category_id")
//    private SeatCategory category;
//}
