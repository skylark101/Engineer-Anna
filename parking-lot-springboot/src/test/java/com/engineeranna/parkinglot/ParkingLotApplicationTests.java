package com.engineeranna.parkinglot;
import com.engineeranna.parkinglot.domain.*;
import com.engineeranna.parkinglot.pricing.HourlyPricingStrategy;
import com.engineeranna.parkinglot.service.ParkingLot;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class ParkingLotApplicationTests {
 private ParkingLot lot; private final Instant start=Instant.parse("2026-12-10T04:00:00Z");
 @BeforeEach void setup(){
  lot=new ParkingLot(List.of(new ParkingLevel("L1",List.of(
   new ParkingSpot("M1",SpotType.MOTORCYCLE),new ParkingSpot("C1",SpotType.COMPACT),new ParkingSpot("L1",SpotType.LARGE)))),
   new HourlyPricingStrategy());
 }
 @Test void carGetsFirstCompatibleSpot(){
  ParkingTicket t=lot.park(new Vehicle("UP32AB1234",VehicleType.CAR),start);
  assertEquals("C1",t.getSpot().getId());assertEquals(TicketStatus.ACTIVE,t.getStatus());
 }
 @Test void exitRoundsUpAndReleasesSpot(){
  ParkingTicket t=lot.park(new Vehicle("UP32AB1234",VehicleType.CAR),start);
  assertEquals(120,lot.unpark(t.getId(),start.plusSeconds(2*3600+600)));
  assertEquals(TicketStatus.CLOSED,t.getStatus());assertTrue(t.getSpot().isAvailable());
 }
 @Test void truckCannotUseOnlyCompactSpot(){
  ParkingLot compactOnly=new ParkingLot(List.of(new ParkingLevel("L1",List.of(new ParkingSpot("C1",SpotType.COMPACT)))),new HourlyPricingStrategy());
  assertThrows(IllegalStateException.class,()->compactOnly.park(new Vehicle("UP32TR1234",VehicleType.TRUCK),start));
 }
 @Test void closedTicketCannotBeUsedAgain(){
  ParkingTicket t=lot.park(new Vehicle("UP32AB1234",VehicleType.CAR),start);
  lot.unpark(t.getId(),start.plusSeconds(3600));
  assertThrows(IllegalStateException.class,()->lot.unpark(t.getId(),start.plusSeconds(7200)));
 }
}
