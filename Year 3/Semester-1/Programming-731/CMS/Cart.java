import java.util.ArrayList;

public class Cart {

    // Declare an ArrayList to store product names
    private ArrayList<String> products;

    // Constructor
    public Cart() {
        products = new ArrayList<String>();
    }

    // Method to add a product
    public void addProduct(String product) {
        products.add(product);
    }

    // Method to display all products
    public void displayProducts() {
        for (String product : products) {
            System.out.println(product);
        }
    }
}