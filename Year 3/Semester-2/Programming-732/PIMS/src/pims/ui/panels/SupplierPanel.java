package pims.ui.panels;

import pims.dao.SupplierDAO;
import pims.model.Supplier;
import pims.ui.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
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

/** CRUD over the suppliers table. */
public class SupplierPanel extends JPanel {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final List<Supplier> suppliers = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Supplier", "Contact Person", "Phone", "Email", "Address"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField nameField = UITheme.textField();
    private final JTextField contactField = UITheme.textField();
    private final JTextField phoneField = UITheme.textField();
    private final JTextField emailField = UITheme.textField();
    private final JTextArea addressArea = new JTextArea(4, 18);
    private final JLabel statusLabel = UITheme.muted("Ready.");

    private int selectedId = -1;

    public SupplierPanel() {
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
        panel.setBorder(UITheme.sectionBorder("Suppliers"));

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
        panel.setBorder(UITheme.sectionBorder("Supplier Details"));
        panel.setPreferredSize(new Dimension(330, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;

        addField(fields, gc, "COMPANY NAME", nameField);
        addField(fields, gc, "CONTACT PERSON", contactField);
        addField(fields, gc, "PHONE", phoneField);
        addField(fields, gc, "EMAIL", emailField);

        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setFont(UITheme.FONT_BODY);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        addField(fields, gc, "ADDRESS", addressScroll);

        gc.gridy++;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        fields.add(filler, gc);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);

        JButton addButton = UITheme.successButton("Add New");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                save(false);
            }
        });

        JButton updateButton = UITheme.primaryButton("Update");
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                save(true);
            }
        });

        JButton deleteButton = UITheme.dangerButton("Delete");
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                delete();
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
            suppliers.clear();
            suppliers.addAll(supplierDAO.findAll());
            model.setRowCount(0);
            for (Supplier s : suppliers) {
                model.addRow(new Object[]{
                        s.getSupplierId(), s.getName(), s.getContactPerson(),
                        s.getPhone(), s.getEmail(), s.getAddress()
                });
            }
            statusLabel.setText(suppliers.size() + " supplier(s) on record.");
        } catch (SQLException ex) {
            showError("Could not load suppliers.", ex);
        }
    }

    private void fillFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= suppliers.size()) {
            return;
        }
        Supplier s = suppliers.get(modelRow);
        selectedId = s.getSupplierId();
        nameField.setText(s.getName());
        contactField.setText(s.getContactPerson());
        phoneField.setText(s.getPhone());
        emailField.setText(s.getEmail());
        addressArea.setText(s.getAddress());
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        nameField.setText("");
        contactField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        statusLabel.setText("Form cleared.");
    }

    private void save(boolean isUpdate) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the company name.",
                    "Check the form", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isUpdate && selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Select a supplier in the table before updating.",
                    "Nothing selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Supplier s = new Supplier();
        s.setSupplierId(selectedId);
        s.setName(name);
        s.setContactPerson(contactField.getText().trim());
        s.setPhone(phoneField.getText().trim());
        s.setEmail(emailField.getText().trim());
        s.setAddress(addressArea.getText().trim());

        try {
            if (isUpdate) {
                supplierDAO.update(s);
                statusLabel.setText(name + " updated.");
            } else {
                supplierDAO.insert(s);
                statusLabel.setText(name + " added.");
                clearForm();
            }
            reload();
        } catch (SQLException ex) {
            showError("The supplier could not be saved.", ex);
        }
    }

    private void delete() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Select a supplier in the table first.",
                    "Nothing selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int linked = supplierDAO.countMedicines(selectedId);
            if (linked > 0) {
                JOptionPane.showMessageDialog(this,
                        "This supplier still supplies " + linked + " medicine(s).\n"
                                + "Reassign those medicines before deleting the supplier.",
                        "Supplier in use", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete " + nameField.getText().trim() + "?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            supplierDAO.delete(selectedId);
            statusLabel.setText("Supplier deleted.");
            clearForm();
            reload();
        } catch (SQLException ex) {
            showError("The supplier could not be deleted.", ex);
        }
    }

    private void showError(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n\nDetail: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
