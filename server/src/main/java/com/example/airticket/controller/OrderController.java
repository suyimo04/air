package com.example.airticket.controller;

import com.example.airticket.dto.OrderDto;
import com.example.airticket.entity.User;
import com.example.airticket.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@RequestBody CreateOrderRequest request, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        OrderDto order = orderService.createOrder(user.getId(), request.getFlightId(), request.getSeatNumber());
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<?> getUserOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        User user = (User) authentication.getPrincipal();
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<OrderDto> orders = orderService.getUserOrders(user, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", orders.getContent());
        response.put("currentPage", orders.getNumber());
        response.put("totalItems", orders.getTotalElements());
        response.put("totalPages", orders.getTotalPages());
        response.put("size", orders.getSize());
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<OrderDto> cancelOrder(@PathVariable Long id, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        
        // Check if the order belongs to the current user
        OrderDto order = orderService.getOrderById(id);
        if (order == null || !order.getUserId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }
        
        OrderDto cancelledOrder = orderService.cancelOrder(id);
        if (cancelledOrder != null) {
            return ResponseEntity.ok(cancelledOrder);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Admin endpoints
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllOrders(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String flightNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<OrderDto> orders = orderService.getAllOrders(username, flightNumber, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", orders.getContent());
        response.put("currentPage", orders.getNumber());
        response.put("totalItems", orders.getTotalElements());
        response.put("totalPages", orders.getTotalPages());
        response.put("size", orders.getSize());
        
        return ResponseEntity.ok(response);
    }

    // Inner class for request body
    public static class CreateOrderRequest {
        private Long flightId;
        private String seatNumber;

        public Long getFlightId() {
            return flightId;
        }

        public void setFlightId(Long flightId) {
            this.flightId = flightId;
        }

        public String getSeatNumber() {
            return seatNumber;
        }

        public void setSeatNumber(String seatNumber) {
            this.seatNumber = seatNumber;
        }
    }
}