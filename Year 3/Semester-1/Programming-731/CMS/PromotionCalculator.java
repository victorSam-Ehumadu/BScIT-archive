public class PromotionCalculator {
    public static void main(String[] args) {
        // 1. Store exactly 6 item prices in an array
        double[] itemPrices = {19.99, 5.50, 12.00, 45.99, 8.25, 10.00};
        double totalCost = 0;

        // 2. Calculate total cost using a loop
        for (double price : itemPrices) {
            totalCost += price;
        }

        // 3. Apply a 10% discount
        double discountRate = 0.10;
        double discountAmount = totalCost * discountRate;
        double finalCost = totalCost - discountAmount;

        // Output results
        System.out.println("Subtotal: $" + String.format("%.2f", totalCost));
        System.out.println("10% Discount: -$" + String.format("%.2f", discountAmount));
        System.out.println("Total Cost: $" + String.format("%.2f", finalCost));
    }
}
