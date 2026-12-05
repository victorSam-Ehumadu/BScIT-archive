package pims.dao;

import pims.db.DBConnection;
import pims.model.CartItem;
import pims.model.Sale;
import pims.model.User;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

public class SaleDAO {

    /**
     * Writes the sale header, every line item and the stock deductions inside one
     * transaction. If any single step fails (for example another cashier sold the
     * last box first) the whole sale is rolled back, so stock can never go negative.
     */
    public Sale checkout(User cashier, List<CartItem> cart) throws SQLException {
        if (cart == null || cart.isEmpty()) {
            throw new SQLException("The cart is empty.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart) {
            total = total.add(item.getSubtotal());
        }

        String insertSale = "INSERT INTO sales (total_amount, user_id) VALUES (?, ?)";
        String insertItem = "INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale) "
                + "VALUES (?, ?, ?, ?)";
        String reduceStock = "UPDATE medicines SET quantity_in_stock = quantity_in_stock - ? "
                + "WHERE medicine_id = ? AND quantity_in_stock >= ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int saleId;
            try (PreparedStatement ps = conn.prepareStatement(insertSale, Statement.RETURN_GENERATED_KEYS)) {
                ps.setBigDecimal(1, total);
                ps.setInt(2, cashier.getUserId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("The database did not return a sale number.");
                    }
                    saleId = keys.getInt(1);
                }
            }

            try (PreparedStatement psItem = conn.prepareStatement(insertItem);
                 PreparedStatement psStock = conn.prepareStatement(reduceStock)) {
                for (CartItem item : cart) {
                    psItem.setInt(1, saleId);
                    psItem.setInt(2, item.getMedicineId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.setBigDecimal(4, item.getUnitPrice());
                    psItem.executeUpdate();

                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getMedicineId());
                    psStock.setInt(3, item.getQuantity());
                    if (psStock.executeUpdate() == 0) {
                        throw new SQLException("Not enough stock left for " + item.getName()
                                + ". The sale was cancelled.");
                    }
                }
            }

            LocalDateTime when = readSaleDate(conn, saleId);
            conn.commit();

            Sale sale = new Sale();
            sale.setSaleId(saleId);
            sale.setTotalAmount(total);
            sale.setSaleDate(when);
            sale.setCashierName(cashier.getFullName());
            sale.getItems().addAll(cart);
            return sale;

        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                    // nothing useful can be done while closing
                }
            }
        }
    }

    private LocalDateTime readSaleDate(Connection conn, int saleId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT sale_date FROM sales WHERE sale_id = ?")) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("sale_date");
                    if (ts != null) {
                        return ts.toLocalDateTime();
                    }
                }
            }
        }
        return LocalDateTime.now();
    }
}
