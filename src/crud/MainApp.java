package crud;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.List;

/**
 * Main Swing application – tabbed UI for:
 *   Tab 1 – Department CRUD
 *   Tab 2 – Employee CRUD
 *   Tab 3 – JOIN view (Employee + Department combined)
 *
 * Database: MS Access (.accdb) via UCanAccess JDBC driver.
 * The database file is created automatically on first run.
 */
public class MainApp extends JFrame {

    // ── DAOs ─────────────────────────────────────────────────────────────────
    private final DepartmentDAO deptDAO = new DepartmentDAO();
    private final EmployeeDAO   empDAO  = new EmployeeDAO();

    // ── Colour palette ────────────────────────────────────────────────────────
    private static final Color C_HEADER = new Color(31, 97, 141);
    private static final Color C_ADD    = new Color(39, 174, 96);
    private static final Color C_UPD    = new Color(243, 156, 18);
    private static final Color C_DEL    = new Color(192, 57, 43);
    private static final Color C_REF    = new Color(52, 152, 219);
    private static final Color C_BG     = new Color(245, 248, 250);

    // ── Department tab widgets ────────────────────────────────────────────────
    private DefaultTableModel deptModel;
    private JTable            deptTable;
    private JTextField        tfDeptTitle   = field();
    private JTextField        tfDeptAddress = field();
    private JLabel            lblDeptStatus = status();

    // ── Employee tab widgets ──────────────────────────────────────────────────
    private DefaultTableModel empModel;
    private JTable            empTable;
    private JTextField        tfEmpName = field();
    private JTextField        tfEmpJob  = field();
    private JComboBox<Department> cbDept = new JComboBox<>();
    private JLabel            lblEmpStatus = status();

    // ── JOIN tab widgets ──────────────────────────────────────────────────────
    private DefaultTableModel joinModel;
    private JTable            joinTable;

    // ─────────────────────────────────────────────────────────────────────────

    public MainApp() {
        super("Company CRUD – MS Access (UCanAccess)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("🏢  Departments", buildDeptPanel());
        tabs.addTab("👤  Employees",   buildEmpPanel());
        tabs.addTab("🔗  JOIN View",   buildJoinPanel());

        add(buildTitleBar(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { DatabaseConnection.close(); }
        });

        // initial load
        refreshDeptTable();
        refreshEmpTable();
        refreshDeptCombo();
        refreshJoinTable();
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TITLE / STATUS BARS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildTitleBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        p.setBackground(C_HEADER);
        JLabel lbl = new JLabel("Company Database Manager – MS Access");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lbl.setForeground(Color.WHITE);
        p.add(lbl);
        return p;
    }

    private JLabel buildStatusBar() {
        JLabel bar = new JLabel("  Database: " + DatabaseConnection.getDbPath());
        bar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bar.setForeground(new Color(80, 80, 80));
        bar.setBorder(new EmptyBorder(3, 8, 3, 8));
        return bar;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DEPARTMENT PANEL
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildDeptPanel() {
        JPanel main = panel(new BorderLayout(8, 8));

        deptModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Address"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        deptTable = styledTable(deptModel);
        main.add(new JScrollPane(deptTable), BorderLayout.CENTER);

        // ── form ──
        JPanel form = titledPanel("Department Details");
        GridBagConstraints gc = gbc();
        addRow(form, gc, 0, "Title:",   tfDeptTitle);
        addRow(form, gc, 1, "Address:", tfDeptAddress);

        // ── buttons ──
        JButton btnAdd = btn("➕ Add",    C_ADD);
        JButton btnUpd = btn("✏ Update",  C_UPD);
        JButton btnDel = btn("🗑 Delete",  C_DEL);
        JButton btnRef = btn("🔄 Refresh", C_REF);

        // ── row selection fills form ──
        deptTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && deptTable.getSelectedRow() >= 0) {
                int row = deptTable.getSelectedRow();
                tfDeptTitle.setText(  str(deptModel, row, 1));
                tfDeptAddress.setText(str(deptModel, row, 2));
            }
        });

        // ── ADD ──
        btnAdd.addActionListener(e -> {
            if (tfDeptTitle.getText().isBlank()) { err("Title is required."); return; }
            try {
                deptDAO.insert(new Department(tfDeptTitle.getText().trim(),
                                              tfDeptAddress.getText().trim()));
                lblDeptStatus.setText("✔ Department added.");
                clearDept(); refreshDeptTable(); refreshDeptCombo(); refreshJoinTable();
            } catch (SQLException ex) { err(ex.getMessage()); }
        });

