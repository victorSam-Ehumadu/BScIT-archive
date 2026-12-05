import javax.swing.*;
import java.awt.*;

public class Q4 {
    public static void main(String[] args) {

        JFrame frame = new JFrame("Calculator");

        // frame size
        frame.setSize(300, 300);

        // Center the frame on the screen
        frame.setLocationRelativeTo(null);

        // closing the application
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // create a panel (fixed spelling)
        JPanel panel = createPanel();

        // add panel to frame
        frame.add(panel);

        // make visible
        frame.setVisible(true);
    }

    // Fixed spelling and added missing return type layout
    private static JPanel createPanel() {
        JPanel panel = new JPanel(new FlowLayout());

        JLabel label_1 = new JLabel("Enter the first number:");
        JLabel label_2 = new JLabel("Enter the second number:");

        // Added column width so the fields are visible
        JTextField num1 = new JTextField(10);
        JTextField num2 = new JTextField(10);

        JButton calculateButton = new JButton("Calculate");
        JLabel answer = new JLabel("Answer: ");

        calculateButton.addActionListener(e -> {
            
            String enteredText1 = num1.getText();
            String enteredText2 = num2.getText();

            try {
                Double enteredNum1 = Double.parseDouble(enteredText1.trim());
                Double enteredNum2 = Double.parseDouble(enteredText2.trim());


                if (enteredNum1 != null && enteredNum2 != null) {
                    // Fixed: Added %.2f to format and display the calculated double value
                    answer.setText(String.format("Answer: %.2f", enteredNum1 + enteredNum2));
                    answer.setForeground(Color.green);
                }

            } catch (NumberFormatException ex) { // Changed 'e' to 'ex' to avoid conflict
                answer.setText("Invalid number format");
                answer.setForeground(Color.red);
            }
        });

        panel.add(label_1);
        panel.add(num1);
        panel.add(label_2);
        panel.add(num2);
        panel.add(calculateButton);
        panel.add(answer);

        // Added the missing return statement
        return panel; 
    }
}
