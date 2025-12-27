package com.example.airticket.repository;

import com.example.airticket.entity.Order;
import com.example.airticket.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUser(User user, Pageable pageable);
    
    List<Order> findByUser(User user);
    
    @Query("SELECT o FROM Order o JOIN o.user u JOIN o.flight f WHERE " +
           "(:username IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%'))) AND " +
           "(:flightNumber IS NULL OR LOWER(f.flightNumber) LIKE LOWER(CONCAT('%', :flightNumber, '%')))")
    Page<Order> findByUserUsernameContainingAndFlightFlightNumberContaining(
            @Param("username") String username,
            @Param("flightNumber") String flightNumber,
            Pageable pageable);
}