package pims.ui;

import pims.dao.MedicineDAO;
import pims.dao.SaleDAO;
import pims.model.CartItem;
import pims.model.Medicine;
import pims.model.Sale;
import pims.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Point of Sale screen. Cashiers may sell and look up stock, but never edit it. */
public class CashierDashboard extends JFrame {

    private final User cashier;
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private final List<Medicine> catalogue = new ArrayList<>();
    private final List<CartItem> cart = new ArrayList<>();

    private final DefaultTableModel catalogueModel = new DefaultTableModel(
            new String[]{"Code", "Medicine", "Type", "Price (R)", "In Stock", "Expiry"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Medicine", "Unit Price (R)", "Qty", "Subtotal (R)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable catalogueTable = new JTable(catalogueModel);
    private final JTable cartTable = new JTable(cartModel);
    private final JTextField searchField = UITheme.textField();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel totalLabel = new JLabel("R 0.00");
    private final JLabel statusLabel = UITheme.muted("Ready.");

    public CashierDashboard(User cashier) {
        this.cashier = cashier;

        setTitle("PIMS - Point of Sale | " + cashier.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        add(buildBanner(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildCataloguePanel(), buildCartPanel());
        split.setResizeWeight(0.58);
        split.setBorder(new EmptyBorder(14, 14, 6, 14));
        split.setDividerSize(10);
        split.setBackground(UITheme.BG);
        add(split, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(UITheme.BG);
        statusBar.setBorder(new EmptyBorder(0, 18, 8, 18));
        statusBar.add(statusLabel);
        add(statusBar, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        loadCatalogue("");
    }

    private JPanel buildBanner() {
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel who = new JLabel(cashier.getFullName() + "  |  Cashier");
        who.setForeground(Color.WHITE);
        who.setFont(UITheme.FONT_LABEL);

        JButton logout = UITheme.dangerButton("Log Out");
        logout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmExit();
            }
        });

        right.add(who);
        right.add(logout);
        return UITheme.banner("Point of Sale", "HealthFirst Pharmacy - sell items and print bills", right);
    }

    /* --------------------------------------------------------- catalogue */

    private JPanel buildCataloguePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Available Medicines"));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchField.setToolTipText("Search by medicine name, manufacturer or type");
        JButton searchButton = UITheme.primaryButton("Search");
        JButton clearSearch = UITheme.neutralButton("Show All");

        ActionListener doSearch = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCatalogue(searchField.getText());
            }
        };
        searchField.addActionListener(doSearch);
        searchButton.addActionListener(doSearch);
        clearSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                loadCatalogue("");
            }
        });

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(clearSearch);

        searchBar.add(UITheme.label("SEARCH"), BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchButtons, BorderLayout.EAST);

        UITheme.styleTable(catalogueTable);
        catalogueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogueTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelectedToCart();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(catalogueTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(UITheme.label("QUANTITY"));
        quantitySpinner.setPreferredSize(new Dimension(70, 32));
        actions.add(quantitySpinner);

        JButton addButton = UITheme.successButton("Add to Cart");
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addSelectedToCart();
            }
        });

        JButton checkStock = UITheme.accentButton("Stock Check");
        checkStock.setToolTipText("View price and availability without making a sale");
        checkStock.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showStockCheck();
            }
        });

        actions.add(addButton);
        actions.add(checkStock);

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadCatalogue(String term) {
        try {
            catalogue.clear();
            catalogue.addAll(medicineDAO.search(term));
            catalogueModel.setRowCount(0);
            for (Medicine m : catalogue) {
                catalogueModel.addRow(new Object[]{
                        m.getMedicineId(),
                        m.getName(),
                        m.getMedicineType(),
                        String.format("%.2f", m.getPrice()),
                        m.getQuantityInStock(),
                        m.getExpiryDate() == null ? "-" : m.getExpiryDate().toString()
                });
            }
            statusLabel.setText(catalogue.size() + " medicine(s) listed.");
        } catch (SQLException ex) {
            error("Could not load the medicine list.", ex);
        }
    }

    private Medicine selectedMedicine() {
        int viewRow = catalogueTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a medicine from the list first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = catalogueTable.convertRowIndexToModel(viewRow);
        return catalogue.get(modelRow);
    }

    private void addSelectedToCart() {
        Medicine medicine = selectedMedicine();
        if (medicine == null) {
            return;
        }
        int wanted = (Integer) quantitySpinner.getValue();

        if (medicine.isExpired()) {
            JOptionPane.showMessageDialog(this,
                    medicine.getName() + " expired on " + medicine.getExpiryDate()
                            + " and may not be sold.",
                    "Expired stock", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int alreadyInCart = 0;
        CartItem existing = null;
        for (CartItem item : cart) {
            if (item.getMedicineId() == medicine.getMedicineId()) {
                existing = item;
                alreadyInCart = item.getQuantity();
                break;
            }
        }

        if (alreadyInCart + wanted > medicine.getQuantityInStock()) {
            JOptionPane.showMessageDialog(this,
                    "Only " + medicine.getQuantityInStock() + " unit(s) of "
                            + medicine.getName() + " are in stock"
                            + (alreadyInCart > 0 ? " and " + alreadyInCart + " are already in the cart." : "."),
                    "Not enough stock", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (existing == null) {
            cart.add(new CartItem(medicine.getMedicineId(), medicine.getName(),
                    medicine.getPrice(), wanted));
        } else {
            existing.addQuantity(wanted);
        }

        quantitySpinner.setValue(1);
        refreshCart();
        statusLabel.setText(wanted + " x " + medicine.getName() + " added to the cart.");
    }

    private void showStockCheck() {
        Medicine m = selectedMedicine();
        if (m == null) {
            return;
        }
        String status;
        if (m.isExpired()) {
            status = "EXPIRED - not for sale";
        } else if (m.getQuantityInStock() == 0) {
            status = "Out of stock";
        } else if (m.isLowStock()) {
            status = "Low stock - reorder soon";
        } else {
            status = "Available";
        }

        String message = "<html><body style='width:280px;font-family:Segoe UI'>"
                + "<h2 style='margin:0'>" + m.getName() + "</h2>"
                + "<p style='color:#666;margin:2px 0 12px 0'>" + m.getCompany()
                + " &middot; " + m.getMedicineType() + "</p>"
                + "<b>Price:</b> R " + String.format("%.2f", m.getPrice()) + "<br>"
                + "<b>In stock:</b> " + m.getQuantityInStock() + " unit(s)<br>"
                + "<b>Expiry date:</b> " + (m.getExpiryDate() == null ? "-" : m.getExpiryDate()) + "<br>"
                + "<b>Supplier:</b> " + m.getSupplierName() + "<br><br>"
                + "<b>Status:</b> " + status
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Stock Check", JOptionPane.INFORMATION_MESSAGE);
    }

    /* -------------------------------------------------------------- cart */

    private JPanel buildCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Current Sale"));

        UITheme.styleTable(cartTable);
        cartTable.setAutoCreateRowSorter(false);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setBorder(new EmptyBorder(8, 4, 8, 4));
        JLabel totalCaption = new JLabel("TOTAL DUE");
        totalCaption.setFont(UITheme.FONT_LABEL);
        totalCaption.setForeground(UITheme.MUTED);
        totalLabel.setFont(UITheme.FONT_BIG_NUMBER);
        totalLabel.setForeground(UITheme.PRIMARY);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRow.add(totalCaption, BorderLayout.WEST);
        totalRow.add(totalLabel, BorderLayout.EAST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton removeButton = UITheme.neutralButton("Remove Item");
        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedCartItem();
            }
        });

        JButton clearButton = UITheme.dangerButton("Clear Cart");
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCart();
            }
        });

        JButton checkoutButton = UITheme.successButton("Checkout & Print Bill");
        checkoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkout();
            }
        });

        buttons.add(removeButton);
        buttons.add(clearButton);
        buttons.add(checkoutButton);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(totalRow, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart) {
            total = total.add(item.getSubtotal());
            cartModel.addRow(new Object[]{
                    item.getName(),
                    String.format("%.2f", item.getUnitPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())
            });
        }
        totalLabel.setText("R " + String.format("%.2f", total));
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a line in the cart to remove.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        CartItem removed = cart.remove(row);
        refreshCart();
        statusLabel.setText(removed.getName() + " removed from the cart.");
    }

    private void clearCart() {
        if (cart.isEmpty()) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove all items from the current sale?", "Clear Cart",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            cart.clear();
            refreshCart();
            statusLabel.setText("Cart cleared.");
        }
    }

    private void checkout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The cart is empty. Add at least one item.",
                    "Nothing to sell", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart) {
            total = total.add(item.getSubtotal());
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Complete this sale for R " + String.format("%.2f", total) + "?",
                "Confirm Sale", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Sale sale = saleDAO.checkout(cashier, new ArrayList<>(cart));
            cart.clear();
            refreshCart();
            loadCatalogue(searchField.getText());
            statusLabel.setText("Sale #" + sale.getSaleId() + " completed.");
            new BillDialog(this, sale).setVisible(true);
        } catch (SQLException ex) {
            error("The sale could not be completed. No stock was changed.", ex);
        }
    }

    /* ------------------------------------------------------------ common */

    private void confirmExit() {
        String message = cart.isEmpty()
                ? "Log out of the point of sale?"
                : "There are still items in the cart. Log out and discard this sale?";
        int choice = JOptionPane.showConfirmDialog(this, message, "Log Out",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void error(String message, Exception ex) {
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message + "\n\nDetail: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
