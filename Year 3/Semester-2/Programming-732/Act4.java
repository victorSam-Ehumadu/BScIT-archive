import javax.swing.*;      // Import Swing classes such as JFrame, JPanel, JButton, JRadioButton, ButtonGroup and JOptionPane.
import java.awt.*;         // Import AWT classes such as FlowLayout.

public class Act4 {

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
        JFrame frame = new JFrame("Gender Selection");

        //=========================================================
        // CONFIGURE THE JFRAME
        //=========================================================

        // Set the size of the window.
        //
        // Syntax:
        // setSize(width, height)
        //
        // Measurements are in pixels.
        frame.setSize(350, 180);

        // Close the application when the user clicks
        // the Close (X) button.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Centre the window on the screen.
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

        frame.setVisible(true);

    }

    //=========================================================
    // CUSTOM METHOD
    //=========================================================
    //
    // A method is a reusable block of code that performs
    // a specific task.
    //
    // This method creates all the GUI components,
    // registers the button event and returns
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
        // A container holds other GUI components.
        //
        JPanel panel = new JPanel();

        //=========================================================
        // SET THE LAYOUT MANAGER
        //=========================================================
        //
        // Every container uses a Layout Manager.
        //
        // A Layout Manager controls how components
        // are positioned inside a container.
        //
        // FlowLayout arranges components from
        // left to right.
        //
        // When there is no more horizontal space,
        // the components automatically move onto
        // the next line.
        //
        panel.setLayout(new FlowLayout());

        //=========================================================
        // CREATE THE RADIO BUTTONS
        //=========================================================
        //
        // JRadioButton allows the user to select
        // one option from a group of choices.
        //
        // Unlike JCheckBox, radio buttons are
        // usually grouped so that only ONE option
        // can be selected.
        //
        JRadioButton rbtnMale = new JRadioButton("Male");

        JRadioButton rbtnFemale = new JRadioButton("Female");

        JRadioButton rbtnOther = new JRadioButton("Other");

        //=========================================================
        // CREATE THE BUTTON GROUP
        //=========================================================
        //
        // ButtonGroup is NOT a visual component.
        //
        // It groups radio buttons together and
        // enforces mutual exclusivity.
        //
        // Mutual Exclusivity means only ONE
        // radio button can be selected at a time.
        //
        ButtonGroup genderGroup = new ButtonGroup();

        // Add each radio button to the group.
        genderGroup.add(rbtnMale);
        genderGroup.add(rbtnFemale);
        genderGroup.add(rbtnOther);

        // Select the Male radio button
        // when the application starts.
        rbtnMale.setSelected(true);

        //=========================================================
        // CREATE THE BUTTON
        //=========================================================

        // JButton creates a clickable button.
        JButton btnCheckSelection = new JButton("Check Selection");

        //=========================================================
        // ADD COMPONENTS TO THE PANEL
        //=========================================================

        panel.add(rbtnMale);

        panel.add(rbtnFemale);

        panel.add(rbtnOther);

        panel.add(btnCheckSelection);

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
        // with the button.
        //
        // A lambda expression provides a shorter
        // way of writing an ActionListener.
        //
        btnCheckSelection.addActionListener(e -> {

            //=====================================================
// DETERMINE WHICH RADIO BUTTON IS SELECTED
//=====================================================
//
// isSelected() is a method that belongs to the
// JRadioButton class.
//
// It checks whether a particular radio button
// is currently selected by the user.
//
// Return Type:
// boolean
//
// A boolean variable can only store one of
// two possible values:
//
// true  -> The radio button is selected.
// false -> The radio button is NOT selected.
//
// Create a String variable that will store
// the selected gender.
            String selectedGender = "";

//=====================================================
// DECISION MAKING USING AN IF...ELSE IF STATEMENT
//=====================================================
//
// An if...else if statement allows a program
// to make decisions by evaluating one condition
// at a time.
//
// The conditions are checked from top to bottom.
//
// As soon as one condition evaluates to true,
// its code block executes and the remaining
// conditions are skipped.
//

// Check whether the "Male" radio button
// is currently selected.
            if (rbtnMale.isSelected()) {

                // Store "Male" inside the String variable.
                selectedGender = "Male";

            }

// If the first condition was false,
// check whether "Female" is selected.
            else if (rbtnFemale.isSelected()) {

                // Store "Female" inside the String variable.
                selectedGender = "Female";

            }

// If neither "Male" nor "Female" was selected,
// check whether "Other" is selected.
            else if (rbtnOther.isSelected()) {

                // Store "Other" inside the String variable.
                selectedGender = "Other";

            }

            //=====================================================
            // DISPLAY THE SELECTED GENDER
            //=====================================================
            //
            // JOptionPane.showMessageDialog()
            // displays a pop-up message dialog.
            //
            // Parameters:
            //
            // panel
            //      Parent component.
            //
            // message
            //      Text displayed inside the dialog.
            //
            // title
            //      Title displayed at the top
            //      of the dialog.
            //
            // INFORMATION_MESSAGE
            //      Displays the information icon.
            //
            JOptionPane.showMessageDialog(
                    panel,
                    "Selected Gender: " + selectedGender,
                    "Gender Selection",
                    JOptionPane.INFORMATION_MESSAGE);

        });

        //=========================================================
        // RETURN THE PANEL
        //=========================================================
        //
        // Return the completed JPanel back to
        // the main() method.
        //
        return panel;

    }

}