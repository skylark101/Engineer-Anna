package com.engineeranna.parkinglot.pricing;

import com.engineeranna.parkinglot.domain.*;

import java.time.*;

public class HourlyPricingStrategy implements PricingStrategy {
    public long calculateFee(ParkingTicket ticket, Instant exitTime) {
        if (exitTime.isBefore(ticket.getEntryTime())) throw new IllegalArgumentException("Exit before entry");
        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        long hours = Math.max(1, (minutes + 59) / 60);
        long rate = switch (ticket.getVehicle().getType()) {
            case BIKE -> 20;
            case CAR -> 40;
            case TRUCK -> 80;
        };
        return hours * rate;
    }
}