        // ── UPDATE ──
        btnUpd.addActionListener(e -> {
            if (deptTable.getSelectedRow() < 0) { err("Select a row first."); return; }
            int id = (int) deptModel.getValueAt(deptTable.getSelectedRow(), 0);
            try {
                deptDAO.update(new Department(id, tfDeptTitle.getText().trim(),
                                                  tfDeptAddress.getText().trim()));
                lblDeptStatus.setText("✔ Department updated.");
                refreshDeptTable(); refreshDeptCombo(); refreshJoinTable();
            } catch (SQLException ex) { err(ex.getMessage()); }
        });

        // ── DELETE ──
        btnDel.addActionListener(e -> {
            if (deptTable.getSelectedRow() < 0) { err("Select a row first."); return; }
            int id = (int) deptModel.getValueAt(deptTable.getSelectedRow(), 0);
            if (!confirm("Delete department ID " + id + "?\n" +
                         "All employees in this department will be unassigned.")) return;
            try {
                deptDAO.delete(id);
                lblDeptStatus.setText("✔ Department deleted.");
                clearDept(); refreshDeptTable(); refreshDeptCombo(); refreshJoinTable(); refreshEmpTable();
            } catch (SQLException ex) { err(ex.getMessage()); }
        });

        // ── REFRESH ──
        btnRef.addActionListener(e -> { clearDept(); refreshDeptTable(); lblDeptStatus.setText("✔ Refreshed."); });

