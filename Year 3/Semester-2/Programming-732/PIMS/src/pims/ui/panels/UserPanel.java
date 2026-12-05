package pims.ui.panels;

import pims.dao.UserDAO;
import pims.model.User;
import pims.ui.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Lets an administrator create, update and remove staff accounts. */
public class UserPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private final List<User> users = new ArrayList<>();
    private final User currentUser;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Full Name", "Username", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField fullNameField = UITheme.textField();
    private final JTextField usernameField = UITheme.textField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Cashier", "Admin"});
    private final JLabel statusLabel = UITheme.muted("Ready.");

    private int selectedId = -1;

    public UserPanel(User currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(buildTableArea(), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);

        reload();
    }

    private JPanel buildTableArea() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("System Users"));

        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillFormFromSelection();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Account Details"));
        panel.setPreferredSize(new Dimension(330, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;

        addField(fields, gc, "FULL NAME", fullNameField);
        addField(fields, gc, "USERNAME", usernameField);
        UITheme.styleField(passwordField);
        addField(fields, gc, "PASSWORD", passwordField);
        UITheme.styleField(roleBox);
        addField(fields, gc, "ROLE", roleBox);

        gc.gridy++;
        gc.insets = new Insets(10, 0, 0, 0);
        JLabel note = new JLabel("<html><body style='width:250px'>"
                + "Leave the password blank when updating to keep the existing one. "
                + "Passwords are stored as SHA-256 hashes.</body></html>");
        note.setFont(UITheme.FONT_BODY);
        note.setForeground(UITheme.MUTED);
        fields.add(note, gc);

        gc.gridy++;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        fields.add(filler, gc);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);

        JButton addButton = UITheme.successButton("Create User");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createUser();
            }
        });

        JButton updateButton = UITheme.primaryButton("Update");
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateUser();
            }
        });

        JButton deleteButton = UITheme.dangerButton("Delete");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteUser();
            }
        });

        JButton clearButton = UITheme.neutralButton("Clear Form");
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        panel.add(fields, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void addField(JPanel parent, GridBagConstraints gc, String caption, Component field) {
        gc.gridy++;
        gc.insets = new Insets(8, 0, 2, 0);
        parent.add(UITheme.label(caption), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        parent.add(field, gc);
    }

    public void reload() {
        try {
            users.clear();
            users.addAll(userDAO.findAll());
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[]{u.getUserId(), u.getFullName(), u.getUsername(), u.getRole()});
            }
            statusLabel.setText(users.size() + " account(s).");
        } catch (SQLException ex) {
            showError("Could not load the user list.", ex);
        }
    }

    private void fillFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= users.size()) {
            return;
        }
        User u = users.get(modelRow);
        selectedId = u.getUserId();
        fullNameField.setText(u.getFullName());
        usernameField.setText(u.getUsername());
        passwordField.setText("");
        roleBox.setSelectedItem(u.getRole());
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        roleBox.setSelectedIndex(0);
        statusLabel.setText("Form cleared.");
    }

    private void createUser() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            warn("Full name, username and password are all required for a new account.");
            return;
        }
        if (password.length() < 5) {
            warn("Choose a password of at least 5 characters.");
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                warn("That username is already taken. Choose another one.");
                return;
            }
            User u = new User();
            u.setFullName(fullName);
            u.setUsername(username);
            u.setRole((String) roleBox.getSelectedItem());
            userDAO.insert(u, password);
            statusLabel.setText("Account created for " + fullName + ".");
            clearForm();
            reload();
        } catch (SQLException ex) {
            showError("The account could not be created.", ex);
        }
    }

    private void updateUser() {
        if (selectedId <= 0) {
            warn("Select an account in the table first.");
            return;
        }
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        if (fullName.isEmpty() || username.isEmpty()) {
            warn("Full name and username are required.");
            return;
        }

        try {
            User u = new User();
            u.setUserId(selectedId);
            u.setFullName(fullName);
            u.setUsername(username);
            u.setRole((String) roleBox.getSelectedItem());
            userDAO.update(u);

            String password = new String(passwordField.getPassword());
            if (!password.isEmpty()) {
                if (password.length() < 5) {
                    warn("The account was updated, but the password was too short to change.");
                } else {
                    userDAO.resetPassword(selectedId, password);
                }
            }
            statusLabel.setText(fullName + " updated.");
            passwordField.setText("");
            reload();
        } catch (SQLException ex) {
            showError("The account could not be updated.", ex);
        }
    }

    private void deleteUser() {
        if (selectedId <= 0) {
            warn("Select an account in the table first.");
            return;
        }
        if (selectedId == currentUser.getUserId()) {
            warn("You cannot delete the account you are currently signed in with.");
            return;
        }
        try {
            if (userDAO.isLastAdmin(selectedId)) {
                warn("This is the last administrator account. Create another admin before deleting it.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete the account for " + fullNameField.getText().trim() + "?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            userDAO.delete(selectedId);
            statusLabel.setText("Account deleted.");
            clearForm();
            reload();
        } catch (SQLException ex) {
            showError("This account cannot be deleted because it is linked to past sales.", ex);
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Check the form", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n\nDetail: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
