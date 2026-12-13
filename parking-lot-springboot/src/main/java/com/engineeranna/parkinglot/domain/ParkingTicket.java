package com.engineeranna.parkinglot.domain;

import java.time.Instant;

public class ParkingTicket {
    private final String id;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final Instant entryTime;
    private Instant exitTime;
    private Long feeInRupees;
    private TicketStatus status = TicketStatus.ACTIVE;

    public ParkingTicket(String id, Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
        this.id = id;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
    }

    public void close(Instant exit, long fee) {
        if (status != TicketStatus.ACTIVE) throw new IllegalStateException("Ticket is already closed");
        if (exit.isBefore(entryTime)) throw new IllegalArgumentException("Exit before entry");
        exitTime = exit;
        feeInRupees = fee;
        status = TicketStatus.CLOSED;
    }

    public String getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getSpot() {
        return spot;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public Long getFeeInRupees() {
        return feeInRupees;
    }

    public TicketStatus getStatus() {
        return status;
    }
}
