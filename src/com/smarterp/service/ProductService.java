package com.smarterp.service;

import com.smarterp.config.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProductService {

    // ===== DTO Rows =====
    public static class ProductRow {
        public final int productId;
        public final String name;
        public final long price;
        public final int stock;

        public ProductRow(int productId, String name, long price, int stock) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.stock = stock;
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
                ? "SELECT product_id, name, price, stock FROM products WHERE name LIKE ? ORDER BY product_id DESC LIMIT ? OFFSET ?"
                : "SELECT product_id, name, price, stock FROM products ORDER BY product_id DESC LIMIT ? OFFSET ?";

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
                            rs.getLong("price"),
                            rs.getInt("stock")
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
        String sql = "SELECT product_id, name, price, stock FROM products ORDER BY product_id DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ProductRow(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getLong("price"),
                        rs.getInt("stock")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public ProductDetail getProductDetail(int productId) {
        String sql = "SELECT product_id, name, price, stock FROM products WHERE product_id = ? LIMIT 1";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    long price = rs.getLong("price");
                    int stock = rs.getInt("stock");
                    String category = inferCategory(name);
                    String description = buildDefaultDescription(name, price, stock, category);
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
            categories.add(inferCategory(row.name));
        }
        if (categories.isEmpty()) {
            categories.add("Thiết bị cơ khí");
            categories.add("Thiết bị điện");
            categories.add("Phụ kiện");
            categories.add("Dụng cụ");
        }
        return new ArrayList<>(categories);
    }

    public void addProduct(String name, long price, int stock) {
        String sql = "INSERT INTO products(name, price, stock) VALUES(?,?,?)";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setLong(2, price);
            ps.setInt(3, stock);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateProduct(int productId, String name, long price, int stock) {
        String sql = "UPDATE products SET name=?, price=?, stock=? WHERE product_id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setLong(2, price);
            ps.setInt(3, stock);
            ps.setInt(4, productId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
