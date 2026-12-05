package pims.dao;

import pims.db.DBConnection;
import pims.model.Medicine;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    private static final String SELECT_BASE =
            "SELECT m.medicine_id, m.name, m.company, m.medicine_type, m.price, "
            + "m.quantity_in_stock, m.reorder_level, m.expiry_date, m.supplier_id, "
            + "COALESCE(s.name, 'Unassigned') AS supplier_name "
            + "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.supplier_id ";

    public List<Medicine> findAll() throws SQLException {
        return query(SELECT_BASE + "ORDER BY m.name", null);
    }

    /** Used by the POS search box and the admin search box. */
    public List<Medicine> search(String term) throws SQLException {
        if (term == null || term.trim().isEmpty()) {
            return findAll();
        }
        return query(SELECT_BASE + "WHERE m.name LIKE ? OR m.company LIKE ? OR m.medicine_type LIKE ? "
                + "ORDER BY m.name", "%" + term.trim() + "%");
    }

    public Medicine findById(int medicineId) throws SQLException {
        String sql = SELECT_BASE + "WHERE m.medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicines (name, company, medicine_type, price, "
                + "quantity_in_stock, reorder_level, expiry_date, supplier_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, m);
            ps.executeUpdate();
        }
    }

    public void update(Medicine m) throws SQLException {
        String sql = "UPDATE medicines SET name = ?, company = ?, medicine_type = ?, price = ?, "
                + "quantity_in_stock = ?, reorder_level = ?, expiry_date = ?, supplier_id = ? "
                + "WHERE medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, m);
            ps.setInt(9, m.getMedicineId());
            ps.executeUpdate();
        }
    }

    public void delete(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ps.executeUpdate();
        }
    }

    private List<Medicine> query(String sql, String likeParam) throws SQLException {
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (likeParam != null) {
                ps.setString(1, likeParam);
                ps.setString(2, likeParam);
                ps.setString(3, likeParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    private void bind(PreparedStatement ps, Medicine m) throws SQLException {
        ps.setString(1, m.getName());
        ps.setString(2, m.getCompany());
        ps.setString(3, m.getMedicineType());
        ps.setBigDecimal(4, m.getPrice());
        ps.setInt(5, m.getQuantityInStock());
        ps.setInt(6, m.getReorderLevel());
        if (m.getExpiryDate() == null) {
            ps.setNull(7, Types.DATE);
        } else {
            ps.setDate(7, Date.valueOf(m.getExpiryDate()));
        }
        if (m.getSupplierId() <= 0) {
            ps.setNull(8, Types.INTEGER);
        } else {
            ps.setInt(8, m.getSupplierId());
        }
    }

    private Medicine map(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setMedicineId(rs.getInt("medicine_id"));
        m.setName(rs.getString("name"));
        m.setCompany(rs.getString("company"));
        m.setMedicineType(rs.getString("medicine_type"));
        m.setPrice(rs.getBigDecimal("price"));
        m.setQuantityInStock(rs.getInt("quantity_in_stock"));
        m.setReorderLevel(rs.getInt("reorder_level"));
        Date expiry = rs.getDate("expiry_date");
        m.setExpiryDate(expiry == null ? null : expiry.toLocalDate());
        m.setSupplierId(rs.getInt("supplier_id"));
        m.setSupplierName(rs.getString("supplier_name"));
        return m;
    }
}
