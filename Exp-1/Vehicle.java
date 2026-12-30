public class Vehicle {
    private String brand;
    private String model;
    private int year;
    private double price;

    // 1. Default constructor: no arguments, uses fixed default values
    public Vehicle() {
        this("Generic", "Standard", 2020, 0.0);
    }

    // 2. Overloaded constructor: brand and model only
    public Vehicle(String brand, String model) {
        this(brand, model, 2020, 0.0);
    }

    // 3. Overloaded constructor: brand, model and year
    public Vehicle(String brand, String model, int year) {
        this(brand, model, year, 0.0);
    }

    // 4. Parameterised constructor: all fields, with validation
    public Vehicle(String brand, String model, int year, double price) {
        if (year < 1886) {
            throw new IllegalArgumentException("Year cannot be before 1886: " + year);
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative: " + price);
        }
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.price = price;
    }

    // Getters
    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("Vehicle[brand=%s, model=%s, year=%d, price=%.2f]",
                brand, model, year, price);
    }

    // Entry point: creates a few vehicles and prints them
    public static void main(String[] args) {
        Vehicle v1 = new Vehicle();
        System.out.println(v1);

        Vehicle v2 = new Vehicle("Toyota", "Corolla");
        System.out.println(v2);

        Vehicle v3 = new Vehicle("Honda", "City", 2018);
        System.out.println(v3);

        Vehicle v4 = new Vehicle("Maruti", "Swift", 2022, 650000.5);
        System.out.println(v4);

        try {
            new Vehicle("Ford", "Model T", 1800);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}