package com.engineeranna.parkinglot.api;

import com.engineeranna.parkinglot.domain.*;
import com.engineeranna.parkinglot.service.ParkingLot;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {
    private final ParkingLot lot;

    public ParkingController(ParkingLot lot) {
        this.lot = lot;
    }

    @PostMapping("/park")
    public ParkResponse park(@Valid @RequestBody ParkRequest request) {
        try {
            ParkingTicket t = lot.park(new Vehicle(request.registrationNumber(), request.vehicleType()), Instant.now());
            return new ParkResponse(t.getId(), t.getSpot().getId(), t.getSpot().getType(), t.getEntryTime(), t.getStatus());
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @PostMapping("/unpark")
    public UnparkResponse unpark(@Valid @RequestBody UnparkRequest request) {
        try {
            Instant exit = Instant.now();
            long fee = lot.unpark(request.ticketId(), exit);
            ParkingTicket t = lot.getTicket(request.ticketId());
            return new UnparkResponse(t.getId(), fee, "INR", t.getExitTime(), t.getStatus());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping("/availability")
    public List<Map<String, Object>> availability() {
        return lot.availability();
    }

    @GetMapping("/tickets/{id}")
    public TicketResponse ticket(@PathVariable String id) {
        try {
            ParkingTicket t = lot.getTicket(id);
            return new TicketResponse(t.getId(), t.getVehicle().getRegistrationNumber(),
                    t.getVehicle().getType(), t.getSpot().getId(), t.getEntryTime(), t.getExitTime(), t.getFeeInRupees(), t.getStatus());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    public record ParkRequest(@NotBlank String registrationNumber, @NotNull VehicleType vehicleType) {
    }

    public record UnparkRequest(@NotBlank String ticketId) {
    }

    public record ParkResponse(String ticketId, String spotId, SpotType spotType, Instant entryTime, TicketStatus status) {
    }

    public record UnparkResponse(String ticketId, long fee, String currency, Instant exitTime, TicketStatus status) {
    }

    public record TicketResponse(String ticketId, String registrationNumber, VehicleType vehicleType, String spotId,
                                 Instant entryTime, Instant exitTime, Long feeInRupees, TicketStatus status) {
    }
}
