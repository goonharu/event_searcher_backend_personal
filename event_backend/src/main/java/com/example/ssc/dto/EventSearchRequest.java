package com.example.ssc.dto;

import lombok.Data;


@Data
public class EventSearchRequest {
    private String name;      // optional text search
    private String city;      // filter for location
    private String country;
}
