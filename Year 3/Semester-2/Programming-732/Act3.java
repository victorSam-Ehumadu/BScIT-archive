import javax.swing.*;
import java.awt.*;

public class Act3 {
    public static void main(String[] args){

        // defining and creating thr frame
        JFrame frame = new JFrame("Gender Selection:");

        // dimensions of the frame
        frame.setSize(400, 200);

        // centre the frame
        frame.setLocationRelativeTo(null);

        // close the frame on exit
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // custom method created for the panel
        JPanel panel = createPanel();

        // add panel to frame
        frame.add(panel);

        // make the frame visible
        frame.setVisible(true);
    }

    // create the custom method
    private static JPanel createPanel() {
        
        // create the panel component
        JPanel panel = new JPanel();

        // set the layout manager
        panel.setLayout(new FlowLayout());
        
        // create radio button
        JRadioButton rbtnMale = new JRadioButton("Male");
        JRadioButton rbtnFemale = new JRadioButton("Female");
        JRadioButton rbtnOther = new JRadioButton("Other");

        // default selection
        rbtnMale.setSelected(true);

        // Create button group
        ButtonGroup genderGroup = new ButtonGroup();

        // add the radio buttons to the group
        genderGroup.add(rbtnFemale);
        genderGroup.add(rbtnOther);
        genderGroup.add(rbtnMale);

        // create the check selection button
        JButton button = new JButton("Check Selection");

        // add to the panel
        panel.add(rbtnMale);
        panel.add(rbtnFemale);
        panel.add(rbtnOther);
        panel.add(button);

        // add funtionality to the component
        button.addActionListener(e ->{
            String selectedGender = "";

            // decision making using if...else if
            if (rbtnMale.isSelected()) {
                selectedGender = "Male";
            } else if (rbtnFemale.isSelected()) {
                selectedGender = "Female";
            } else if (rbtnOther.isSelected()) {
                selectedGender = "Other";
            }

            // display the selected gender in the JOptionPane
            //syntax: className.showMessageDialog()

            JOptionPane.showMessageDialog(
                panel,
                "Selected Gender: " + selectedGender,
                "Selected Gender",
                JOptionPane.INFORMATION_MESSAGE
            );

            
        });

        return panel;

    }
}
