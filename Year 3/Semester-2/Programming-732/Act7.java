// Import Swing library for GUI components like JFrame, JComboBox, JLabel, JTabbedPane, etc.
import javax.swing.*;
import java.awt.*;      // For layout managers
import java.awt.event.*; // For event handling (listening to combo box changes)

public class Act7 {

    public static void main(String[] args) {
        // Always run Swing GUI code on the Event Dispatch Thread for safety
        SwingUtilities.invokeLater(() -> {
            // Create the main application window (JFrame) with a title
            JFrame frame = new JFrame("ComboBox and TabbedPane Example");


            // Use BorderLayout so we can arrange components (top, center, bottom)
            frame.setLayout(new BorderLayout());

            // Exit the program when this window is closed
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // =================================================================================
            // PART A: COMBO BOX
            // =================================================================================

            // ======================= COMBO BOX & ARRAY EXPLANATION =======================

            // 1. Create an array of Strings to hold the list of countries
            //    - Syntax: DataType[] arrayName = {value1, value2, value3, ...};
            //    - Here, DataType = String, arrayName = countries
            //    - Curly braces { } are used to directly initialize the array with values
            String[] countries = {"South Africa", "India", "Brazil"};

            // 2. Create a JComboBox using the array
            //    - JComboBox is a Swing component that displays a dropdown list
            //    - The <String> type specifies that this combo box will hold String items
            //    - Passing 'countries' array to the constructor automatically adds each country as a selectable item
            JComboBox<String> countryComboBox = new JComboBox<>(countries);

            // 3. Create a JLabel to display the selected country
           //    - JLabel is used for showing text or simple messages in the GUI
           //    - Initially, it shows a default instruction
            JLabel selectedLabel = new JLabel("Select a country from the dropdown");


            // Add an ActionListener to handle when the user selects a new country
            countryComboBox.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Get the selected item from the combo box
                    String selectedCountry = (String) countryComboBox.getSelectedItem();
                    // Update the label text
                    selectedLabel.setText("Selected Country: " + selectedCountry);
                }
            });

            // Create a panel to hold the combo box and label together (optional)
            JPanel comboPanel = new JPanel();
            comboPanel.setLayout(new FlowLayout()); // Simple left-to-right layout
            comboPanel.add(new JLabel("Choose Country: "));
            comboPanel.add(countryComboBox);
            comboPanel.add(selectedLabel);

            // Add this combo panel to the TOP of the frame
            frame.add(comboPanel, BorderLayout.NORTH);

            // =================================================================================
            // PART B: TABBED PANE
            // =================================================================================

            // Create a JTabbedPane to organize multiple tabs
            JTabbedPane tabbedPane = new JTabbedPane();

            // Create simple content for each tab
            JPanel homePanel = new JPanel();
            homePanel.add(new JLabel("Welcome to the Home tab!"));

            JPanel profilePanel = new JPanel();
            profilePanel.add(new JLabel("This is your Profile tab."));

            JPanel settingsPanel = new JPanel();
            settingsPanel.add(new JLabel("Settings tab - adjust preferences here."));

            // Add panels to the tabbedPane with titles
            tabbedPane.addTab("Home", homePanel);
            tabbedPane.addTab("Profile", profilePanel);
            tabbedPane.addTab("Settings", settingsPanel);

            // Add the tabbedPane to the CENTER of the frame
            frame.add(tabbedPane, BorderLayout.CENTER);

            // =================================================================================
            // FINALIZE FRAME
            // =================================================================================

            // Set the window size
            frame.setSize(500, 300);

            // Position the window in the center of the screen
            frame.setLocationRelativeTo(null);

            // Make the window visible
            frame.setVisible(true);
        });
    }
}
