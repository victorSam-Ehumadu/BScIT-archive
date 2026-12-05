import javax.swing.*;
import java.awt.*;
// import java.awt.event.*;

public class StudentForm extends JFrame {
    private JTextField txtName;
    private JRadioButton rbMale, rbFemale;
    private JComboBox<String> cboCourse;
    private JButton btnRegister;
    private JTextArea txtOutput;

    public StudentForm() {
        // TODO 1 [2]
        setTitle("Student Registration");
        setSize(380, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // TODO 2 [3]
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);

        // TODO 3 [2]
        txtName = new JTextField(20);
        form.add(new JLabel("Full name:"));
        form.add(txtName);

        // TODO 4 [3]
        //create rb
        rbMale = new JRadioButton("Male");
        rbFemale = new JRadioButton("Female");
        // create bg
        ButtonGroup genderGroup = new ButtonGroup();
        // add rb to bg
        genderGroup.add(rbMale);
        genderGroup.add(rbFemale);
        // create panel
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        // add rb to the panel
        genderPanel.add(rbMale);
        genderPanel.add(rbFemale);
        form.add(new JLabel("Gender:"));
        form.add(genderPanel);

        // TODO 5 [3] - Course Combo
        String[] courses = {"BSc IT", "BSc CS", "Diploma"};
        cboCourse = new JComboBox<>(courses);
        form.add(new JLabel("Course:"));
        form.add(cboCourse);

        // TODO 6 [3] - Output area + Register button
        txtOutput = new JTextArea(5, 20);
        txtOutput.setEditable(false);
        add(new JScrollPane(txtOutput), BorderLayout.CENTER);

        btnRegister = new JButton("Register");
        JPanel bottom = new JPanel();
        bottom.add(btnRegister);
        add(bottom, BorderLayout.SOUTH);

        // TODO 7 [4] - ActionListener
        btnRegister.addActionListener(e -> {
            String name = txtName.getText();
            String gender = rbMale.isSelected()? "Male" : rbFemale.isSelected()? "Female" : "Not selected";
            String course = (String) cboCourse.getSelectedItem();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter full name");
                return;
            }
            txtOutput.append("Name: " + name + ", Gender: " + gender + ", Course: " + course + "\n");
        });
    }

    // Entry point: without main() the file cannot be run.
    public static void main(String[] args) {

        // Swing windows must be built on the event dispatch thread.
        SwingUtilities.invokeLater(() -> {
            StudentForm form = new StudentForm();
            form.setLocationRelativeTo(null);   // Centre on the screen.
            form.setVisible(true);              // Without this the window stays hidden.
        });
    }
}