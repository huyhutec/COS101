package com.smarterp.service;

import com.smarterp.config.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProductService {

    public ProductService() {
        ensureDatabaseSchemaAndSeed();
    }

    /**
     * Ensure all required tables exist and seed default data when they are empty.
     */
    private void ensureDatabaseSchemaAndSeed() {
        ensureUsersTableAndSeed();
        ensureProductsTableAndSeed();
        ensureCustomersTableAndSeed();
        ensureWarehouseTablesAndSeed();
    }

    /**
     * Ensure warehouse/location tables exist and seed default locations.
     */
    private void ensureWarehouseTablesAndSeed() {
        String createLocation = "CREATE TABLE IF NOT EXISTS inventory_locations (" +
                "  location_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  name VARCHAR(100) NOT NULL UNIQUE," +
                "  address VARCHAR(255) DEFAULT ''" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        String createProductWarehouse = "CREATE TABLE IF NOT EXISTS product_warehouse (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  product_id INT NOT NULL," +
                "  location_id INT NOT NULL," +
                "  stock INT NOT NULL DEFAULT 0," +
                "  last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "  UNIQUE KEY unique_location_product (product_id, location_id)," +
                "  FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE ON UPDATE CASCADE," +
                "  FOREIGN KEY (location_id) REFERENCES inventory_locations(location_id) ON DELETE CASCADE ON UPDATE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        String countLocation = "SELECT COUNT(*) FROM inventory_locations";
        String insertLocation = "INSERT INTO inventory_locations (name, address) VALUES (?, ?)";

        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement()) {
            st.execute(createLocation);
            st.execute(createProductWarehouse);

            try (PreparedStatement ps = c.prepareStatement(countLocation);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement(insertLocation)) {
                        ins.setString(1, "Kho A"); ins.setString(2, "Khu A"); ins.executeUpdate();
                        ins.setString(1, "Kho B"); ins.setString(2, "Khu B"); ins.executeUpdate();
                        ins.setString(1, "Kho C"); ins.setString(2, "Khu C"); ins.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Ensure the users table exists and seed default accounts when empty.
     * This helps avoid "login always fails" when the database is empty.
     */
    private void ensureUsersTableAndSeed() {
        String createSql = "CREATE TABLE IF NOT EXISTS users (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  username VARCHAR(100) NOT NULL UNIQUE," +
                "  password VARCHAR(100) NOT NULL," +
                "  role_id INT NOT NULL" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        String countSql = "SELECT COUNT(*) FROM users";
        String insertSql = "INSERT INTO users (username, password, role_id) VALUES (?, ?, ?)";

        try (Connection c = DatabaseConfig.getConnection()) {
            // Debug: show which database we are connected to (helps diagnose "user exists but login fails" issues)
            try (Statement st = c.createStatement();
                 ResultSet db = st.executeQuery("SELECT DATABASE()")) {
                if (db.next()) {
                    System.out.println("[DEBUG] Connected to database: " + db.getString(1));
                }
            } catch (Exception ignored) {
                // best effort - do not fail startup if unable to query current database
            }

            try (Statement st = c.createStatement()) {
                st.execute(createSql);
            }

            try (PreparedStatement ps = c.prepareStatement(countSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement(insertSql)) {
                        ins.setString(1, "admin");
                        ins.setString(2, "123");
                        ins.setInt(3, 1);
                        ins.executeUpdate();

                        ins.setString(1, "sales");
                        ins.setString(2, "123");
                        ins.setInt(3, 2);
                        ins.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void ensureProductsTableAndSeed() {
        String createSql = "CREATE TABLE IF NOT EXISTS products (" +
                "  product_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  name VARCHAR(255) NOT NULL," +
                "  category VARCHAR(255) DEFAULT 'Sản phẩm tổng hợp'," +
                "  description TEXT DEFAULT ''," +
                "  price BIGINT NOT NULL DEFAULT 0," +
                "  stock INT NOT NULL DEFAULT 0," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        String countSql = "SELECT COUNT(*) FROM products";
        String insertSql = "INSERT INTO products(name, category, description, price, stock) VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement()) {
            st.execute(createSql);
            st.execute("ALTER TABLE products ADD COLUMN IF NOT EXISTS category VARCHAR(255) DEFAULT 'Sản phẩm tổng hợp'");
            st.execute("ALTER TABLE products ADD COLUMN IF NOT EXISTS description TEXT DEFAULT ''");
            st.execute("ALTER TABLE products ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");

            try (PreparedStatement ps = c.prepareStatement(countSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement(insertSql)) {
                        ins.setString(1, "Máy khoan điện"); ins.setString(2, "Thiết bị điện"); ins.setString(3, "Máy khoan dùng cho công trình và gia đình."); ins.setLong(4, 1200000L); ins.setInt(5, 18); ins.executeUpdate();
                        ins.setString(1, "Máy hàn TIG"); ins.setString(2, "Thiết bị cơ khí"); ins.setString(3, "Máy hàn chuyên nghiệp cho kim loại."); ins.setLong(4, 4500000L); ins.setInt(5, 8); ins.executeUpdate();
                        ins.setString(1, "Ống thép chịu lực"); ins.setString(2, "Phụ kiện"); ins.setString(3, "Ống thép chịu áp lực cao."); ins.setLong(4, 220000L); ins.setInt(5, 80); ins.executeUpdate();
                        ins.setString(1, "Băng khoá kẽm"); ins.setString(2, "Phụ kiện"); ins.setString(3, "Băng khoá chống gỉ, bền bỉ."); ins.setLong(4, 170000L); ins.setInt(5, 120); ins.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        ensureStockMovementsTable();
    }

    private void ensureStockMovementsTable() {
        String createSql = "CREATE TABLE IF NOT EXISTS stock_movements (" +
                "  move_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  product_id INT NOT NULL," +
                "  change_amount INT NOT NULL," +
                "  type VARCHAR(30) NOT NULL," +
                "  reason VARCHAR(255) DEFAULT ''," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  created_by VARCHAR(100) DEFAULT 'system'," +
                "  FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement()) {
            st.execute(createSql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void ensureCustomersTableAndSeed() {
        String createSql = "CREATE TABLE IF NOT EXISTS customers (" +
                "  customer_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  full_name VARCHAR(255) NOT NULL," +
                "  phone VARCHAR(50)," +
                "  email VARCHAR(255)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        String countSql = "SELECT COUNT(*) FROM customers";
        String insertSql = "INSERT INTO customers(full_name, phone, email) VALUES (?, ?, ?)";

        try (Connection c = DatabaseConfig.getConnection();
             Statement st = c.createStatement()) {
            st.execute(createSql);

            try (PreparedStatement ps = c.prepareStatement(countSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement(insertSql)) {
                        ins.setString(1, "Công ty ABC"); ins.setString(2, "0901234567"); ins.setString(3, "abc@company.com"); ins.executeUpdate();
                        ins.setString(1, "Công ty XYZ"); ins.setString(2, "0912345678"); ins.setString(3, "xyz@company.com"); ins.executeUpdate();
                        ins.setString(1, "Cửa hàng 123"); ins.setString(2, "0987654321"); ins.setString(3, "shop123@example.com"); ins.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<InventoryLocation> getAllLocations() {
        List<InventoryLocation> list = new ArrayList<>();
        String sql = "SELECT location_id, name, address FROM inventory_locations ORDER BY location_id";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new InventoryLocation(rs.getInt("location_id"), rs.getString("name"), rs.getString("address")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ProductWarehouse> getProductWarehouse(int productId) {
        List<ProductWarehouse> list = new ArrayList<>();
        String sql = "SELECT pw.id, pw.product_id, pw.location_id, pw.stock, l.name AS location_name " +
                "FROM product_warehouse pw " +
                "JOIN inventory_locations l ON pw.location_id = l.location_id " +
                "WHERE pw.product_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductWarehouse(
                            rs.getInt("id"),
                            rs.getInt("product_id"),
                            rs.getInt("location_id"),
                            rs.getInt("stock"),
                            rs.getString("location_name")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean setProductWarehouseStock(int productId, int locationId, int delta) {
        String sqlUpsert = "INSERT INTO product_warehouse (product_id, location_id, stock) " +
                "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE stock = stock + ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlUpsert)) {
            ps.setInt(1, productId);
            ps.setInt(2, locationId);
            ps.setInt(3, delta);
            ps.setInt(4, delta);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static class InventoryLocation {
        public final int locationId;
        public final String name;
        public final String address;

        public InventoryLocation(int locationId, String name, String address) {
            this.locationId = locationId;
            this.name = name;
            this.address = address;
        }
    }

    public static class ProductWarehouse {
        public final int id;
        public final int productId;
        public final int locationId;
        public final int stock;
        public final String locationName;

        public ProductWarehouse(int id, int productId, int locationId, int stock, String locationName) {
            this.id = id;
            this.productId = productId;
            this.locationId = locationId;
            this.stock = stock;
            this.locationName = locationName;
        }
    }

    // ===== DTO Rows =====
    public static class ProductRow {
        public final int productId;
        public final String name;
        public final String category;
        public final long price;
        public final int stock;
        public final String createdAt;

        public ProductRow(int productId, String name, String category, long price, int stock, String createdAt) {
            this.productId = productId;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
            this.createdAt = createdAt;
        }
    }

    public static class CustomerRow {
        public final int customerId;
        public final String fullName;
        public final String phone;
        public final String email;

        public CustomerRow(int customerId, String fullName, String phone, String email) {
            this.customerId = customerId;
            this.fullName = fullName;
            this.phone = phone;
            this.email = email;
        }
    }

    public static class AuthResult {
        public final boolean success;
        public final int roleId;

        public AuthResult(boolean success, int roleId) {
            this.success = success;
            this.roleId = roleId;
        }
    }

    public static class ProductDetail {
        public final int productId;
        public final String name;
        public final long price;
        public final int stock;
        public final String category;
        public final String description;

        public ProductDetail(int productId, String name, long price, int stock, String category, String description) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.stock = stock;
            this.category = category;
            this.description = description;
        }
    }

    public static class StockMovementRow {
        public final int moveId;
        public final int productId;
        public final int changeAmount;
        public final String type;
        public final String reason;
        public final String createdAt;
        public final String createdBy;

        public StockMovementRow(int moveId, int productId, int changeAmount, String type, String reason, String createdAt, String createdBy) {
            this.moveId = moveId;
            this.productId = productId;
            this.changeAmount = changeAmount;
            this.type = type;
            this.reason = reason;
            this.createdAt = createdAt;
            this.createdBy = createdBy;
        }
    }

    // ===== PRODUCTS: list + count =====
    public int countProducts(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        boolean has = !kw.isEmpty();

        String sql = has
                ? "SELECT COUNT(*) FROM products WHERE name LIKE ?"
                : "SELECT COUNT(*) FROM products";

        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (has) ps.setString(1, "%" + kw + "%");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<ProductRow> getProducts(String keyword, int limit, int offset) {
        List<ProductRow> list = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim();
        boolean has = !kw.isEmpty();

        String sql = has
                ? "SELECT product_id, name, category, price, stock, created_at FROM products WHERE name LIKE ? ORDER BY product_id DESC LIMIT ? OFFSET ?"
                : "SELECT product_id, name, category, price, stock, created_at FROM products ORDER BY product_id DESC LIMIT ? OFFSET ?";

        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            int idx = 1;
            if (has) ps.setString(idx++, "%" + kw + "%");
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductRow(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getLong("price"),
                            rs.getInt("stock"),
                            rs.getString("created_at")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<ProductRow> getAllProducts() {
        List<ProductRow> list = new ArrayList<>();
        String sql = "SELECT product_id, name, category, price, stock, created_at FROM products ORDER BY product_id DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ProductRow(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getLong("price"),
                        rs.getInt("stock"),
                        rs.getString("created_at")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public ProductDetail getProductDetail(int productId) {
        String sql = "SELECT product_id, name, category, description, price, stock FROM products WHERE product_id = ? LIMIT 1";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    long price = rs.getLong("price");
                    int stock = rs.getInt("stock");
                    String category = rs.getString("category");
                    String description = rs.getString("description");
                    return new ProductDetail(productId, name, price, stock, category, description);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> getSuggestedCategories() {
        Set<String> categories = new LinkedHashSet<>();
        for (ProductRow row : getAllProducts()) {
            if (row.category != null && !row.category.isBlank()) {
                categories.add(row.category);
            }
        }
        if (categories.isEmpty()) {
            categories.add("Thiết bị cơ khí");
            categories.add("Thiết bị điện");
            categories.add("Phụ kiện");
            categories.add("Dụng cụ");
        }
        return new ArrayList<>(categories);
    }

    public void addProduct(String name, String category, String description, long price, int stock) {
        String sql = "INSERT INTO products(name, category, description, price, stock) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setString(3, description);
            ps.setLong(4, price);
            ps.setInt(5, stock);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateProduct(int productId, String name, String category, String description, long price, int stock) {
        String sql = "UPDATE products SET name=?, category=?, description=?, price=?, stock=? WHERE product_id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setString(3, description);
            ps.setLong(4, price);
            ps.setInt(5, stock);
            ps.setInt(6, productId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean changeStock(int productId, int delta) {
        if (delta == 0) return true;

        String sql = "UPDATE products SET stock = stock + ? WHERE product_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, productId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void addStockMovement(int productId, int changeAmount, String type, String reason, String createdBy) {
        String sql = "INSERT INTO stock_movements(product_id, change_amount, type, reason, created_by) VALUES(?,?,?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, changeAmount);
            ps.setString(3, type);
            ps.setString(4, reason);
            ps.setString(5, createdBy);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<StockMovementRow> getStockMovements(int productId, int limit, int offset) {
        List<StockMovementRow> list = new ArrayList<>();
        String sql = "SELECT move_id, product_id, change_amount, type, reason, created_at, created_by " +
                "FROM stock_movements WHERE product_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new StockMovementRow(
                            rs.getInt("move_id"),
                            rs.getInt("product_id"),
                            rs.getInt("change_amount"),
                            rs.getString("type"),
                            rs.getString("reason"),
                            rs.getString("created_at"),
                            rs.getString("created_by")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Integer getStockLevel(int productId) {
        String sql = "SELECT stock FROM products WHERE product_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== CUSTOMERS: list + count =====
    public int countCustomers(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        boolean has = !kw.isEmpty();

        String sql = has
                ? "SELECT COUNT(*) FROM customers WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ?"
                : "SELECT COUNT(*) FROM customers";

        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (has) {
                String like = "%" + kw + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<CustomerRow> getCustomers(String keyword, int limit, int offset) {
        List<CustomerRow> list = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim();
        boolean has = !kw.isEmpty();

        String sql = has
                ? "SELECT customer_id, full_name, phone, email FROM customers " +
                "WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ? " +
                "ORDER BY customer_id DESC LIMIT ? OFFSET ?"
                : "SELECT customer_id, full_name, phone, email FROM customers ORDER BY customer_id DESC LIMIT ? OFFSET ?";

        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            int idx = 1;
            if (has) {
                String like = "%" + kw + "%";
                ps.setString(idx++, like);
                ps.setString(idx++, like);
                ps.setString(idx++, like);
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CustomerRow(
                            rs.getInt("customer_id"),
                            rs.getString("full_name"),
                            rs.getString("phone"),
                            rs.getString("email")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void addCustomer(String fullName, String phone, String email) {
        String sql = "INSERT INTO customers(full_name, phone, email) VALUES(?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateCustomer(int customerId, String fullName, String phone, String email) {
        String sql = "UPDATE customers SET full_name=?, phone=?, email=? WHERE customer_id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setInt(4, customerId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteCustomer(int customerId) {
        String sql = "DELETE FROM customers WHERE customer_id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public AuthResult authenticate(String username, String password) {
        String sql = "SELECT role_id FROM users WHERE username=? AND password=? LIMIT 1";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AuthResult(true, rs.getInt("role_id"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new AuthResult(false, -1);
    }

    private String inferCategory(String productName) {
        String value = productName == null ? "" : productName.toLowerCase(Locale.ROOT);
        if (value.contains("may") || value.contains("máy")) return "Thiết bị máy móc";
        if (value.contains("xe")) return "Phương tiện & vận chuyển";
        if (value.contains("han") || value.contains("hàn")) return "Thiết bị cơ khí";
        return "Sản phẩm tổng hợp";
    }

    private String buildDefaultDescription(String name, long price, int stock, String category) {
        return "Sản phẩm: " + name + "\n"
                + "Danh mục: " + category + "\n"
                + "Giá hiện tại: " + price + "\n"
                + "Số lượng tồn: " + stock + "\n\n"
                + "Đây là phần mô tả tạm thời cho giao diện user. "
                + "Khi bạn muốn làm hoàn chỉnh hơn, nên thêm cột description, image_url và category vào bảng products.";
    }
}