        main.add(southPanel(lblDeptStatus, form, btnAdd, btnUpd, btnDel, btnRef), BorderLayout.SOUTH);
        return main;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // EMPLOYEE PANEL
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildEmpPanel() {
        JPanel main = panel(new BorderLayout(8, 8));

        empModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Job", "Dept ID"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        empTable = styledTable(empModel);
        main.add(new JScrollPane(empTable), BorderLayout.CENTER);

        // ── form ──
        JPanel form = titledPanel("Employee Details");
        GridBagConstraints gc = gbc();
        addRow(form, gc, 0, "Name:", tfEmpName);
        addRow(form, gc, 1, "Job:",  tfEmpJob);
        gc.gridx = 0; gc.gridy = 2; form.add(lbl("Department:"), gc);
        gc.gridx = 1; cbDept.setPreferredSize(new Dimension(200, 26)); form.add(cbDept, gc);

        // ── buttons ──
        JButton btnAdd = btn("➕ Add",    C_ADD);
        JButton btnUpd = btn("✏ Update",  C_UPD);
        JButton btnDel = btn("🗑 Delete",  C_DEL);
        JButton btnRef = btn("🔄 Refresh", C_REF);

        // ── row selection fills form ──
        empTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && empTable.getSelectedRow() >= 0) {
                int row = empTable.getSelectedRow();
                tfEmpName.setText(str(empModel, row, 1));
                tfEmpJob.setText( str(empModel, row, 2));
                int deptId = (int) empModel.getValueAt(row, 3);
                for (int i = 0; i < cbDept.getItemCount(); i++) {
                    if (cbDept.getItemAt(i).getId() == deptId) { cbDept.setSelectedIndex(i); break; }
                }
            }
        });

        // ── ADD ──
        btnAdd.addActionListener(e -> {
            if (tfEmpName.getText().isBlank()) { err("Name is required."); return; }
            Department sel = (Department) cbDept.getSelectedItem();
            if (sel == null) { err("Select a department."); return; }
            try {
                empDAO.insert(new Employee(tfEmpName.getText().trim(),
                                           tfEmpJob.getText().trim(), sel.getId()));
                lblEmpStatus.setText("✔ Employee added.");
                clearEmp(); refreshEmpTable(); refreshJoinTable();
            } catch (SQLException ex) { err(ex.getMessage()); }
        });

        // ── UPDATE ──
        btnUpd.addActionListener(e -> {
            if (empTable.getSelectedRow() < 0) { err("Select a row first."); return; }
            int id  = (int) empModel.getValueAt(empTable.getSelectedRow(), 0);
            Department sel = (Department) cbDept.getSelectedItem();
            try {
                empDAO.update(new Employee(id, tfEmpName.getText().trim(),
                                              tfEmpJob.getText().trim(),
                                              sel != null ? sel.getId() : 0));
                lblEmpStatus.setText("✔ Employee updated.");
                refreshEmpTable(); refreshJoinTable();
            } catch (SQLException ex) { err(ex.getMessage()); }
        });

        // ── DELETE ──
        btnDel.addActionListener(e -> {
            if (empTable.getSelectedRow() < 0) { err("Select a row first."); return; }
            int id = (int) empModel.getValueAt(empTable.getSelectedRow(), 0);
            if (!confirm("Delete employee ID " + id + "?")) return;
            try {
                empDAO.delete(id);
                lblEmpStatus.setText("✔ Employee deleted.");
                clearEmp(); refreshEmpTable(); refreshJoinTable();
            } catch (SQLException ex) { err(ex.getMessage()); }
        });

        // ── REFRESH ──
        btnRef.addActionListener(e -> { clearEmp(); refreshEmpTable(); lblEmpStatus.setText("✔ Refreshed."); });

        main.add(southPanel(lblEmpStatus, form, btnAdd, btnUpd, btnDel, btnRef), BorderLayout.SOUTH);
        return main;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // JOIN PANEL
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildJoinPanel() {
        JPanel main = panel(new BorderLayout(8, 8));

        joinModel = new DefaultTableModel(
                new String[]{"Emp ID", "Employee Name", "Job",
                             "Dept ID", "Department", "Address"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        joinTable = styledTable(joinModel);

        JLabel title = new JLabel("Employee ⟶ Department   (INNER JOIN)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(C_HEADER);
        title.setBorder(new EmptyBorder(0, 4, 6, 0));

        JButton btnRef = btn("🔄 Refresh", C_REF);
        btnRef.addActionListener(e -> refreshJoinTable());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(C_BG);
        top.add(title, BorderLayout.WEST);
        top.add(btnRef, BorderLayout.EAST);

        main.add(top, BorderLayout.NORTH);
        main.add(new JScrollPane(joinTable), BorderLayout.CENTER);
        return main;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // REFRESH HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private void refreshDeptTable() {
        deptModel.setRowCount(0);
        try {
            for (Department d : deptDAO.getAll())
                deptModel.addRow(new Object[]{d.getId(), d.getTitle(), d.getAddress()});
        } catch (SQLException ex) { err(ex.getMessage()); }
    }

    private void refreshEmpTable() {
        empModel.setRowCount(0);
        try {
            for (Employee emp : empDAO.getAll())
                empModel.addRow(new Object[]{
                    emp.getEmployeeId(), emp.getName(), emp.getJob(), emp.getDepartmentId()});
        } catch (SQLException ex) { err(ex.getMessage()); }
    }

    private void refreshDeptCombo() {
        cbDept.removeAllItems();
        try { for (Department d : deptDAO.getAll()) cbDept.addItem(d); }
        catch (SQLException ex) { err(ex.getMessage()); }
    }

    private void refreshJoinTable() {
        joinModel.setRowCount(0);
        try (ResultSet rs = empDAO.getEmployeesWithDepartment()) {
            while (rs.next())
                joinModel.addRow(new Object[]{
                    rs.getInt("employee_id"),
                    rs.getString("employee_name"),
                    rs.getString("job"),
                    rs.getInt("dept_id"),
                    rs.getString("dept_title"),
                    rs.getString("dept_address")});
        } catch (SQLException ex) { err(ex.getMessage()); }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // CLEAR HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private void clearDept() { tfDeptTitle.setText(""); tfDeptAddress.setText(""); deptTable.clearSelection(); }
    private void clearEmp()  { tfEmpName.setText(""); tfEmpJob.setText(""); empTable.clearSelection(); }

    // ══════════════════════════════════════════════════════════════════════════
    // UI FACTORY HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private JTextField field() {
        JTextField tf = new JTextField(22);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return tf;
    }

    private JLabel status() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        l.setForeground(new Color(0, 100, 0));
        return l;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return l;
    }

    private JButton btn(String label, Color bg) {
        JButton b = new JButton(label);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 30));
        return b;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(24); t.setFillsViewportHeight(true);
        t.setGridColor(new Color(200, 210, 220));
        t.setSelectionBackground(new Color(173, 216, 230));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(C_HEADER);
        t.getTableHeader().setForeground(Color.WHITE);
        return t;
    }

    private JPanel panel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        return p;
    }

    private JPanel titledPanel(String title) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_BG);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(C_HEADER),
                title, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), C_HEADER));
        return p;
    }

    private GridBagConstraints gbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.anchor = GridBagConstraints.WEST;
        return gc;
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JComponent comp) {
        gc.gridx = 0; gc.gridy = row; p.add(lbl(label), gc);
        gc.gridx = 1; p.add(comp, gc);
    }

    private JPanel southPanel(JLabel statusLbl, JPanel form, JButton... btns) {
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        btnRow.setBackground(C_BG);
        for (JButton b : btns) btnRow.add(b);
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.add(statusLbl, BorderLayout.NORTH);
        p.add(form,      BorderLayout.CENTER);
        p.add(btnRow,    BorderLayout.SOUTH);
        return p;
    }

    private String str(DefaultTableModel m, int row, int col) {
        Object v = m.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    private void err(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ENTRY POINT
    // ══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(MainApp::new);
    }
}