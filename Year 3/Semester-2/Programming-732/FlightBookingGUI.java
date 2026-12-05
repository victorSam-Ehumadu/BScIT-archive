import javax.swing.*;
import java.awt.*;

public class FlightBookingGUI extends JFrame {
    
    public static void main(String[] args) {
        
        try {

            JFrame frame = new JFrame("Flight Booking (Demo)");

            frame.setLayout(new FlowLayout());

            frame.setSize(350, 270);

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JLabel domainName = new JLabel("Airline domain:");

            JLabel IPResult = new JLabel("IP Result");

            JTextField field = new JTextField(12);

            JButton resolveIP = new JButton("Resolve IP");

            JTextArea area = new JTextArea(1, 30);

            area.setLineWrap(true);
            area.setWrapStyleWord(true);

            JScrollPane pane = new JScrollPane(area);

            JPanel domainPanel = new JPanel();
            domainPanel.setLayout(new FlowLayout());

            domainPanel.add(domainName);
            domainPanel.add(field);
            domainPanel.add(resolveIP);

            JPanel seatPanel = new JPanel();
            
            JLabel selectSeat = new JLabel("Select your seat");

            JButton button1 = new JButton("Seat1A");
            button1.setMargin(new Insets(30, 20, 30, 20));

            JButton button2 = new JButton("Seat1B");
            button2.setMargin(new Insets(30, 20, 30, 20));

            JButton button3 = new JButton("Seat1C");
            button3.setMargin(new Insets(30, 20, 30, 20));

            resolveIP.addActionListener(e -> {

                String enteredText = field.getText().trim().toLowerCase();

                if (enteredText != null && enteredText.equals("flyair.co.za")) {
                    area.setText("Flyair.co.za --> 3.33.130.190");
                }

            });

            button1.addActionListener(e -> {
                JOptionPane.showMessageDialog(frame, "Seat 1A is reserved!", "Seat Confirmation", JOptionPane.INFORMATION_MESSAGE);
            });

            button2.addActionListener(e -> {
                JOptionPane.showMessageDialog(frame, "Seat 1B is reserved!", "Seat Confirmation", JOptionPane.INFORMATION_MESSAGE);
            });

            button3.addActionListener(e -> {
                JOptionPane.showMessageDialog(frame, "Seat 1C is reserved!", "Seat Confirmation", JOptionPane.INFORMATION_MESSAGE);
            });

            seatPanel.add(button1);
            seatPanel.add(button2);
            seatPanel.add(button3);

            frame.add(domainPanel);
            frame.add(IPResult);
            frame.add(pane);
            frame.add(selectSeat);
            frame.add(seatPanel);

            frame.setVisible(true);

        } catch (Exception e) {
            System.out.println("GUI error: " + e.getMessage());
        }

    }
}
