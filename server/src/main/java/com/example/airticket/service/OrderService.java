package com.example.airticket.service;

import com.example.airticket.dto.FlightDto;
import com.example.airticket.dto.OrderDto;
import com.example.airticket.entity.Order;
import com.example.airticket.entity.User;
import com.example.airticket.repository.OrderRepository;
import com.example.airticket.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final FlightRepository flightRepository;
    private final FlightService flightService;

    @Transactional
    public OrderDto createOrder(Long userId, Long flightId, String seatNumber) {
        // Get the flight
        com.example.airticket.entity.Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Check if there are available seats
        if (flight.getSeatsAvailable() <= 0) {
            throw new RuntimeException("No seats available for this flight");
        }

        // Create the order
        Order order = new Order();
        order.setUser(new com.example.airticket.entity.User());
        order.getUser().setId(userId);
        order.setFlight(flight);
        order.setSeatNumber(seatNumber);
        order.setOrderStatus(Order.OrderStatus.PENDING);

        Order savedOrder = orderRepository.save(order);

        // Decrease available seats
        flight.setSeatsAvailable(flight.getSeatsAvailable() - 1);
        flightRepository.save(flight);

        return convertToDto(savedOrder);
    }

    public Page<OrderDto> getUserOrders(User user, Pageable pageable) {
        Page<Order> orders = orderRepository.findByUser(user, pageable);
        return orders.map(this::convertToDto);
    }

    public List<OrderDto> getUserOrders(User user) {
        List<Order> orders = orderRepository.findByUser(user);
        return orders.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public OrderDto getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        return order != null ? convertToDto(order) : null;
    }

    @Transactional
    public OrderDto cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null && order.getOrderStatus() != Order.OrderStatus.CANCELLED) {
            // Increase available seats
            com.example.airticket.entity.Flight flight = order.getFlight();
            flight.setSeatsAvailable(flight.getSeatsAvailable() + 1);
            flightRepository.save(flight);

            order.setOrderStatus(Order.OrderStatus.CANCELLED);
            Order updatedOrder = orderRepository.save(order);
            return convertToDto(updatedOrder);
        }
        return null;
    }

    public Page<OrderDto> getAllOrders(String username, String flightNumber, Pageable pageable) {
        Page<Order> orders = orderRepository.findByUserUsernameContainingAndFlightFlightNumberContaining(
                username, flightNumber, pageable);
        return orders.map(this::convertToDto);
    }

    private OrderDto convertToDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setFlightId(order.getFlight().getId());
        dto.setSeatNumber(order.getSeatNumber());
        dto.setOrderStatus(order.getOrderStatus());
        dto.setCreatedAt(order.getCreatedAt());
        
        // Convert flight to DTO
        FlightDto flightDto = new FlightDto();
        flightDto.setId(order.getFlight().getId());
        flightDto.setFlightNumber(order.getFlight().getFlightNumber());
        flightDto.setAirline(order.getFlight().getAirline());
        flightDto.setDepartureCity(order.getFlight().getDepartureCity());
        flightDto.setArrivalCity(order.getFlight().getArrivalCity());
        flightDto.setDepartureTime(order.getFlight().getDepartureTime());
        flightDto.setArrivalTime(order.getFlight().getArrivalTime());
        flightDto.setPrice(order.getFlight().getPrice());
        flightDto.setSeatsAvailable(order.getFlight().getSeatsAvailable());
        
        dto.setFlight(flightDto);
        
        return dto;
    }
}