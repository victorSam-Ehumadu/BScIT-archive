import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        // classname objName = new className
        JFrame frame = new JFrame("My First Swing App");

        // frame becomes a reference variable
        frame.setSize(300,150);

        // centre
        frame.setLocationRelativeTo(null);

        // terminate frame on close using a predefined constant
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.add(createPanel());

        // make the frame visible
        frame.setVisible(true);

    }

    // private(needs to be accessible by the main class) + static + 
    private static JPanel createPanel() {

        // by default it uses flow layout, going from left to right. components flow to the next line when limit is reached.
        JPanel panel = new JPanel();

        JLabel label = new JLabel("Welcome to Swing!");

        JButton clickButton = new JButton("Click Me!");

        clickButton.addActionListener(e -> 
            {
                clickButton.setText("Clicked!");
                label.setText("You clicked the Button!");
            }
        );

        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(e -> 
            System.exit(0)
        );

        panel.add(label);
        panel.add(clickButton);
        panel.add(closeButton);

        return panel;
    }
}