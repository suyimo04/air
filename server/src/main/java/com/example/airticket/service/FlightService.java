package com.example.airticket.service;

import com.example.airticket.dto.FlightDto;
import com.example.airticket.entity.Flight;
import com.example.airticket.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    public Page<FlightDto> getAllFlights(String departureCity, String arrivalCity, LocalDateTime departureTime, Pageable pageable) {
        Page<Flight> flights = flightRepository.findByDepartureCityAndArrivalCityAndDepartureTimeAfter(
                departureCity, arrivalCity, departureTime, pageable);
        
        return flights.map(this::convertToDto);
    }

    public FlightDto getFlightById(Long id) {
        Flight flight = flightRepository.findById(id).orElse(null);
        return flight != null ? convertToDto(flight) : null;
    }

    public FlightDto createFlight(Flight flight) {
        Flight savedFlight = flightRepository.save(flight);
        return convertToDto(savedFlight);
    }

    public FlightDto updateFlight(Long id, Flight flightDetails) {
        Flight flight = flightRepository.findById(id).orElse(null);
        if (flight != null) {
            flight.setFlightNumber(flightDetails.getFlightNumber());
            flight.setAirline(flightDetails.getAirline());
            flight.setDepartureCity(flightDetails.getDepartureCity());
            flight.setArrivalCity(flightDetails.getArrivalCity());
            flight.setDepartureTime(flightDetails.getDepartureTime());
            flight.setArrivalTime(flightDetails.getArrivalTime());
            flight.setPrice(flightDetails.getPrice());
            flight.setSeatsAvailable(flightDetails.getSeatsAvailable());
            
            Flight updatedFlight = flightRepository.save(flight);
            return convertToDto(updatedFlight);
        }
        return null;
    }

    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    public List<FlightDto> searchFlights(String departureCity, String arrivalCity, LocalDateTime departureTime) {
        List<Flight> flights = flightRepository.findByDepartureCityAndArrivalCityAndDepartureTimeAfter(
                departureCity, arrivalCity, departureTime);
        
        return flights.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private FlightDto convertToDto(Flight flight) {
        FlightDto dto = new FlightDto();
        dto.setId(flight.getId());
        dto.setFlightNumber(flight.getFlightNumber());
        dto.setAirline(flight.getAirline());
        dto.setDepartureCity(flight.getDepartureCity());
        dto.setArrivalCity(flight.getArrivalCity());
        dto.setDepartureTime(flight.getDepartureTime());
        dto.setArrivalTime(flight.getArrivalTime());
        dto.setPrice(flight.getPrice());
        dto.setSeatsAvailable(flight.getSeatsAvailable());
        return dto;
    }
}