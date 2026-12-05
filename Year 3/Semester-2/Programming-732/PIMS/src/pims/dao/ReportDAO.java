package pims.dao;

import pims.db.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/** The four analytical reports required by the specification. */
public class ReportDAO {

    private static final java.time.format.DateTimeFormatter STAMP =
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Report 1: every transaction in a date range, with its cashier and value. */
    public ReportResult salesReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT s.sale_id, s.sale_date, u.full_name, "
                + "(SELECT COALESCE(SUM(si.quantity_sold), 0) FROM sale_items si "
                + " WHERE si.sale_id = s.sale_id) AS items_sold, s.total_amount "
                + "FROM sales s LEFT JOIN users u ON s.user_id = u.user_id "
                + "WHERE DATE(s.sale_date) BETWEEN ? AND ? "
                + "ORDER BY s.sale_date DESC";

        ReportResult result = new ReportResult(
                "Sale No.", "Date & Time", "Processed By", "Items", "Total (R)");
        BigDecimal grandTotal = BigDecimal.ZERO;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal amount = rs.getBigDecimal("total_amount");
                    if (amount == null) {
                        amount = BigDecimal.ZERO;
                    }
                    grandTotal = grandTotal.add(amount);
                    java.sql.Timestamp stamp = rs.getTimestamp("sale_date");
                    result.addRow(
                            rs.getInt("sale_id"),
                            stamp == null ? "-" : stamp.toLocalDateTime().format(STAMP),
                            rs.getString("full_name") == null ? "Unknown" : rs.getString("full_name"),
                            rs.getInt("items_sold"),
                            String.format("%.2f", amount));
                }
            }
        }
        result.setSummary(String.format("%d sale(s) between %s and %s   |   Revenue: R %.2f",
                result.size(), from, to, grandTotal));
        return result;
    }

    /** Report 2: which medicines actually moved, ranked by revenue. */
    public ReportResult itemWiseReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT m.name, m.medicine_type, SUM(si.quantity_sold) AS units, "
                + "SUM(si.quantity_sold * si.price_at_sale) AS revenue "
                + "FROM sale_items si "
                + "JOIN sales s ON si.sale_id = s.sale_id "
                + "JOIN medicines m ON si.medicine_id = m.medicine_id "
                + "WHERE DATE(s.sale_date) BETWEEN ? AND ? "
                + "GROUP BY m.medicine_id, m.name, m.medicine_type "
                + "ORDER BY revenue DESC";

        ReportResult result = new ReportResult(
                "Medicine", "Type", "Units Sold", "Revenue (R)");
        BigDecimal grandTotal = BigDecimal.ZERO;
        int units = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal revenue = rs.getBigDecimal("revenue");
                    if (revenue == null) {
                        revenue = BigDecimal.ZERO;
                    }
                    grandTotal = grandTotal.add(revenue);
                    units += rs.getInt("units");
                    result.addRow(
                            rs.getString("name"),
                            rs.getString("medicine_type"),
                            rs.getInt("units"),
                            String.format("%.2f", revenue));
                }
            }
        }
        result.setSummary(String.format("%d product(s), %d unit(s) sold   |   Revenue: R %.2f",
                result.size(), units, grandTotal));
        return result;
    }

    /** Report 3: stock at or below its reorder level. */
    public ReportResult lowStockReport() throws SQLException {
        String sql = "SELECT m.name, m.medicine_type, m.quantity_in_stock, m.reorder_level, "
                + "COALESCE(s.name, 'Unassigned') AS supplier_name, COALESCE(s.phone, '-') AS phone "
                + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id "
                + "WHERE m.quantity_in_stock <= m.reorder_level "
                + "ORDER BY m.quantity_in_stock ASC";

        ReportResult result = new ReportResult(
                "Medicine", "Type", "In Stock", "Reorder Level", "Supplier", "Contact");
        int outOfStock = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int qty = rs.getInt("quantity_in_stock");
                if (qty == 0) {
                    outOfStock++;
                }
                result.addRow(
                        rs.getString("name"),
                        rs.getString("medicine_type"),
                        qty,
                        rs.getInt("reorder_level"),
                        rs.getString("supplier_name"),
                        rs.getString("phone"));
            }
        }
        result.setSummary(String.format("%d item(s) need reordering   |   %d already at zero",
                result.size(), outOfStock));
        return result;
    }

    /** Report 4: anything expiring within the given number of days, plus stock already expired. */
    public ReportResult expiryReport(int days) throws SQLException {
        String sql = "SELECT m.name, m.company, m.quantity_in_stock, m.expiry_date, "
                + "DATEDIFF(m.expiry_date, CURDATE()) AS days_left, m.price "
                + "FROM medicines m "
                + "WHERE m.expiry_date IS NOT NULL "
                + "AND m.expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                + "ORDER BY m.expiry_date ASC";

        ReportResult result = new ReportResult(
                "Medicine", "Manufacturer", "Qty", "Expiry Date", "Days Left", "Stock Value (R)");
        BigDecimal valueAtRisk = BigDecimal.ZERO;
        int expired = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int qty = rs.getInt("quantity_in_stock");
                    BigDecimal price = rs.getBigDecimal("price");
                    if (price == null) {
                        price = BigDecimal.ZERO;
                    }
                    BigDecimal lineValue = price.multiply(BigDecimal.valueOf(qty));
                    valueAtRisk = valueAtRisk.add(lineValue);

                    long daysLeft = rs.getLong("days_left");
                    String daysLabel;
                    if (daysLeft < 0) {
                        daysLabel = "EXPIRED";
                        expired++;
                    } else if (daysLeft == 0) {
                        daysLabel = "Expires today";
                    } else {
                        daysLabel = daysLeft + " day(s)";
                    }

                    Date expiry = rs.getDate("expiry_date");
                    result.addRow(
                            rs.getString("name"),
                            rs.getString("company"),
                            qty,
                            expiry == null ? "-" : expiry.toLocalDate().toString(),
                            daysLabel,
                            String.format("%.2f", lineValue));
                }
            }
        }
        result.setSummary(String.format("%d item(s) expiring within %d days (%d already expired)"
                + "   |   Stock at risk: R %.2f", result.size(), days, expired, valueAtRisk));
        return result;
    }
}
