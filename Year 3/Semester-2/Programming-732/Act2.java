import javax.swing.*;
import java.awt.*; 
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Act2 {
    public static void main(String[] args) {
        
        JFrame frame = new JFrame("Greeting App");

        // close application
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // frame size
        frame.setSize(400, 200);

        // Centre frame on screen
        frame.setLocationRelativeTo(null);

        // custom method created for the panel
        JPanel panel = createPanel();

        frame.add(panel);

        // make the frame visible
        frame.setVisible(true);
    }

    private static JPanel createPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(230, 240, 255));

        Font labelFont = new Font("SansSerif", Font.BOLD, 14);

        // 1. Prompt Label
        JLabel nameLabel = new JLabel("Enter your name:");
        nameLabel.setFont(labelFont);
        nameLabel.setForeground(new Color(40, 40, 90));

        // 2. Text Field
        JTextField nameField = new JTextField(15);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // 3. Button
        JButton greetButton = new JButton("Greet!");
        greetButton.setFont(labelFont);
        greetButton.setBackground(new Color(100, 149, 237));
        greetButton.setForeground(Color.WHITE);
        greetButton.setFocusPainted(false);
        // Preferred padding/margins can be adjusted using Margin if needed:
        greetButton.setMargin(new Insets(5, 15, 5, 15)); 

        // 4. Greeting Output Label (centered text alignment)
        JLabel greetingLabel = new JLabel("", SwingConstants.CENTER);
        greetingLabel.setFont(labelFont);
        greetingLabel.setForeground(new Color(0, 102, 51));

        // Setup GridBag Layout Constraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Row 0: Prompt Label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(nameLabel, gbc);

        // Row 0: Text Field (fill horizontally so it fills its cell nicely)
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(nameField, gbc);

        // Row 1: Greet Button (Centered, Natural Width)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;       // Prevents stretching
        gbc.anchor = GridBagConstraints.CENTER;  // Centers inside the 2-column span
        panel.add(greetButton, gbc);

        // Row 2: Greeting Output Label (Spanning 2 columns)
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(greetingLabel, gbc);

        // Button Click Event Listener
        greetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    greetingLabel.setText("Hello, " + name + "!");
                } else {
                    greetingLabel.setText("Please enter your name!");
                }
            }
        });

        return panel;
    }
}