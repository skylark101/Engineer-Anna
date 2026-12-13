import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

    enum VehicleType { BIKE, CAR, TRUCK }
    enum SpotType { SMALL, MEDIUM, LARGE }
    enum TicketStatus { ACTIVE, CLOSED }

    static class Vehicle {
        private final String registrationNumber;
        private final VehicleType type;

        Vehicle(String registrationNumber, VehicleType type) {
            if (registrationNumber == null || registrationNumber.isBlank())
                throw new IllegalArgumentException("Registration number is required");
            this.registrationNumber = registrationNumber.trim().toUpperCase();
            this.type = Objects.requireNonNull(type);
        }
        String getRegistrationNumber() { return registrationNumber; }
        VehicleType getType() { return type; }
        public String toString() { return type + " [" + registrationNumber + "]"; }
    }

    static class ParkingSpot {
        private final String id;
        private final SpotType type;
        private Vehicle parkedVehicle;

        ParkingSpot(String id, SpotType type) {
            this.id = Objects.requireNonNull(id);
            this.type = Objects.requireNonNull(type);
        }
        boolean isAvailable() { return parkedVehicle == null; }
        String getId() { return id; }
        SpotType getType() { return type; }
        Vehicle getParkedVehicle() { return parkedVehicle; }

        boolean canFit(Vehicle vehicle) {
            return switch (vehicle.getType()) {
                case BIKE -> type == SpotType.MOTORCYCLE || type == SpotType.COMPACT || type == SpotType.LARGE;
                case CAR -> type == SpotType.COMPACT || type == SpotType.LARGE;
                case TRUCK -> type == SpotType.LARGE;
            };
        }
        void park(Vehicle vehicle) {
            if (!isAvailable()) throw new IllegalStateException("Spot " + id + " is occupied");
            if (!canFit(vehicle)) throw new IllegalArgumentException("Vehicle cannot fit in spot " + id);
            parkedVehicle = vehicle;
        }
        void release() {
            if (isAvailable()) throw new IllegalStateException("Spot " + id + " is already empty");
            parkedVehicle = null;
        }
    }

    static class ParkingLevel {
        private final String id;
        private final List<ParkingSpot> spots;

        ParkingLevel(String id, List<ParkingSpot> spots) {
            this.id = Objects.requireNonNull(id);
            this.spots = new ArrayList<>(spots);
        }
        String getId() { return id; }
        List<ParkingSpot> getSpots() { return Collections.unmodifiableList(spots); }

        Optional<ParkingSpot> findAvailableSpot(Vehicle vehicle) {
            return spots.stream()
                    .filter(ParkingSpot::isAvailable)
                    .filter(spot -> spot.canFit(vehicle))
                    .findFirst();
        }
    }

    static class ParkingTicket {
        private final String id;
        private final Vehicle vehicle;
        private final ParkingSpot spot;
        private final Instant entryTime;
        private Instant exitTime;
        private Long feeInRupees;
        private TicketStatus status = TicketStatus.ACTIVE;

        ParkingTicket(String id, Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
            this.id = Objects.requireNonNull(id);
            this.vehicle = Objects.requireNonNull(vehicle);
            this.spot = Objects.requireNonNull(spot);
            this.entryTime = Objects.requireNonNull(entryTime);
        }
        void close(Instant exitTime, long fee) {
            if (status != TicketStatus.ACTIVE) throw new IllegalStateException("Ticket is already closed");
            if (exitTime.isBefore(entryTime)) throw new IllegalArgumentException("Exit cannot be before entry");
            this.exitTime = exitTime;
            this.feeInRupees = fee;
            this.status = TicketStatus.CLOSED;
        }
        String getId() { return id; }
        Vehicle getVehicle() { return vehicle; }
        ParkingSpot getSpot() { return spot; }
        Instant getEntryTime() { return entryTime; }
        Instant getExitTime() { return exitTime; }
        Long getFeeInRupees() { return feeInRupees; }
        TicketStatus getStatus() { return status; }
    }

    // Strategy Pattern: fee calculation can be changed without changing ParkingLot.
    interface PricingStrategy {
        long calculateFee(ParkingTicket ticket, Instant exitTime);
    }

    static class HourlyPricingStrategy implements PricingStrategy {
        public long calculateFee(ParkingTicket ticket, Instant exitTime) {
            if (exitTime.isBefore(ticket.getEntryTime()))
                throw new IllegalArgumentException("Exit cannot be before entry");

            long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
            long billableHours = Math.max(1, (minutes + 59) / 60); // round up
            long rate = switch (ticket.getVehicle().getType()) {
                case BIKE -> 20;
                case CAR -> 40;
                case TRUCK -> 80;
            };
            return billableHours * rate;
        }
    }

    static class ParkingLot {
        private final String id;
        private final List<ParkingLevel> levels;
        private final Map<String, ParkingTicket> tickets = new LinkedHashMap<>();
        private final PricingStrategy pricingStrategy;

        ParkingLot(String id, List<ParkingLevel> levels, PricingStrategy pricingStrategy) {
            this.id = Objects.requireNonNull(id);
            this.levels = new ArrayList<>(levels);
            this.pricingStrategy = Objects.requireNonNull(pricingStrategy);
        }

        synchronized ParkingTicket park(Vehicle vehicle, Instant entryTime) {
            Objects.requireNonNull(vehicle);
            boolean alreadyParked = tickets.values().stream()
                    .anyMatch(t -> t.getStatus() == TicketStatus.ACTIVE
                            && t.getVehicle().getRegistrationNumber()
                            .equalsIgnoreCase(vehicle.getRegistrationNumber()));
            if (alreadyParked)
                throw new IllegalStateException("Vehicle is already parked: " + vehicle.getRegistrationNumber());

            ParkingSpot spot = levels.stream()
                    .map(level -> level.findAvailableSpot(vehicle))
                    .flatMap(Optional::stream)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No compatible spot available"));

            spot.park(vehicle);
            ParkingTicket ticket = new ParkingTicket(
                    UUID.randomUUID().toString(), vehicle, spot, entryTime);
            tickets.put(ticket.getId(), ticket);
            return ticket;
        }

        synchronized long unpark(String ticketId, Instant exitTime) {
            ParkingTicket ticket = tickets.get(ticketId);
            if (ticket == null) throw new NoSuchElementException("Ticket not found: " + ticketId);
            if (ticket.getStatus() != TicketStatus.ACTIVE)
                throw new IllegalStateException("Ticket is already closed");

            long fee = pricingStrategy.calculateFee(ticket, exitTime);
            ticket.close(exitTime, fee);
            ticket.getSpot().release();
            return fee;
        }

        synchronized ParkingTicket getTicket(String ticketId) {
            ParkingTicket ticket = tickets.get(ticketId);
            if (ticket == null) throw new NoSuchElementException("Ticket not found: " + ticketId);
            return ticket;
        }

        synchronized void printAvailability() {
            System.out.println("\n========== PARKING AVAILABILITY ==========");
            for (ParkingLevel level : levels) {
                System.out.println(level.getId() + ":");
                for (ParkingSpot spot : level.getSpots()) {
                    String state = spot.isAvailable() ? "AVAILABLE"
                            : "OCCUPIED by " + spot.getParkedVehicle().getRegistrationNumber();
                    System.out.printf("  %-8s | %-12s | %s%n", spot.getId(), spot.getType(), state);
                }
            }
            System.out.println("==========================================\n");
        }
        String getId() { return id; }
    }

    private static String format(Instant time) {
        return DateTimeFormatter.ISO_INSTANT.format(time);
    }

    private static void printTicket(ParkingTicket ticket) {
        System.out.println("\n----------- PARKING TICKET -----------");
        System.out.println("Ticket ID : " + ticket.getId());
        System.out.println("Vehicle   : " + ticket.getVehicle());
        System.out.println("Spot      : " + ticket.getSpot().getId());
        System.out.println("Spot Type : " + ticket.getSpot().getType());
        System.out.println("Entry     : " + format(ticket.getEntryTime()));
        System.out.println("Status    : " + ticket.getStatus());
        System.out.println("--------------------------------------");
    }

    private static void printReceipt(ParkingTicket ticket) {
        System.out.println("\n------------- EXIT RECEIPT ------------");
        System.out.println("Ticket ID : " + ticket.getId());
        System.out.println("Vehicle   : " + ticket.getVehicle());
        System.out.println("Spot      : " + ticket.getSpot().getId());
        System.out.println("Entry     : " + format(ticket.getEntryTime()));
        System.out.println("Exit      : " + format(ticket.getExitTime()));
        System.out.println("Fee       : Rs. " + ticket.getFeeInRupees());
        System.out.println("Status    : " + ticket.getStatus());
        System.out.println("---------------------------------------");
    }

    // Driver: creates the system and demonstrates all main operations.
    public static void main(String[] args) {
        System.out.println("\n===== ENGINEER ANNA: PARKING LOT LLD =====");

        ParkingLevel level1 = new ParkingLevel("LEVEL-1", List.of(
                new ParkingSpot("L1-M1", SpotType.SMALL),
                new ParkingSpot("L1-M2", SpotType.SMALL),
                new ParkingSpot("L1-C1", SpotType.MEDIUM),
                new ParkingSpot("L1-C2", SpotType.MEDIUM),
                new ParkingSpot("L1-L1", SpotType.LARGE)
        ));

        ParkingLevel level2 = new ParkingLevel("LEVEL-2", List.of(
                new ParkingSpot("L2-C1", SpotType.MEDIUM),
                new ParkingSpot("L2-L1", SpotType.LARGE),
                new ParkingSpot("L2-L2", SpotType.LARGE)
        ));

        PricingStrategy pricing = new HourlyPricingStrategy();
        ParkingLot lot = new ParkingLot("LUCKNOW-CENTRAL", List.of(level1, level2), pricing);

        System.out.println("Created parking lot: " + lot.getId());
        lot.printAvailability();

        // Fixed timestamps make the demo repeatable.
        Instant entry = Instant.parse("2026-12-14T04:00:00Z");
        Instant carExit = entry.plus(Duration.ofMinutes(130));

        // 1. Park a car. It skips small spots and gets the first medium spot.
        System.out.println("\nSCENARIO 1: PARK A CAR");
        Vehicle car = new Vehicle("UP32AB1234", VehicleType.CAR);
        ParkingTicket carTicket = lot.park(car, entry);
        printTicket(carTicket);
        lot.printAvailability();

        // 2. Park a bike.
        System.out.println("\nSCENARIO 2: PARK A BIKE");
        Vehicle bike = new Vehicle("UP32XY5678", VehicleType.BIKE);
        ParkingTicket bikeTicket = lot.park(bike, entry.plusSeconds(60));
        printTicket(bikeTicket);
        lot.printAvailability();

        // 3. Unpark car: 130 minutes rounds up to 3 hours; 3 * Rs. 40 = Rs. 120.
        System.out.println("\nSCENARIO 3: UNPARK THE CAR");
        long carFee = lot.unpark(carTicket.getId(), carExit);
        System.out.println("Car fee: Rs. " + carFee);
        printReceipt(lot.getTicket(carTicket.getId()));
        lot.printAvailability();

        // 4. A closed ticket cannot be used again.
        System.out.println("\nSCENARIO 4: REUSE A CLOSED TICKET");
        try {
            lot.unpark(carTicket.getId(), carExit.plusSeconds(3600));
        } catch (IllegalStateException ex) {
            System.out.println("Expected error: " + ex.getMessage());
        }

        // 5. A vehicle cannot have two active tickets.
        System.out.println("\nSCENARIO 5: DUPLICATE ACTIVE VEHICLE");
        try {
            lot.park(new Vehicle("UP32XY5678", VehicleType.BIKE), entry.plusSeconds(120));
        } catch (IllegalStateException ex) {
            System.out.println("Expected error: " + ex.getMessage());
        }

        // 6. Unpark bike: 90 minutes rounds up to 2 hours; 2 * Rs. 20 = Rs. 40.
        System.out.println("\nSCENARIO 6: UNPARK THE BIKE");
        long bikeFee = lot.unpark(bikeTicket.getId(), entry.plus(Duration.ofMinutes(90)));
        System.out.println("Bike fee: Rs. " + bikeFee);
        printReceipt(lot.getTicket(bikeTicket.getId()));

        // 7. Truck cannot fit in a medium spot. Demonstrate no compatible spot.
        System.out.println("\nSCENARIO 7: NO COMPATIBLE SPOT");
        ParkingLot mediumOnlyLot = new ParkingLot("COMPACT-ONLY",
                List.of(new ParkingLevel("ONLY-LEVEL",
                        List.of(new ParkingSpot("C-ONLY", SpotType.COMPACT)))),
                new HourlyPricingStrategy());
        try {
            mediumOnlyLot.park(new Vehicle("UP32TR9999", VehicleType.TRUCK), entry);
        } catch (IllegalStateException ex) {
            System.out.println("Expected error: " + ex.getMessage());
        }

        lot.printAvailability();
        System.out.println("===== DEMO COMPLETED =====");
    }
}
