# Engineer Anna — Parking Lot LLD (Spring Boot)

Java 17 + Spring Boot 3.4.5. In-memory teaching project; no database.

## Run
`mvn spring-boot:run`

## APIs
Park:
`curl -X POST http://localhost:8080/api/parking/park -H "Content-Type: application/json" -d '{"registrationNumber":"UP32AB1234","vehicleType":"CAR"}'`

Unpark (use returned ticketId):
`curl -X POST http://localhost:8080/api/parking/unpark -H "Content-Type: application/json" -d '{"ticketId":"YOUR_TICKET_ID"}'`

Availability:
`curl http://localhost:8080/api/parking/availability`

Ticket:
`curl http://localhost:8080/api/parking/tickets/YOUR_TICKET_ID`

## Included concepts
- Composition: ParkingLot owns levels; levels own spots.
- Association/dependency: ParkingLot uses PricingStrategy; ticket references Vehicle and ParkingSpot.
- Strategy Pattern: PricingStrategy / HourlyPricingStrategy.
- First-fit spot allocation, vehicle compatibility, ticket lifecycle, fee calculation.
- Basic validation, REST controller and JUnit tests.

## Demo rules
BIKE -> MOTORCYCLE, COMPACT, LARGE; CAR -> COMPACT, LARGE; TRUCK -> LARGE.
Rates: BIKE ₹20/hour, CAR ₹40/hour, TRUCK ₹80/hour. Partial hours round up; minimum one hour.
The demo is single-process and in-memory. It is not production concurrency/persistence/payment handling.
