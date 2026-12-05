import javax.swing.*;
import java.awt.*;

public class Act6 {

    public static void main(String[] args) {

        // ==============================
        // FLOW LAYOUT FRAME
        // ==============================

        JFrame flowFrame = new JFrame("FlowLayout Frame");
        flowFrame.setSize(300, 150);
        flowFrame.setLocation(300, 100);
        flowFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Create the FlowLayout panel
        JPanel flowPanel = createFlowPanel();

        // Add the panel to the frame
        flowFrame.add(flowPanel);

        flowFrame.setVisible(true);


        // ==============================
        // BORDER LAYOUT FRAME
        // ==============================

        JFrame borderFrame = new JFrame("BorderLayout Frame");
        borderFrame.setSize(500, 250);
        borderFrame.setLocation(450, 100);
        borderFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Create the BorderLayout panel
        JPanel borderPanel = createBorderPanel();

        // Add the panel to the frame
        borderFrame.add(borderPanel);

        borderFrame.setVisible(true);


        // ==============================
        // GRID LAYOUT FRAME
        // ==============================

        JFrame gridFrame = new JFrame("GridLayout Frame");
        gridFrame.setSize(400, 300);
        gridFrame.setLocation(850, 100);
        gridFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Create the GridLayout panel
        JPanel gridPanel = createGridPanel();

        // Add the panel to the frame
        gridFrame.add(gridPanel);

        gridFrame.setVisible(true);
    }


    // ==================================================
    // METHOD 1: CREATE FLOWLAYOUT PANEL
    // ==================================================

    public static JPanel createFlowPanel() {

        // Create the panel
        JPanel panel = new JPanel();

        // Set the layout manager
        panel.setLayout(new FlowLayout());

        // Create GUI components
        JButton button1 = new JButton("Button 1");
        JButton button2 = new JButton("Button 2");
        JButton button3 = new JButton("Button 3");

        // Add components to the panel
        panel.add(button1);
        panel.add(button2);
        panel.add(button3);

        // Return the completed panel
        return panel;
    }


    // ==================================================
    // METHOD 2: CREATE BORDERLAYOUT PANEL
    // ==================================================

    public static JPanel createBorderPanel() {

        // Create the panel
        JPanel panel = new JPanel();

        // Set the layout manager
        panel.setLayout(new BorderLayout());

        // Create GUI components
        JButton northButton = new JButton("North");
        JButton southButton = new JButton("South");
        JButton eastButton = new JButton("East");
        JButton westButton = new JButton("West");
        JButton centerButton = new JButton("Center");

        // Add components to specific BorderLayout regions
        panel.add(northButton, BorderLayout.NORTH);
        panel.add(southButton, BorderLayout.SOUTH);
        panel.add(eastButton, BorderLayout.EAST);
        panel.add(westButton, BorderLayout.WEST);
        panel.add(centerButton, BorderLayout.CENTER);

        // Return the completed panel
        return panel;
    }


    // ==================================================
    // METHOD 3: CREATE GRIDLAYOUT PANEL
    // ==================================================

    public static JPanel createGridPanel() {

        // Create the panel
        JPanel panel = new JPanel();

        // Set GridLayout: 3 rows and 2 columns
        panel.setLayout(new GridLayout(3, 2));

        // Create GUI components
        JButton mathButton = new JButton("Math");
        JButton scienceButton = new JButton("Science");
        JButton historyButton = new JButton("History");
        JButton englishButton = new JButton("English");
        JButton egdButton = new JButton("EGD");
        JButton physicsButton = new JButton("Physics");

        // Add components to the panel
        panel.add(mathButton);
        panel.add(scienceButton);
        panel.add(historyButton);
        panel.add(englishButton);
        panel.add(egdButton);
        panel.add(physicsButton);

        // Return the completed panel
        return panel;
    }
}