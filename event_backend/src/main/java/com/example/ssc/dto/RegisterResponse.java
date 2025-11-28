package com.example.ssc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterResponse {
    private int user_id;
    private String name;
    private String email;
    private String phone;
}
