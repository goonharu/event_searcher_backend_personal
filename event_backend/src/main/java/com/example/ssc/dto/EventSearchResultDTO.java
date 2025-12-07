package com.example.ssc.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventSearchResultDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime startDate;

    private String city;
    private String country;

    private int maxSeats;
    private long bookedSeats;
}
