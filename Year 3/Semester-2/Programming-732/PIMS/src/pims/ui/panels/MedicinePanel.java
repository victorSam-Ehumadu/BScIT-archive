package pims.ui.panels;

import pims.dao.MedicineDAO;
import pims.dao.SupplierDAO;
import pims.model.Medicine;
import pims.model.Supplier;
import pims.ui.UIDates;
import pims.ui.UITheme;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Full CRUD over the medicines table, with search and stock warnings. */
public class MedicinePanel extends JPanel {

    private static final String[] TYPES = {"Tablet", "Capsule", "Syrup", "Injection", "Cream", "Drops", "Inhaler"};

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final List<Medicine> medicines = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Company", "Type", "Price (R)", "Stock", "Reorder", "Expiry", "Supplier"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField searchField = UITheme.textField();
    private final JTextField nameField = UITheme.textField();
    private final JTextField companyField = UITheme.textField();
    private final JComboBox<String> typeBox = new JComboBox<>(TYPES);
    private final JTextField priceField = UITheme.textField();
    private final JSpinner stockSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
    private final JSpinner reorderSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 999999, 1));
    private final JSpinner expirySpinner = UIDates.dateSpinner(null);
    private final JComboBox<Supplier> supplierBox = new JComboBox<>();
    private final JLabel statusLabel = UITheme.muted("Ready.");

    private int selectedId = -1;

    public MedicinePanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(buildTableArea(), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);

        loadSuppliers();
        reload("");
    }

    private JPanel buildTableArea() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Medicine Inventory"));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JButton searchButton = UITheme.primaryButton("Search");
        JButton refreshButton = UITheme.neutralButton("Refresh");

        ActionListener doSearch = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reload(searchField.getText());
            }
        };
        searchField.addActionListener(doSearch);
        searchButton.addActionListener(doSearch);
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                loadSuppliers();
                reload("");
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(searchButton);
        buttons.add(refreshButton);

        top.add(UITheme.label("SEARCH"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.EAST);

        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new StockRenderer());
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

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        legend.setOpaque(false);
        JLabel low = new JLabel("\u25A0 At or below reorder level");
        low.setForeground(UITheme.WARNING);
        low.setFont(UITheme.FONT_BODY);
        JLabel expired = new JLabel("\u25A0 Expired stock");
        expired.setForeground(UITheme.DANGER);
        expired.setFont(UITheme.FONT_BODY);
        legend.add(low);
        legend.add(expired);
        legend.add(statusLabel);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(legend, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Medicine Details"));
        panel.setPreferredSize(new Dimension(330, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 0, 2, 0);

        addField(fields, gc, "MEDICINE NAME", nameField);
        addField(fields, gc, "MANUFACTURER", companyField);
        UITheme.styleField(typeBox);
        addField(fields, gc, "TYPE", typeBox);
        addField(fields, gc, "UNIT PRICE (R)", priceField);
        UITheme.styleField(stockSpinner);
        addField(fields, gc, "QUANTITY IN STOCK", stockSpinner);
        UITheme.styleField(reorderSpinner);
        addField(fields, gc, "REORDER LEVEL", reorderSpinner);
        addField(fields, gc, "EXPIRY DATE", expirySpinner);
        UITheme.styleField(supplierBox);
        addField(fields, gc, "SUPPLIER", supplierBox);

        gc.gridy++;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        fields.add(new JPanel() {
            {
                setOpaque(false);
            }
        }, gc);

        JPanel buttons = new JPanel(new java.awt.GridLayout(2, 2, 6, 6));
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

        // This form carries eight fields. On a short window GridBagLayout would
        // clip the first and last rows, so it scrolls instead of losing them.
        JScrollPane formScroll = new JScrollPane(fields,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.getVerticalScrollBar().setUnitIncrement(12);

        panel.add(formScroll, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void addField(JPanel parent, GridBagConstraints gc, String caption, Component field) {
        JLabel label = UITheme.label(caption);
        gc.gridy++;
        gc.insets = new Insets(5, 0, 2, 0);
        parent.add(label, gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        parent.add(field, gc);
    }

    /* ------------------------------------------------------------- data */

    private void loadSuppliers() {
        try {
            List<Supplier> suppliers = supplierDAO.findAll();
            DefaultComboBoxModel<Supplier> comboModel = new DefaultComboBoxModel<>();
            for (Supplier s : suppliers) {
                comboModel.addElement(s);
            }
            supplierBox.setModel(comboModel);
        } catch (SQLException ex) {
            showError("Could not load suppliers.", ex);
        }
    }

    public void reload(String term) {
        try {
            medicines.clear();
            medicines.addAll(medicineDAO.search(term));
            model.setRowCount(0);
            int lowStock = 0;
            for (Medicine m : medicines) {
                if (m.isLowStock()) {
                    lowStock++;
                }
                model.addRow(new Object[]{
                        m.getMedicineId(),
                        m.getName(),
                        m.getCompany(),
                        m.getMedicineType(),
                        String.format("%.2f", m.getPrice()),
                        m.getQuantityInStock(),
                        m.getReorderLevel(),
                        m.getExpiryDate() == null ? "-" : m.getExpiryDate().toString(),
                        m.getSupplierName()
                });
            }
            statusLabel.setText(medicines.size() + " medicine(s), " + lowStock + " need reordering.");
        } catch (SQLException ex) {
            showError("Could not load the medicine list.", ex);
        }
    }

    private void fillFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= medicines.size()) {
            return;
        }
        Medicine m = medicines.get(modelRow);
        selectedId = m.getMedicineId();
        nameField.setText(m.getName());
        companyField.setText(m.getCompany());
        typeBox.setSelectedItem(m.getMedicineType());
        priceField.setText(String.format("%.2f", m.getPrice()));
        stockSpinner.setValue(m.getQuantityInStock());
        reorderSpinner.setValue(m.getReorderLevel());
        UIDates.setDate(expirySpinner, m.getExpiryDate());
        selectSupplier(m.getSupplierId());
    }

    private void selectSupplier(int supplierId) {
        for (int i = 0; i < supplierBox.getItemCount(); i++) {
            Supplier s = supplierBox.getItemAt(i);
            if (s != null && s.getSupplierId() == supplierId) {
                supplierBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        selectedId = -1;
        table.clearSelection();
        nameField.setText("");
        companyField.setText("");
        typeBox.setSelectedIndex(0);
        priceField.setText("");
        stockSpinner.setValue(0);
        reorderSpinner.setValue(10);
        UIDates.setDate(expirySpinner, java.time.LocalDate.now().plusYears(1));
        if (supplierBox.getItemCount() > 0) {
            supplierBox.setSelectedIndex(0);
        }
        statusLabel.setText("Form cleared.");
    }

    private void save(boolean isUpdate) {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            warn("Please enter the medicine name.");
            nameField.requestFocusInWindow();
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceField.getText().trim());
            if (price.signum() < 0) {
                warn("The price cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            warn("Enter the price as a number, for example 49.99");
            priceField.requestFocusInWindow();
            return;
        }

        Supplier supplier = (Supplier) supplierBox.getSelectedItem();
        if (supplier == null) {
            warn("Add at least one supplier on the Suppliers tab first.");
            return;
        }

        if (isUpdate && selectedId <= 0) {
            warn("Select a medicine in the table before updating.");
            return;
        }

        Medicine m = new Medicine();
        m.setMedicineId(selectedId);
        m.setName(name);
        m.setCompany(companyField.getText().trim());
        m.setMedicineType((String) typeBox.getSelectedItem());
        m.setPrice(price);
        m.setQuantityInStock((Integer) stockSpinner.getValue());
        m.setReorderLevel((Integer) reorderSpinner.getValue());
        m.setExpiryDate(UIDates.getDate(expirySpinner));
        m.setSupplierId(supplier.getSupplierId());

        try {
            if (isUpdate) {
                medicineDAO.update(m);
                statusLabel.setText(name + " updated.");
            } else {
                medicineDAO.insert(m);
                statusLabel.setText(name + " added to the inventory.");
                clearForm();
            }
            reload(searchField.getText());
        } catch (SQLException ex) {
            showError("The medicine could not be saved.", ex);
        }
    }

    private void delete() {
        if (selectedId <= 0) {
            warn("Select a medicine in the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + nameField.getText().trim() + "\" from the inventory?\n"
                        + "This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            medicineDAO.delete(selectedId);
            statusLabel.setText("Medicine deleted.");
            clearForm();
            reload(searchField.getText());
        } catch (SQLException ex) {
            showError("This medicine cannot be deleted because it appears on past sales.\n"
                    + "Set its stock to zero instead.", ex);
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Check the form", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n\nDetail: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Colours rows that are low on stock or already expired. */
    private class StockRenderer extends UITheme.ZebraRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            if (!selected) {
                int modelRow = table.convertRowIndexToModel(row);
                if (modelRow >= 0 && modelRow < medicines.size()) {
                    Medicine m = medicines.get(modelRow);
                    if (m.isExpired()) {
                        c.setForeground(UITheme.DANGER);
                    } else if (m.isLowStock()) {
                        c.setForeground(UITheme.WARNING);
                    } else {
                        c.setForeground(UITheme.TEXT);
                    }
                }
            }
            return c;
        }
    }
}
