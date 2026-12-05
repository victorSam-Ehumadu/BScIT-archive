// Base Abstract Class (Provided in problem)
abstract class Vehicle {
    protected String plateNumber;
    protected String brand;
    protected double baseRentalRate;
    protected boolean isRented;
    protected int maintenanceCount;

    public Vehicle(String plateNumber, String brand, double baseRentalRate) {
        this.plateNumber = plateNumber;
        this.brand = brand;
        this.baseRentalRate = baseRentalRate;
        this.isRented = false;
        this.maintenanceCount = 0;
    }

    public abstract double calculateRentalCost(int days);
    public abstract boolean isAvailableForRental();
    public abstract int calculateBonusPoints(int days);

    public void rentVehicle() {
        if (!isAvailableForRental()) {
            System.out.println("Vehicle " + plateNumber + " is not available for rental.");
        } else {
            this.isRented = true;
            System.out.println("Vehicle " + plateNumber + " has been successfully rented.");
        }
    }

    public void returnVehicle() {
        this.isRented = false;
        this.maintenanceCount++;
        System.out.println("Vehicle " + plateNumber + " returned. Maintenance count: " + maintenanceCount);
    }
}

// 1. Class Car extending Vehicle
class Car extends Vehicle {
    // 2. Attribute
    private int numberOfSeats;

    // 3. Constructor
    public Car(String plateNumber, String brand, Double baseRentalRate, Integer numberOfSeats) {
        super(plateNumber, brand, baseRentalRate);
        this.numberOfSeats = numberOfSeats;
    }

    // 4a. Calculate rental cost (10% discount if days > 7)
    @Override
    public double calculateRentalCost(int days) {
        double cost = baseRentalRate * days;
        if (days > 7) {
            cost *= 0.90; // 10% discount
        }
        return cost;
    }

    // 4b. Available if not rented AND maintenanceCount < 5
    @Override
    public boolean isAvailableForRental() {
        return !isRented && maintenanceCount < 5;
    }

    // 4c. Calculate bonus points: 1 point per day + 5 bonus points if days > 5
    @Override
    public int calculateBonusPoints(int days) {
        int points = days;
        if (days > 5) {
            points += 5;
        }
        return points;
    }

    // 5. Override toString()
    @Override
    public String toString() {
        return "Car [Plate: " + plateNumber + ", Brand: " + brand + ", Rate: R" + baseRentalRate +
               ", Seats: " + numberOfSeats + ", Available: " + isAvailableForRental() + "]";
    }
}

// 6. Class Truck extending Vehicle
class Truck extends Vehicle {
    // 7. Attribute
    private double loadCapacity;

    // 8. Constructor
    public Truck(String plateNumber, String brand, double baseRentalRate, double loadCapacity) {
        super(plateNumber, brand, baseRentalRate);
        this.loadCapacity = loadCapacity;
    }

    // 9a. Calculate rental cost
    @Override
    public double calculateRentalCost(int days) {
        double baseCost = baseRentalRate * days;
        double extraFee = loadCapacity * 50;
        return baseCost + extraFee;
    }

    // 9b. Available if not rented AND maintenanceCount < 3
    @Override
    public boolean isAvailableForRental() {
        return !isRented && maintenanceCount < 3;
    }

    // 9c. Calculate bonus points: 2 points per day + 10 bonus points if days > 3
    @Override
    public int calculateBonusPoints(int days) {
        int points = days * 2;
        if (days > 3) {
            points += 10;
        }
        return points;
    }

    // 10. Override toString()
    @Override
    public String toString() {
        return "Truck [Plate: " + plateNumber + ", Brand: " + brand + ", Rate: R" + baseRentalRate +
               ", Load Capacity: " + loadCapacity + " tons, Available: " + isAvailableForRental() + "]";
    }
}

// Test Class
public class VehicleRentalSystem {
    public static void main(String[] args) {
        // 1. Create one Car and one Truck
        Car car = new Car("CA-1234", "Toyota Corolla", 350.00, 5);
        Truck truck = new Truck("ND-5678", "Isuzu NPR", 800.00, 4.5);

        System.out.println("=== Initial Vehicle Details ===");
        System.out.println(car);
        System.out.println(truck);
        System.out.println();

        // 2. Testing Operations
        System.out.println("=== Testing Car Operations ===");
        car.rentVehicle();
        System.out.println("Rental Cost (8 days): R" + car.calculateRentalCost(8));
        System.out.println("Bonus Points Earned: " + car.calculateBonusPoints(8));
        car.returnVehicle();

        System.out.println("\n=== Testing Truck Operations ===");
        truck.rentVehicle();
        System.out.println("Rental Cost (4 days): R" + truck.calculateRentalCost(4));
        System.out.println("Bonus Points Earned: " + truck.calculateBonusPoints(4));
        truck.returnVehicle();
    }
}