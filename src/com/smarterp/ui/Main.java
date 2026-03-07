package com.smarterp.ui;

import com.smarterp.service.ProductService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private final ProductService service = new ProductService();

    private JFrame frame;
    private JButton btnQlSanPham, btnQlKhachHang, btnQlKho, btnDangXuat;

    private JTextField txtSearch;
    private JButton btnSearch, btnAdd, btnDelete, btnEdit, btnRefresh;

    private JTable table;

    // Pagination
    private JButton btnPrev, btnNext;
    private JLabel lblPageInfo;
    private JPanel paginationBar;

    private ViewMode currentMode = ViewMode.PRODUCTS;
    private String currentKeyword = "";
    private int pageSize = 10;
    private int currentPage = 1;
    private int totalPages = 1;

    // Login state
    private String currentUsername = "";
    private int currentRoleId = -1; // 1=Admin, 2=Sales

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    public void start() {
        showLogin(); // chạy là hiện login
    }

    // ================= LOGIN =================
    private void showLogin() {
        while (true) {
            JTextField tfUser = new JTextField();
            JPasswordField tfPass = new JPasswordField();

            JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
            panel.add(new JLabel("Username:"));
            panel.add(tfUser);
            panel.add(new JLabel("Password:"));
            panel.add(tfPass);

            int ok = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Đăng nhập SmartERP",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (ok != JOptionPane.OK_OPTION) {
                System.exit(0);
                return;
            }

            String username = tfUser.getText().trim();
            String password = new String(tfPass.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ username và password.");
                continue;
            }

            ProductService.AuthResult auth = service.authenticate(username, password);
            if (!auth.success) {
                JOptionPane.showMessageDialog(null, "Sai username hoặc password!");
                continue;
            }

            // login ok
            currentUsername = username;
            currentRoleId = auth.roleId;

            if (currentRoleId == 2) {
                new UserAppUI(service, currentUsername, this::restartToLogin).show();
            } else {
                buildNewUI();
                loadData();
            }
            break;
        }
    }

    // ================= UI =================
    private void buildNewUI() {
        frame = new JFrame(getTitle());
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1400, 800);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(14, 14, 14, 14));
        root.setBackground(new Color(245, 236, 255));

        // Top Navigation
        JPanel topNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 8));
        topNav.setOpaque(false);

        btnQlSanPham = createNavButton("QL Sản Phẩm", true);
        btnQlKhachHang = createNavButton("QL Khách Hàng", false);
        btnQlKho = createNavButton("QL Kho", false);
        btnDangXuat = createNavButton("Đăng Xuất", false);

        btnQlSanPham.addActionListener(e -> switchMode(ViewMode.PRODUCTS));
        btnQlKhachHang.addActionListener(e -> switchMode(ViewMode.CUSTOMERS));
        btnQlKho.addActionListener(e -> switchMode(ViewMode.WAREHOUSE));
        btnDangXuat.addActionListener(e -> logout());

        topNav.add(btnQlSanPham);
        topNav.add(btnQlKhachHang);
        topNav.add(btnQlKho);
        topNav.add(btnDangXuat);

        // Action bar
        JPanel actionBar = new JPanel();
        actionBar.setOpaque(false);
        actionBar.setLayout(new BoxLayout(actionBar, BoxLayout.X_AXIS));
        actionBar.add(Box.createHorizontalGlue());

        txtSearch = new JTextField();
        txtSearch.setMaximumSize(new Dimension(260, 36));
        txtSearch.setPreferredSize(new Dimension(260, 36));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // ✅ ICON PNG (không dùng unicode)
        btnSearch = createActionIconButtonFromFile("icons/search.jpg");
        btnRefresh = createActionIconButtonFromFile("icons/refresh.jpg");

        btnAdd = createActionButton("Thêm mới");
        btnDelete = createActionButton("Xóa");
        btnEdit = createActionButton("Sửa");

        btnSearch.addActionListener(e -> {
            currentKeyword = txtSearch.getText().trim();
            currentPage = 1;
            loadData();
        });

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            currentKeyword = "";
            currentPage = 1;
            loadData();
        });

        btnAdd.addActionListener(e -> onAdd());
        btnDelete.addActionListener(e -> onDelete());
        btnEdit.addActionListener(e -> onEdit());

        actionBar.add(txtSearch);
        actionBar.add(Box.createHorizontalStrut(10));
        actionBar.add(btnSearch);
        actionBar.add(Box.createHorizontalStrut(10));
        actionBar.add(btnAdd);
        actionBar.add(Box.createHorizontalStrut(10));
        actionBar.add(btnDelete);
        actionBar.add(Box.createHorizontalStrut(10));
        actionBar.add(btnEdit);
        actionBar.add(Box.createHorizontalStrut(14));
        actionBar.add(btnRefresh);

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(topNav);
        header.add(Box.createVerticalStrut(10));
        header.add(actionBar);
        header.add(Box.createVerticalStrut(10));

        // Table
        table = new JTable();
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70), 1));

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(true);
        tableWrap.setBackground(new Color(230, 230, 230));
        tableWrap.setBorder(new EmptyBorder(12, 12, 12, 12));
        tableWrap.add(tableScroll, BorderLayout.CENTER);

        // Pagination
        btnPrev = createPageButton("‹");
        btnNext = createPageButton("›");
        lblPageInfo = new JLabel("1 / 1");
        lblPageInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        btnPrev.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadData();
            }
        });

        btnNext.addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadData();
            }
        });

        paginationBar = buildPaginationBar();

        // Compose
        root.add(header, BorderLayout.NORTH);
        root.add(tableWrap, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(paginationBar, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    // ================= LOGOUT =================
    private void restartToLogin() {
        currentUsername = "";
        currentRoleId = -1;
        currentMode = ViewMode.PRODUCTS;
        currentKeyword = "";
        currentPage = 1;
        totalPages = 1;
        showLogin();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(frame, "Đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        currentUsername = "";
        currentRoleId = -1;
        currentMode = ViewMode.PRODUCTS;
        currentKeyword = "";
        currentPage = 1;
        totalPages = 1;

        frame.dispose();
        showLogin();
    }

    // ================= DATA =================
    private void loadData() {
        if (currentMode == ViewMode.WAREHOUSE) {
            table.setModel(new SimpleMessageTableModel("QL Kho tạm thời chưa có chức năng."));
            totalPages = 1;
            currentPage = 1;
            if (paginationBar != null) refreshPaginationButtons(paginationBar);
            return;
        }

        int offset = (currentPage - 1) * pageSize;

        if (currentMode == ViewMode.PRODUCTS) {
            int total = service.countProducts(currentKeyword);
            totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
            if (currentPage > totalPages) currentPage = totalPages;

            List<ProductService.ProductRow> rows = service.getProducts(currentKeyword, pageSize, offset);
            table.setModel(new ProductsTableModel(rows));
        } else {
            int total = service.countCustomers(currentKeyword);
            totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
            if (currentPage > totalPages) currentPage = totalPages;

            List<ProductService.CustomerRow> rows = service.getCustomers(currentKeyword, pageSize, offset);
            table.setModel(new CustomersTableModel(rows));
        }

        if (paginationBar != null) refreshPaginationButtons(paginationBar);
    }

    private void switchMode(ViewMode mode) {
        currentMode = mode;

        setNavActive(btnQlSanPham, mode == ViewMode.PRODUCTS);
        setNavActive(btnQlKhachHang, mode == ViewMode.CUSTOMERS);
        setNavActive(btnQlKho, mode == ViewMode.WAREHOUSE);
        setNavActive(btnDangXuat, false);

        boolean enabled = (mode != ViewMode.WAREHOUSE);
        txtSearch.setEnabled(enabled);
        btnSearch.setEnabled(enabled);
        btnAdd.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
        btnEdit.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);

        currentKeyword = "";
        txtSearch.setText("");
        currentPage = 1;

        loadData();
        frame.setTitle(getTitle());
    }

    // ================= ACTIONS =================
    private void onAdd() {
        if (currentMode == ViewMode.PRODUCTS) addProductDialog();
        else if (currentMode == ViewMode.CUSTOMERS) addCustomerDialog();
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Hãy chọn 1 dòng để xóa.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame, "Bạn chắc chắn muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (currentMode == ViewMode.PRODUCTS) {
            int id = (int) table.getValueAt(row, 0);
            service.deleteProduct(id);
        } else if (currentMode == ViewMode.CUSTOMERS) {
            int id = (int) table.getValueAt(row, 0);
            service.deleteCustomer(id);
        }
        loadData();
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Hãy chọn 1 dòng để sửa.");
            return;
        }

        if (currentMode == ViewMode.PRODUCTS) {
            int id = (int) table.getValueAt(row, 0);
            String name = String.valueOf(table.getValueAt(row, 1));
            long price = parseLong(table.getValueAt(row, 2));
            int stock = (int) table.getValueAt(row, 3);
            editProductDialog(id, name, price, stock);
        } else if (currentMode == ViewMode.CUSTOMERS) {
            int id = (int) table.getValueAt(row, 0);
            String fullName = String.valueOf(table.getValueAt(row, 1));
            String phone = String.valueOf(table.getValueAt(row, 2));
            String email = String.valueOf(table.getValueAt(row, 3));
            editCustomerDialog(id, fullName, phone, email);
        }
    }

    private void addProductDialog() {
        JTextField tfName = new JTextField();
        JTextField tfPrice = new JTextField();
        JTextField tfStock = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Tên sản phẩm:"));
        panel.add(tfName);
        panel.add(new JLabel("Đơn giá:"));
        panel.add(tfPrice);
        panel.add(new JLabel("Số lượng:"));
        panel.add(tfStock);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Thêm sản phẩm", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String name = tfName.getText().trim();
        long price = safeParseLong(tfPrice.getText().trim());
        int stock = safeParseInt(tfStock.getText().trim());

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Tên sản phẩm không được để trống.");
            return;
        }

        service.addProduct(name, price, stock);
        loadData();
    }

    private void editProductDialog(int id, String name, long price, int stock) {
        JTextField tfName = new JTextField(name);
        JTextField tfPrice = new JTextField(String.valueOf(price));
        JTextField tfStock = new JTextField(String.valueOf(stock));

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Tên sản phẩm:"));
        panel.add(tfName);
        panel.add(new JLabel("Đơn giá:"));
        panel.add(tfPrice);
        panel.add(new JLabel("Số lượng:"));
        panel.add(tfStock);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Sửa sản phẩm", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String newName = tfName.getText().trim();
        long newPrice = safeParseLong(tfPrice.getText().trim());
        int newStock = safeParseInt(tfStock.getText().trim());

        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Tên sản phẩm không được để trống.");
            return;
        }

        service.updateProduct(id, newName, newPrice, newStock);
        loadData();
    }

    private void addCustomerDialog() {
        JTextField tfName = new JTextField();
        JTextField tfPhone = new JTextField();
        JTextField tfEmail = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Họ tên:"));
        panel.add(tfName);
        panel.add(new JLabel("Số điện thoại:"));
        panel.add(tfPhone);
        panel.add(new JLabel("Email:"));
        panel.add(tfEmail);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Thêm khách hàng", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String fullName = tfName.getText().trim();
        String phone = tfPhone.getText().trim();
        String email = tfEmail.getText().trim();

        if (fullName.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Họ tên không được để trống.");
            return;
        }

        service.addCustomer(fullName, phone, email);
        loadData();
    }

    private void editCustomerDialog(int id, String fullName, String phone, String email) {
        JTextField tfName = new JTextField(fullName);
        JTextField tfPhone = new JTextField(phone);
        JTextField tfEmail = new JTextField(email);

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Họ tên:"));
        panel.add(tfName);
        panel.add(new JLabel("Số điện thoại:"));
        panel.add(tfPhone);
        panel.add(new JLabel("Email:"));
        panel.add(tfEmail);

        int ok = JOptionPane.showConfirmDialog(frame, panel, "Sửa khách hàng", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String newName = tfName.getText().trim();
        String newPhone = tfPhone.getText().trim();
        String newEmail = tfEmail.getText().trim();

        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Họ tên không được để trống.");
            return;
        }

        service.updateCustomer(id, newName, newPhone, newEmail);
        loadData();
    }

    // ================= UI helpers =================
    private String getTitle() {
        String role = (currentRoleId == 1) ? "Admin" : "Sales";
        return "SmartERP Management - User: " + currentUsername + " [" + role + "]";
    }

    private JButton createNavButton(String text, boolean active) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 48));
        setNavActive(b, active);
        return b;
    }

    private void setNavActive(JButton b, boolean active) {
        if (active) {
            b.setBackground(Color.BLACK);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(Color.BLACK);
            b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        }
        b.setOpaque(true);
    }

    private JButton createActionButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(110, 36));
        b.setBackground(new Color(220, 220, 220));
        b.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1));
        b.setOpaque(true);
        return b;
    }

    // ✅ NEW: load icon bằng đường dẫn file system (icons/search.png)
    private JButton createActionIconButtonFromFile(String relativePath) {
        JButton b;

        File f = new File(relativePath);
        if (f.exists() && f.isFile()) {
            ImageIcon icon = new ImageIcon(f.getAbsolutePath());
            Image scaled = icon.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
            b = new JButton(new ImageIcon(scaled));
        } else {
            // fallback: nếu thiếu file icon
            b = new JButton("?");
            b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(44, 36));
        b.setBackground(new Color(245, 245, 245));
        b.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1));
        b.setOpaque(true);
        return b;
    }

    private JPanel buildPaginationBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        bar.setOpaque(false);
        refreshPaginationButtons(bar);
        return bar;
    }

    private void refreshPaginationButtons(JPanel bar) {
        bar.removeAll();

        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);

        bar.add(btnPrev);

        int maxButtons = 9;
        int start = Math.max(1, currentPage - 4);
        int end = Math.min(totalPages, start + maxButtons - 1);
        start = Math.max(1, end - maxButtons + 1);

        for (int p = start; p <= end; p++) {
            JButton b = createPageButton(String.valueOf(p));
            boolean active = (p == currentPage);
            stylePageButton(b, active);

            int page = p;
            b.addActionListener(e -> {
                currentPage = page;
                loadData();
            });

            bar.add(b);
        }

        bar.add(btnNext);

        lblPageInfo.setText(currentPage + " / " + totalPages);
        bar.add(Box.createHorizontalStrut(10));
        bar.add(lblPageInfo);

        bar.revalidate();
        bar.repaint();
    }

    private JButton createPageButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(34, 28));
        stylePageButton(b, false);
        return b;
    }

    private void stylePageButton(JButton b, boolean active) {
        if (active) {
            b.setBackground(Color.BLACK);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        } else {
            b.setBackground(Color.WHITE);
            b.setForeground(Color.BLACK);
            b.setBorder(BorderFactory.createLineBorder(new Color(170, 170, 170), 1));
        }
        b.setOpaque(true);
    }

    private long safeParseLong(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return 0; }
    }

    private int safeParseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private long parseLong(Object o) {
        if (o == null) return 0;
        try { return Long.parseLong(o.toString().replace(",", "")); }
        catch (Exception e) { return 0; }
    }

    private enum ViewMode {
        PRODUCTS, CUSTOMERS, WAREHOUSE
    }

    // ================= Table Models =================
    private static class ProductsTableModel extends AbstractTableModel {
        private final String[] cols = {"Mã Sản Phẩm", "Tên Sản Phẩm", "Đơn Giá", "Số Lượng"};
        private final List<ProductService.ProductRow> data;

        ProductsTableModel(List<ProductService.ProductRow> data) {
            this.data = data != null ? data : new ArrayList<>();
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ProductService.ProductRow r = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.productId;
                case 1 -> r.name;
                case 2 -> r.price;
                case 3 -> r.stock;
                default -> "";
            };
        }
    }

    private static class CustomersTableModel extends AbstractTableModel {
        private final String[] cols = {"Mã KH", "Họ Tên", "SĐT", "Email"};
        private final List<ProductService.CustomerRow> data;

        CustomersTableModel(List<ProductService.CustomerRow> data) {
            this.data = data != null ? data : new ArrayList<>();
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ProductService.CustomerRow r = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.customerId;
                case 1 -> r.fullName;
                case 2 -> r.phone;
                case 3 -> r.email;
                default -> "";
            };
        }
    }

    private static class SimpleMessageTableModel extends AbstractTableModel {
        private final String message;
        SimpleMessageTableModel(String message) { this.message = message; }

        @Override public int getRowCount() { return 1; }
        @Override public int getColumnCount() { return 1; }
        @Override public String getColumnName(int column) { return "Thông báo"; }
        @Override public Object getValueAt(int rowIndex, int columnIndex) { return message; }
    }
}
