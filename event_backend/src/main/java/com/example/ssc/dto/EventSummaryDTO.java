package com.example.ssc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EventSummaryDTO {
    private long id;
    private String name;
    private String description;
    private String startDate;
    private int maxSeats;
    private long bookedSeats;
    private double popularityRatio;
    private String city;
    private String country;

}
