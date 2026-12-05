class Vehicle {
    protected String brand;
    
    public Vehicle(String brand){
        this.brand = brand;
    }

    public void displayVehicle() {
        System.out.println("Brand: " + brand); // Added missing semicolon
    }
}

class Car extends Vehicle {
    protected int numOfDoors;
    
    public Car(int numOfDoors, String brand){
        super(brand); // Correctly calls Vehicle constructor
        this.numOfDoors = numOfDoors;
    }
    
    // Added a display method to print Car specific details
    public void displayCar() {
        displayVehicle(); // Calls the parent method
        System.out.println("Number of Doors: " + numOfDoors);
    }
}

class SportsCar extends Car {
    protected int topSpeed;
    
    public SportsCar(int numOfDoors, String brand, int topSpeed){
        
        super(numOfDoors, brand); 
        this.topSpeed = topSpeed;
    }
    
    // Added a display method to print SportsCar specific details
    public void displaySportsCar() {
        displayCar(); // Calls the Car display method
        System.out.println("Top Speed: " + topSpeed + " km/h");
    }
}

// Added Main class to run and test your code
public class Car {
    public static void main(String[] args) {
        // Creating an instance of the subclass of the subclass
        SportsCar myFerrari = new SportsCar(2, "Ferrari", 350);
        
        // Print all details
        myFerrari.displaySportsCar();
    }
}
