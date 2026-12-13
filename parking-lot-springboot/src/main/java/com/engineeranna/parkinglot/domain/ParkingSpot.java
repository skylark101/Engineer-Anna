package com.engineeranna.parkinglot.domain;

import java.util.Objects;

public class ParkingSpot {
    private final String id;
    private final SpotType type;
    private Vehicle parkedVehicle;

    public ParkingSpot(String id, SpotType type) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
    }

    public boolean isAvailable() {
        return parkedVehicle == null;
    }

    public String getId() {
        return id;
    }

    public SpotType getType() {
        return type;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    public boolean canFit(Vehicle v) {
        return switch (v.getType()) {
            case BIKE -> type == SpotType.MOTORCYCLE || type == SpotType.COMPACT || type == SpotType.LARGE;
            case CAR -> type == SpotType.COMPACT || type == SpotType.LARGE;
            case TRUCK -> type == SpotType.LARGE;
        };
    }

    public void park(Vehicle v) {
        if (!isAvailable()) throw new IllegalStateException("Spot is occupied");
        if (!canFit(v)) throw new IllegalArgumentException("Vehicle does not fit");
        parkedVehicle = v;
    }

    public void release() {
        if (isAvailable()) throw new IllegalStateException("Spot is already empty");
        parkedVehicle = null;
    }
}
