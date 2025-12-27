package com.example.airticket.dto;

import com.example.airticket.entity.Order;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderDto {
    private Long id;
    private Long userId;
    private Long flightId;
    private String seatNumber;
    private Order.OrderStatus orderStatus;
    private LocalDateTime createdAt;
    private FlightDto flight;
}