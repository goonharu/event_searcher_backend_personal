package com.example.ssc.stripe;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    private long userId;
    private long amount;
    private long quantity;
    private String name;
    private String currency;
}
