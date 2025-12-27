package com.example.airticket.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "flights")
@Data
public class Flight {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "flight_number", nullable = false, unique = true)
    private String flightNumber;
    
    private String airline;
    
    @Column(name = "departure_city")
    private String departureCity;
    
    @Column(name = "arrival_city")
    private String arrivalCity;
    
    @Column(name = "departure_time")
    private LocalDateTime departureTime;
    
    @Column(name = "arrival_time")
    private LocalDateTime arrivalTime;
    
    private BigDecimal price;
    
    @Column(name = "seats_available")
    private Integer seatsAvailable;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}