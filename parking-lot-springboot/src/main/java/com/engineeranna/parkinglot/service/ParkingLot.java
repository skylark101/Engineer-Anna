package com.engineeranna.parkinglot.service;

import com.engineeranna.parkinglot.domain.*;
import com.engineeranna.parkinglot.pricing.PricingStrategy;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class ParkingLot {
    private final List<ParkingLevel> levels;
    private final Map<String, ParkingTicket> tickets = new LinkedHashMap<>();
    private final PricingStrategy pricingStrategy;

    public ParkingLot(List<ParkingLevel> levels, PricingStrategy pricingStrategy) {
        this.levels = new ArrayList<>(levels);
        this.pricingStrategy = pricingStrategy;
    }

    public synchronized ParkingTicket park(Vehicle vehicle, Instant now) {
        boolean duplicate = tickets.values().stream().anyMatch(t -> t.getStatus() == TicketStatus.ACTIVE &&
                t.getVehicle().getRegistrationNumber().equalsIgnoreCase(vehicle.getRegistrationNumber()));
        if (duplicate) throw new IllegalStateException("Vehicle is already parked");
        ParkingSpot spot = levels.stream().map(l -> l.findAvailableSpot(vehicle)).flatMap(Optional::stream)
                .findFirst().orElseThrow(() -> new IllegalStateException("No compatible spot available"));
        spot.park(vehicle);
        ParkingTicket ticket = new ParkingTicket(UUID.randomUUID().toString(), vehicle, spot, now);
        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    public synchronized long unpark(String id, Instant now) {
        ParkingTicket t = tickets.get(id);
        if (t == null) throw new NoSuchElementException("Ticket not found");
        if (t.getStatus() != TicketStatus.ACTIVE) throw new IllegalStateException("Ticket is already closed");
        long fee = pricingStrategy.calculateFee(t, now);
        t.close(now, fee);
        t.getSpot().release();
        return fee;
    }

    public synchronized ParkingTicket getTicket(String id) {
        ParkingTicket t = tickets.get(id);
        if (t == null) throw new NoSuchElementException("Ticket not found");
        return t;
    }

    public synchronized List<Map<String, Object>> availability() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ParkingLevel l : levels)
            for (ParkingSpot s : l.getSpots()) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("levelId", l.getId());
                r.put("spotId", s.getId());
                r.put("spotType", s.getType());
                r.put("available", s.isAvailable());
                r.put("vehicleRegistration", s.getParkedVehicle() == null ? null : s.getParkedVehicle().getRegistrationNumber());
                rows.add(r);
            }
        return rows;
    }
}
