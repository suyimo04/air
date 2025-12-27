package com.example.airticket.repository;

import com.example.airticket.entity.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    
    @Query("SELECT f FROM Flight f WHERE " +
           "(:departureCity IS NULL OR LOWER(f.departureCity) LIKE LOWER(CONCAT('%', :departureCity, '%'))) AND " +
           "(:arrivalCity IS NULL OR LOWER(f.arrivalCity) LIKE LOWER(CONCAT('%', :arrivalCity, '%'))) AND " +
           "(:departureTime IS NULL OR f.departureTime >= :departureTime)")
    Page<Flight> findByDepartureCityAndArrivalCityAndDepartureTimeAfter(
            @Param("departureCity") String departureCity,
            @Param("arrivalCity") String arrivalCity,
            @Param("departureTime") LocalDateTime departureTime,
            Pageable pageable);
    
    @Query("SELECT f FROM Flight f WHERE " +
           "LOWER(f.departureCity) LIKE LOWER(CONCAT('%', :departureCity, '%')) AND " +
           "LOWER(f.arrivalCity) LIKE LOWER(CONCAT('%', :arrivalCity, '%')) AND " +
           "f.departureTime >= :departureTime")
    List<Flight> findByDepartureCityAndArrivalCityAndDepartureTimeAfter(
            @Param("departureCity") String departureCity,
            @Param("arrivalCity") String arrivalCity,
            @Param("departureTime") LocalDateTime departureTime);
}