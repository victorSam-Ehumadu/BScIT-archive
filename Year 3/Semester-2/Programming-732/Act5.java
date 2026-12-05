import javax.swing.*;      // Import Swing classes such as JFrame, JPanel, JCheckBox, JButton and JOptionPane.
import java.awt.*;         // Import AWT classes such as FlowLayout.

public class Act5 {

    //=========================================================
    // MAIN METHOD
    //=========================================================
    //
    // Program execution begins in the main() method.
    //
    // public  -> The method can be accessed from anywhere.
    // static  -> The method belongs to the class and can be
    //            called without creating an object.
    // void    -> The method does not return a value.
    // String[] args -> Stores command-line arguments.
    //
    public static void main(String[] args) {

        //=========================================================
        // CREATE THE MAIN WINDOW (JFRAME)
        //=========================================================
        //
        // JFrame is a CLASS that represents the application's
        // main window.
        //
        // frame is a REFERENCE VARIABLE that stores the address
        // of the JFrame OBJECT created using the new keyword.
        //
        JFrame frame = new JFrame("Languages Known");

        //=========================================================
        // CONFIGURE THE JFRAME
        //=========================================================

        // Set the width and height of the window.
        //
        // Syntax:
        // setSize(width, height)
        //
        // Measurements are in pixels.
        frame.setSize(420, 180);

        // Specify what should happen when the user clicks
        // the Close (X) button.
        //
        // EXIT_ON_CLOSE closes the application completely.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Position the window in the centre of the screen.
        frame.setLocationRelativeTo(null);

        //=========================================================
        // CREATE THE MAIN PANEL
        //=========================================================
        //
        // Call the custom createPanel() method.
        //
        // The completed JPanel is returned back
        // to the main() method.
        //
        JPanel panel = createPanel();

        //=========================================================
        // ADD THE PANEL TO THE FRAME
        //=========================================================

        frame.add(panel);

        //=========================================================
        // DISPLAY THE WINDOW
        //=========================================================

        // Display the JFrame.
        frame.setVisible(true);

    }

    //=========================================================
    // CUSTOM METHOD
    //=========================================================
    //
    // A METHOD is a reusable block of code that performs
    // a specific task.
    //
    // This method creates all GUI components,
    // registers the event handler and returns
    // the completed JPanel.
    //
    // Return Type:
    //
    // JPanel
    //
    private static JPanel createPanel() {

        //=========================================================
        // CREATE THE PANEL
        //=========================================================
        //
        // JPanel is a CONTAINER.
        //
        // Containers hold other GUI components.
        //
        JPanel panel = new JPanel();

        //=========================================================
        // SET THE LAYOUT MANAGER
        //=========================================================
        //
        // Every container uses a Layout Manager.
        //
        // FlowLayout arranges components from
        // left to right.
        //
        // If there is not enough horizontal space,
        // the components automatically move onto
        // the next line.
        //
        panel.setLayout(new FlowLayout());

        //=========================================================
        // CREATE THE CHECK BOXES
        //=========================================================
        //
        // JCheckBox allows the user to select
        // multiple options.
        //
        // Unlike JRadioButton, JCheckBoxes are
        // independent of one another.
        //
        // This means the user can select:
        //
        // • One option
        // • Multiple options
        // • All options
        // • No options
        //
        JCheckBox chkJava = new JCheckBox("Java");

        JCheckBox chkPython = new JCheckBox("Python");

        JCheckBox chkCpp = new JCheckBox("C++");

        JCheckBox chkJavaScript = new JCheckBox("JavaScript");

        //=========================================================
        // CREATE THE BUTTON
        //=========================================================

        // JButton creates a clickable button.
        JButton btnSubmit = new JButton("Submit");

        //=========================================================
        // ADD COMPONENTS TO THE PANEL
        //=========================================================

        panel.add(chkJava);

        panel.add(chkPython);

        panel.add(chkCpp);

        panel.add(chkJavaScript);

        panel.add(btnSubmit);

        //=========================================================
        // EVENT HANDLING
        //=========================================================
        //
        // Swing uses Event-Driven Programming.
        //
        // The application waits until the user
        // interacts with a component.
        //
        // addActionListener() registers an event
        // handler with the button.
        //
        // A lambda expression provides a shorter
        // and cleaner way of writing an ActionListener.
        //
        btnSubmit.addActionListener(e -> {

            //=====================================================
            // STORE THE SELECTED LANGUAGES
            //=====================================================
            //
            // Create an empty String that will store
            // all of the selected programming languages.
            //
            String selectedLanguages = "";

            //=====================================================
            // CHECK EACH CHECK BOX
            //=====================================================
            //
            // isSelected() returns:
            //
            // true  -> The check box is selected.
            // false -> The check box is not selected.
            //
            // Each check box is checked independently.
            // Unlike radio buttons, multiple conditions
            // can evaluate to true.
            //

            if (chkJava.isSelected()) {

                selectedLanguages += "Java\n";

            }

            if (chkPython.isSelected()) {

                selectedLanguages += "Python\n";

            }

            if (chkCpp.isSelected()) {

                selectedLanguages += "C++\n";

            }

            if (chkJavaScript.isSelected()) {

                selectedLanguages += "JavaScript\n";

            }

            //=====================================================
            // CHECK IF NO LANGUAGES WERE SELECTED
            //=====================================================
            //
            // isEmpty() checks whether the String
            // contains any characters.
            //
            // If no check boxes were selected,
            // the String will still be empty.
            //
            if (selectedLanguages.isEmpty()) {

                selectedLanguages = "No languages selected.";

            }

            //=====================================================
            // DISPLAY THE RESULTS
            //=====================================================
            //
            // JOptionPane.showMessageDialog()
            // displays a message dialog.
            //
            // Parameters:
            //
            // panel
            //      Parent component.
            //
            // message
            //      Information displayed in the dialog.
            //
            // title
            //      Dialog title.
            //
            // INFORMATION_MESSAGE
            //      Displays the information icon.
            //
            JOptionPane.showMessageDialog(
                    panel,
                    "Selected Languages:\n\n" + selectedLanguages,
                    "Languages Known",
                    JOptionPane.INFORMATION_MESSAGE);

        });

        //=========================================================
        // RETURN THE PANEL
        //=========================================================
        //
        // Return the completed JPanel back
        // to the main() method.
        //
        return panel;

    }

}