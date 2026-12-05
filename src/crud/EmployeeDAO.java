package crud;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object – performs CRUD operations on the Employee table
 * inside an MS Access .accdb file via UCanAccess JDBC.
 * Also provides a JOIN query combining Employee and Department data.
 */
public class EmployeeDAO {

    // ── CREATE ──────────────────────────────────────────────────────────────
    public void insert(Employee emp) throws SQLException {
        String sql = "INSERT INTO Employee (name, job, department_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getJob());
            ps.setInt(3, emp.getDepartmentId());
            ps.executeUpdate();
        }
    }

    // ── READ (all) ───────────────────────────────────────────────────────────
    public List<Employee> getAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT employee_id, name, job, department_id " +
                     "FROM Employee ORDER BY employee_id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("employee_id"),
                        rs.getString("name"),
                        rs.getString("job"),
                        rs.getInt("department_id")));
            }
        }
        return list;
    }

    // ── READ (by id) ─────────────────────────────────────────────────────────
    public Employee getById(int id) throws SQLException {
        String sql = "SELECT employee_id, name, job, department_id " +
                     "FROM Employee WHERE employee_id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Employee(
                            rs.getInt("employee_id"),
                            rs.getString("name"),
                            rs.getString("job"),
                            rs.getInt("department_id"));
                }
            }
        }
        return null;
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────
    public void update(Employee emp) throws SQLException {
        String sql = "UPDATE Employee SET name = ?, job = ?, department_id = ? " +
                     "WHERE employee_id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getJob());
            ps.setInt(3, emp.getDepartmentId());
            ps.setInt(4, emp.getEmployeeId());
            ps.executeUpdate();
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Employee WHERE employee_id = ?";
        try (PreparedStatement ps =
                DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── JOIN QUERY ────────────────────────────────────────────────────────────
    /**
     * INNER JOIN – returns every employee together with their department info.
     * Returned columns: employee_id, employee_name, job,
     *                   dept_id, dept_title, dept_address
     *
     * NOTE: In MS Access SQL the FROM clause with a JOIN must wrap the
     * joined tables in parentheses when using INNER JOIN syntax.
     */
    public ResultSet getEmployeesWithDepartment() throws SQLException {
        String sql =
            "SELECT e.employee_id, " +
            "       e.name          AS employee_name, " +
            "       e.job, " +
            "       d.id            AS dept_id, " +
            "       d.title         AS dept_title, " +
            "       d.address       AS dept_address " +
            "FROM Employee AS e " +
            "INNER JOIN Department AS d ON e.department_id = d.id " +
            "ORDER BY e.employee_id";
        // The Statement must stay open; caller is responsible for closing
        Statement st = DatabaseConnection.getConnection().createStatement();
        return st.executeQuery(sql);
    }
}