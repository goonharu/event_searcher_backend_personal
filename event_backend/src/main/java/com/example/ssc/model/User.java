package com.example.ssc.model;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users")
@Data                       // generates getters, setters, toString, equals, hashcode
@NoArgsConstructor          // generates empty constructor
@AllArgsConstructor         // generates constructor with all fields
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer user_id;

    private String name;

    @Column(unique = true)
    private String email;

    private String phone;

    private String password_hash;
}
