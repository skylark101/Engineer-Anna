package com.engineeranna.parkinglot.pricing;

import com.engineeranna.parkinglot.domain.ParkingTicket;

import java.time.Instant;

public interface PricingStrategy {
    long calculateFee(ParkingTicket ticket, Instant exitTime);
}
