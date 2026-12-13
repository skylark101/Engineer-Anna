package com.engineeranna.parkinglot.config;

import com.engineeranna.parkinglot.domain.*;
import com.engineeranna.parkinglot.pricing.*;
import com.engineeranna.parkinglot.service.ParkingLot;
import org.springframework.context.annotation.*;

import java.util.List;

@Configuration
public class ParkingLotConfig {
    @Bean
    PricingStrategy pricingStrategy() {
        return new HourlyPricingStrategy();
    }

    @Bean
    ParkingLot parkingLot(PricingStrategy pricing) {
        ParkingLevel one = new ParkingLevel("LEVEL-1", List.of(
                new ParkingSpot("L1-M1", SpotType.MOTORCYCLE), new ParkingSpot("L1-M2", SpotType.MOTORCYCLE),
                new ParkingSpot("L1-C1", SpotType.COMPACT), new ParkingSpot("L1-C2", SpotType.COMPACT),
                new ParkingSpot("L1-L1", SpotType.LARGE)));
        ParkingLevel two = new ParkingLevel("LEVEL-2", List.of(
                new ParkingSpot("L2-C1", SpotType.COMPACT), new ParkingSpot("L2-L1", SpotType.LARGE), new ParkingSpot("L2-L2", SpotType.LARGE)));
        return new ParkingLot(List.of(one, two), pricing);
    }
}
