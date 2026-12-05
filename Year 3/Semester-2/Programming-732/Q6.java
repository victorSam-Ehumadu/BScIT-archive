import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

public class Q6 {

    public static void main(String[] args) {
        
        // create the frame
        JFrame frame = new JFrame("Check out");
        // frame size
        frame.setSize(600, 550);
        // Centre frame on screen
        frame.setLocationRelativeTo(null);

        // custom method created for the panel
        JPanel panel = createPanel();

        // close application when user closes the frame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // add the panel to the frame
        frame.add(panel);

        // make the frame visible
        frame.setVisible(true);
    }

    private static JPanel createPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(15, 1));

        String[] items = {"Adidas Shirt", "Nike Shoes", "Gucci Flip Flops", "Prada Hand Bag"};
        JComboBox<String> comboBox = new JComboBox<>(items);

        SpinnerModel numbModel = new SpinnerNumberModel(1, 0, 5, 1);
        JSpinner quantity = new JSpinner(numbModel);
        
        JRadioButton standard = new JRadioButton("Standard Shipping");
        JRadioButton express = new JRadioButton("Express Shipping");

        ButtonGroup ShippingGroup = new ButtonGroup();
        ShippingGroup.add(standard);
        ShippingGroup.add(express);
        standard.setSelected(true);

        JLabel priceLabel = new JLabel("Price: R0.00");

        // Reusable block of code to update the price label based on current selections
        Runnable updatePrice = () -> {
            String selectedItem = (String) comboBox.getSelectedItem();
            int qty = (Integer) quantity.getValue();
            double price = 0.00;

            if (selectedItem != null) {
                switch (selectedItem) {
                    case "Adidas Shirt": price = 299.99; break;
                    case "Nike Shoes": price = 1899.99; break;
                    case "Gucci Flip Flops": price = 12399.99; break;
                    case "Prada Hand Bag": price = 15999.99; break;
                }
            }
            priceLabel.setText(String.format("Price: R%.2f", price * qty));
        };

        comboBox.addActionListener(e -> updatePrice.run());
        quantity.addChangeListener(e -> updatePrice.run());
        comboBox.setSelectedIndex(0);

        JButton addItem = new JButton("Add Item to Cart");

        String[] columns = {"Items", "Quantity", "Price"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        
        addItem.addActionListener(e -> {
            String selectedItem = (String) comboBox.getSelectedItem();
            int qty = (Integer) quantity.getValue();
            double price = 0.00;
            
            switch (selectedItem) {
                case "Adidas Shirt": price = 299.99; break;
                case "Nike Shoes": price = 1899.99; break;
                case "Gucci Flip Flops": price = 12399.99; break;
                case "Prada Hand Bag": price = 15999.99; break;
            }

            double totalRowPrice = price * qty;
            
            // Add the new row to the table model
            tableModel.addRow(new Object[]{selectedItem, qty, totalRowPrice});
        });

        JButton checkOut = new JButton("Proceed to Check Out!");
        JLabel totalPriceLabel = new JLabel();
        JLabel itemNameLabel = new JLabel();
        JLabel itemQuantityLabel = new JLabel();
        JLabel itemPriceLabel = new JLabel();

        checkOut.addActionListener(e -> {
            double totalPrice = 0.00;
            
            // StringBuilders to accumulate all items into lists
            StringBuilder namesList = new StringBuilder("Items: ");
            StringBuilder qtyList = new StringBuilder("Quantities: ");
            StringBuilder priceList = new StringBuilder("Prices: ");

            // Single loop starting at row 0 to grab all data cleanly
            for (int row = 0; row < table.getRowCount(); row++) {
                
                Object nameVal = table.getValueAt(row, 0);
                Object qtyVal = table.getValueAt(row, 1);
                Object priceVal = table.getValueAt(row, 2);

                if (priceVal != null && nameVal != null && qtyVal != null) {
                    // Add to total
                    double numericValue = Double.parseDouble(priceVal.toString());
                    totalPrice += numericValue;

                    // Append to lists
                    namesList.append(nameVal.toString()).append(" | ");
                    qtyList.append(qtyVal.toString()).append(" | ");
                    priceList.append("R").append(priceVal.toString()).append(" | ");
                }
            }

            // Update all labels at once after the loop finishes
            itemNameLabel.setText(namesList.toString());
            itemQuantityLabel.setText(qtyList.toString());
            itemPriceLabel.setText(priceList.toString());
            totalPriceLabel.setText(String.format("Total Price of Your Cart: R%.2f", totalPrice));

            // Fulfill CA Scope requirement: Add JOptionPane summary message
            String summaryMessage = "Order Summary:\n" + namesList.toString() + "\nTotal: R" + String.format("%.2f", totalPrice);
            JOptionPane.showMessageDialog(panel, summaryMessage);
        });

        // Add components to the panel
        panel.add(new JLabel("Item:"));
        panel.add(comboBox);
        panel.add(new JLabel("Qty:"));
        panel.add(quantity);
        panel.add(priceLabel);
        panel.add(addItem);
        panel.add(scrollPane);
        panel.add(new JLabel("Delivery Type:"));
        panel.add(standard);
        panel.add(express);
        panel.add(checkOut);
        panel.add(itemNameLabel);
        panel.add(itemQuantityLabel);
        panel.add(itemPriceLabel);
        panel.add(totalPriceLabel);

        return panel;
    }
}