package crud;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object – performs CRUD operations on the Department table
 * inside an MS Access .accdb file via UCanAccess JDBC.
 */
public class DepartmentDAO {

    // ── CREATE ──────────────────────────────────────────────────────────────
    public void insert(Department dept) throws SQLException {
        String sql = "INSERT INTO Department (title, address) VALUES (?, ?)";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, dept.getTitle());
            ps.setString(2, dept.getAddress());
            ps.executeUpdate();
        }
    }

    // ── READ (all) ───────────────────────────────────────────────────────────
    public List<Department> getAll() throws SQLException {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT id, title, address FROM Department ORDER BY id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Department(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("address")));
            }
        }
        return list;
    }

    // ── READ (by id) ─────────────────────────────────────────────────────────
    public Department getById(int id) throws SQLException {
        String sql = "SELECT id, title, address FROM Department WHERE id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Department(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("address"));
                }
            }
        }
        return null;
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────
    public void update(Department dept) throws SQLException {
        String sql = "UPDATE Department SET title = ?, address = ? WHERE id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, dept.getTitle());
            ps.setString(2, dept.getAddress());
            ps.setInt(3, dept.getId());
            ps.executeUpdate();
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────
    public void delete(int id) throws SQLException {
        // First null-out references in Employee to preserve referential integrity
        String nullify = "UPDATE Employee SET department_id = NULL WHERE department_id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(nullify)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        String sql = "DELETE FROM Department WHERE id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}