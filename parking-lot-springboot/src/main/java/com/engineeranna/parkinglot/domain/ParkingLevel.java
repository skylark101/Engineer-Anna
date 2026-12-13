package com.engineeranna.parkinglot.domain;

import java.util.*;

public class ParkingLevel {
    private final String id;
    private final List<ParkingSpot> spots;

    public ParkingLevel(String id, List<ParkingSpot> spots) {
        this.id = id;
        this.spots = new ArrayList<>(spots);
    }

    public String getId() {
        return id;
    }

    public List<ParkingSpot> getSpots() {
        return List.copyOf(spots);
    }

    public Optional<ParkingSpot> findAvailableSpot(Vehicle v) {
        return spots.stream().filter(ParkingSpot::isAvailable).filter(s -> s.canFit(v)).findFirst();
    }
}
