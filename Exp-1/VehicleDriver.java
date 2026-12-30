public class VehicleDriver {
    public static void main(String[] args) {
        // Default constructor
        Vehicle v1 = new Vehicle();

        // Overloaded constructor: brand and model
        Vehicle v2 = new Vehicle("Toyota", "Corolla");

        // Overloaded constructor: brand, model and year
        Vehicle v3 = new Vehicle("Honda", "City", 2018);

        // Parameterised constructor: all fields
        Vehicle v4 = new Vehicle("Tata", "Nexon", 2024, 950000.0);

        System.out.println("=== Objects created with each constructor ===");
        System.out.println("Default:            " + v1);
        System.out.println("Brand and model:    " + v2);
        System.out.println("Brand, model, year: " + v3);
        System.out.println("All fields:         " + v4);

        // Using getters
        System.out.println("\n=== Details of v4 using getters ===");
        System.out.println("Brand: " + v4.getBrand());
        System.out.println("Model: " + v4.getModel());
        System.out.println("Year:  " + v4.getYear());
        System.out.println("Price: " + v4.getPrice());

        // Validation check: an invalid object is rejected
        System.out.println("\n=== Validation check ===");
        try {
            Vehicle invalid = new Vehicle("Ford", "Model T", 1800, 0.0);
            System.out.println(invalid);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
