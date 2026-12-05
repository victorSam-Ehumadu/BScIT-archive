import javax.swing.*;
import java.awt.*;

public class DailyStepTrackerGUI extends JFrame{
    public static void main(String[] args) {

        try {

            // create main Jframe
            JFrame frame = new JFrame("Daily Step Tracker");

            // set layout
            frame.setLayout(new BorderLayout());

            //center the frame
            frame.setLocationRelativeTo(null);

            // set the size
            frame.setSize(500, 200);

            // set default close operation
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Create JLabel for "Steps:"
            JLabel steps = new JLabel("Steps:                     ");

            // Create JTextField 
            JTextField textField = new JTextField(6);

            // Create Add steps button
            JButton addSteps = new JButton("Add steps");

            // Create View summary button
            JButton summary = new JButton("View Summary");

            // Create text area
            JTextArea area = new JTextArea(40,40);

            // create scroll pane
            JScrollPane pane = new JScrollPane(area);

            // create a panel
            JPanel panel = new JPanel();

            // add all components to the panel
            panel.add(steps);
            panel.add(textField);
            panel.add(addSteps);
            panel.add(summary);
            panel.add(pane, BorderLayout.CENTER);

            frame.add(panel);

            // make frame visible
            frame.setVisible(true);

        } catch (Exception e) {
            System.out.println("GUI error: " + e.getMessage());
        }
    }
}
