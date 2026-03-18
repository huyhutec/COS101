package com.smarterp.ui;

import com.smarterp.service.ProductService;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class UserAppUI {

    private final ProductService service;
    private final String username;
    private final Runnable logoutAction;

    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private JButton btnHome;
    private JButton btnCategory;
    private JButton btnCart;
    private JButton btnUser;
    private JButton btnSetting;

    private JPanel homeContent;
    private JPanel categoryContent;
    private JPanel cartContent;
    private JPanel userContent;
    private JPanel settingContent;

    private final java.util.List<CartItem> cartItems = new java.util.ArrayList<>();

    private static final Color PRIMARY = new Color(28, 102, 255);
    private static final Color PRIMARY_LIGHT = new Color(235, 242, 255);
    private static final Color BACKGROUND = new Color(245, 249, 255);
    private static final Color SURFACE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(24, 36, 58);
    private static final Color TEXT_MUTED = new Color(110, 122, 145);

    public UserAppUI(ProductService service, String username, Runnable logoutAction) {
        this.service = service;
        this.username = username;
        this.logoutAction = logoutAction;
    }

    public void show() {
        frame = new JFrame("ERP APP - User");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(430, 820);
        frame.setMinimumSize(new Dimension(390, 760));
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildBottomNav(), BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setVisible(true);

        switchTab("HOME");
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("ERP APP");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel("Giao diện người dùng");
        subtitle.setForeground(new Color(220, 232, 255));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));
        textWrap.add(title);
        textWrap.add(Box.createVerticalStrut(4));
        textWrap.add(subtitle);

        header.add(textWrap, BorderLayout.WEST);
        return header;
    }

    private JComponent buildCenter() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        homeContent = createScrollablePage();
        categoryContent = createScrollablePage();
        cartContent = createScrollablePage();
        userContent = createScrollablePage();
        settingContent = createScrollablePage();

        contentPanel.add(wrapScroll(homeContent), "HOME");
        contentPanel.add(wrapScroll(categoryContent), "CATEGORY");
        contentPanel.add(wrapScroll(cartContent), "CART");
        contentPanel.add(wrapScroll(userContent), "USER");
        contentPanel.add(wrapScroll(settingContent), "SETTING");

        reloadHomePage();
        reloadCategoryPage();
        reloadCartPage();
        reloadUserPage();
        reloadSettingPage();

        return contentPanel;
    }

    private JPanel createScrollablePage() {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(16, 16, 16, 16));
        return page;
    }

    private JScrollPane wrapScroll(JPanel content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JComponent buildBottomNav() {
        JPanel nav = new JPanel(new GridLayout(1, 5, 8, 0));
        nav.setBackground(SURFACE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 228, 240)),
                new EmptyBorder(8, 10, 8, 10)
        ));

        btnHome = createBottomButton("⌂", "HOME");
        btnCategory = createBottomButton("◫", "CATEGORY");
        btnCart = createBottomButton("🛒", "CART");
        btnUser = createBottomButton("👤", "USER");
        btnSetting = createBottomButton("⚙", "SETTING");

        nav.add(btnHome);
        nav.add(btnCategory);
        nav.add(btnCart);
        nav.add(btnUser);
        nav.add(btnSetting);
        return nav;
    }

    private JButton createBottomButton(String icon, String tab) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(SURFACE);
        button.setForeground(TEXT_MUTED);
        button.addActionListener(e -> switchTab(tab));
        return button;
    }

    private void switchTab(String tab) {
        cardLayout.show(contentPanel, tab);
        setActiveButton(btnHome, "HOME".equals(tab));
        setActiveButton(btnCategory, "CATEGORY".equals(tab));
        setActiveButton(btnCart, "CART".equals(tab));
        setActiveButton(btnUser, "USER".equals(tab));
        setActiveButton(btnSetting, "SETTING".equals(tab));
    }

    private void setActiveButton(JButton button, boolean active) {
        button.setOpaque(true);
        if (active) {
            button.setBackground(PRIMARY_LIGHT);
            button.setForeground(PRIMARY);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(194, 214, 255), 1),
                    new EmptyBorder(8, 8, 8, 8)
            ));
        } else {
            button.setBackground(SURFACE);
            button.setForeground(TEXT_MUTED);
            button.setBorder(BorderFactory.createEmptyBorder(9, 9, 9, 9));
        }
    }

    private void reloadHomePage() {
        homeContent.removeAll();
        homeContent.add(createSectionTitle("Trang chủ", "Danh sách sản phẩm hiện có"));
        homeContent.add(Box.createVerticalStrut(12));

        List<ProductService.ProductRow> products = service.getAllProducts();
        if (products.isEmpty()) {
            homeContent.add(createInfoCard("Hiện chưa có sản phẩm trong bảng products."));
        } else {
            for (ProductService.ProductRow row : products) {
                homeContent.add(createProductCard(row));
                homeContent.add(Box.createVerticalStrut(12));
            }
        }
        homeContent.revalidate();
        homeContent.repaint();
    }

    private JPanel createProductCard(ProductService.ProductRow row) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                new EmptyBorder(14, 14, 14, 14)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel thumb = new JPanel(new GridBagLayout());
        thumb.setPreferredSize(new Dimension(78, 78));
        thumb.setBackground(PRIMARY_LIGHT);
        thumb.setBorder(BorderFactory.createLineBorder(new Color(204, 220, 252), 1));
        JLabel icon = new JLabel("📦");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        thumb.add(icon);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(row.name);
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(TEXT_DARK);

        JLabel price = new JLabel(formatCurrency(row.price));
        price.setFont(new Font("Segoe UI", Font.BOLD, 16));
        price.setForeground(PRIMARY);

        JLabel stock = new JLabel("Tồn kho: " + row.stock);
        stock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        stock.setForeground(TEXT_MUTED);

        JLabel category = new JLabel(service.getProductDetail(row.productId).category);
        category.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        category.setForeground(new Color(58, 91, 160));
        category.setOpaque(true);
        category.setBackground(PRIMARY_LIGHT);
        category.setBorder(new EmptyBorder(4, 10, 4, 10));

        info.add(name);
        info.add(Box.createVerticalStrut(6));
        info.add(price);
        info.add(Box.createVerticalStrut(6));
        info.add(stock);
        info.add(Box.createVerticalStrut(8));
        info.add(category);

        JButton detailBtn = new JButton("Xem chi tiết");
        detailBtn.setFocusPainted(false);
        detailBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        detailBtn.setBackground(PRIMARY);
        detailBtn.setForeground(Color.WHITE);
        detailBtn.setBorder(new EmptyBorder(8, 14, 8, 14));
        detailBtn.addActionListener(e -> showProductDetail(row.productId));

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(detailBtn, BorderLayout.NORTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { showProductDetail(row.productId); }
        });
        thumb.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { showProductDetail(row.productId); }
        });
        info.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { showProductDetail(row.productId); }
        });

        card.add(thumb, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private void showProductDetail(int productId) {
        ProductService.ProductDetail detail = service.getProductDetail(productId);
        if (detail == null) {
            JOptionPane.showMessageDialog(frame, "Không tìm thấy sản phẩm.");
            return;
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel name = new JLabel(detail.name);
        name.setFont(new Font("Segoe UI", Font.BOLD, 22));
        name.setForeground(TEXT_DARK);

        JLabel category = new JLabel("Danh mục: " + detail.category);
        category.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel price = new JLabel("Giá: " + formatCurrency(detail.price));
        price.setFont(new Font("Segoe UI", Font.BOLD, 18));
        price.setForeground(PRIMARY);

        JLabel stock = new JLabel("Tồn kho: " + detail.stock);
        stock.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JTextArea desc = new JTextArea(detail.description);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setEditable(false);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setBackground(new Color(248, 250, 255));
        desc.setBorder(new EmptyBorder(12, 12, 12, 12));

        JButton addToCart = new JButton("Thêm vào giỏ hàng");
        addToCart.setFocusPainted(false);
        addToCart.setBackground(PRIMARY);
        addToCart.setForeground(Color.WHITE);
        addToCart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addToCart.setBorder(new EmptyBorder(10, 14, 10, 14));
        addToCart.addActionListener(e -> {
            addToCart(detail);
            reloadCartPage();
            JOptionPane.showMessageDialog(frame,
                    "Sản phẩm đã được thêm vào giỏ hàng: " + detail.name);
        });

        panel.add(name);
        panel.add(Box.createVerticalStrut(10));
        panel.add(category);
        panel.add(Box.createVerticalStrut(8));
        panel.add(price);
        panel.add(Box.createVerticalStrut(8));
        panel.add(stock);
        panel.add(Box.createVerticalStrut(12));
        panel.add(new JLabel("Mô tả sản phẩm:"));
        panel.add(Box.createVerticalStrut(8));
        panel.add(desc);
        panel.add(Box.createVerticalStrut(14));
        panel.add(addToCart);

        JOptionPane.showMessageDialog(frame, panel, "Chi tiết sản phẩm", JOptionPane.PLAIN_MESSAGE);
    }

    private void reloadCategoryPage() {
        categoryContent.removeAll();
        categoryContent.add(createSectionTitle("Category", "Danh mục phù hợp với sản phẩm hiện có"));
        categoryContent.add(Box.createVerticalStrut(12));

        List<String> categories = service.getSuggestedCategories();
        for (String category : categories) {
            categoryContent.add(createCategoryCard(category));
            categoryContent.add(Box.createVerticalStrut(12));
        }
        categoryContent.revalidate();
        categoryContent.repaint();
    }

    private JPanel createCategoryCard(String categoryName) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                new EmptyBorder(16, 16, 16, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setPreferredSize(new Dimension(56, 56));
        iconWrap.setBackground(PRIMARY_LIGHT);
        iconWrap.setBorder(BorderFactory.createLineBorder(new Color(204, 220, 252), 1));
        JLabel icon = new JLabel(categoryIcon(categoryName));
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconWrap.add(icon);

        JLabel title = new JLabel(categoryName);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT_DARK);

        JLabel desc = new JLabel("Nhóm sản phẩm gợi ý cho ERP APP");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(TEXT_MUTED);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(title);
        info.add(Box.createVerticalStrut(6));
        info.add(desc);

        card.add(iconWrap, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void reloadUserPage() {
        userContent.removeAll();

        JPanel profileCard = new JPanel();
        profileCard.setLayout(new BoxLayout(profileCard, BoxLayout.Y_AXIS));
        profileCard.setBackground(new Color(255, 122, 77));
        profileCard.setBorder(new EmptyBorder(22, 20, 22, 20));
        profileCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        avatar.setOpaque(true);
        avatar.setBackground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(92, 92));
        avatar.setMaximumSize(new Dimension(92, 92));
        avatar.setMinimumSize(new Dimension(92, 92));
        avatar.setBorder(BorderFactory.createLineBorder(Color.WHITE, 10, true));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = new JLabel(username, SwingConstants.CENTER);
        name.setFont(new Font("Segoe UI", Font.BOLD, 24));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel role = new JLabel("Classic Member", SwingConstants.CENTER);
        role.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        role.setForeground(new Color(255, 239, 232));
        role.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel points = new JLabel("1,232 Points", SwingConstants.CENTER);
        points.setFont(new Font("Segoe UI", Font.BOLD, 13));
        points.setForeground(Color.WHITE);
        points.setAlignmentX(Component.CENTER_ALIGNMENT);

        profileCard.add(avatar);
        profileCard.add(Box.createVerticalStrut(12));
        profileCard.add(name);
        profileCard.add(Box.createVerticalStrut(6));
        profileCard.add(role);
        profileCard.add(Box.createVerticalStrut(4));
        profileCard.add(points);

        userContent.add(profileCard);
        userContent.add(Box.createVerticalStrut(16));
        userContent.add(createMenuListCard(new String[]{
                "My Purchases",
                "Liked",
                "Recently Viewed",
                "Loyalty",
                "Gift Vouchers",
                "Account Setting",
                "Help Centre",
                "Chat with ERP"
        }));
        userContent.revalidate();
        userContent.repaint();
    }

    private void reloadSettingPage() {
        settingContent.removeAll();
        settingContent.add(createSectionTitle("Cài đặt", "Tạm thời chỉ có logout"));
        settingContent.add(Box.createVerticalStrut(12));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                new EmptyBorder(16, 16, 16, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFocusPainted(false);
        logoutButton.setBackground(new Color(225, 71, 71));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.setBorder(new EmptyBorder(12, 18, 12, 18));
        logoutButton.addActionListener(e -> {
            frame.dispose();
            logoutAction.run();
        });

        card.add(logoutButton);
        settingContent.add(card);
        settingContent.revalidate();
        settingContent.repaint();
    }

    private JPanel createSectionTitle(String title, String subtitle) {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_DARK);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MUTED);

        wrap.add(titleLabel);
        wrap.add(Box.createVerticalStrut(4));
        wrap.add(subtitleLabel);
        return wrap;
    }

    private JPanel createInfoCard(String message) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                new EmptyBorder(16, 16, 16, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JTextArea area = new JTextArea(message);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setBackground(SURFACE);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        area.setForeground(TEXT_DARK);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMenuListCard(String[] items) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                new EmptyBorder(4, 16, 4, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, items.length * 48 + 30));

        for (int i = 0; i < items.length; i++) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(12, 0, 12, 0));

            JLabel label = new JLabel(items[i]);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            label.setForeground(TEXT_DARK);

            JLabel arrow = new JLabel("⌄");
            arrow.setFont(new Font("Segoe UI", Font.BOLD, 16));
            arrow.setForeground(TEXT_MUTED);

            row.add(label, BorderLayout.WEST);
            row.add(arrow, BorderLayout.EAST);
            card.add(row);

            if (i < items.length - 1) {
                JSeparator sep = new JSeparator();
                sep.setForeground(new Color(230, 235, 245));
                card.add(sep);
            }
        }
        return card;
    }

    private void reloadCartPage() {
        cartContent.removeAll();
        cartContent.add(createSectionTitle("Giỏ hàng", "Sản phẩm bạn đã thêm vào giỏ"));
        cartContent.add(Box.createVerticalStrut(12));

        if (cartItems.isEmpty()) {
            cartContent.add(createInfoCard("Giỏ hàng của bạn đang trống. Vui lòng thêm một sản phẩm từ Trang chủ."));
        } else {
            long subtotal = 0;
            for (CartItem item : cartItems) {
                subtotal += item.getTotalPrice();
                JPanel row = new JPanel(new BorderLayout(8, 8));
                row.setBackground(SURFACE);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 228, 240), 1),
                        new EmptyBorder(10, 10, 10, 10)
                ));

                JLabel name = new JLabel(item.name + " x " + item.quantity);
                name.setFont(new Font("Segoe UI", Font.BOLD, 15));
                name.setForeground(TEXT_DARK);

                JLabel price = new JLabel(formatCurrency(item.getTotalPrice()));
                price.setFont(new Font("Segoe UI", Font.BOLD, 14));
                price.setForeground(PRIMARY);

                JButton remove = new JButton("Xóa");
                remove.setFocusPainted(false);
                remove.setBackground(new Color(240, 82, 82));
                remove.setForeground(Color.WHITE);
                remove.setBorder(new EmptyBorder(6, 12, 6, 12));
                remove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                remove.addActionListener(e -> {
                    removeFromCart(item.productId);
                    reloadCartPage();
                });

                JPanel rightPanel = new JPanel(new BorderLayout());
                rightPanel.setOpaque(false);
                rightPanel.add(price, BorderLayout.WEST);
                rightPanel.add(remove, BorderLayout.EAST);

                row.add(name, BorderLayout.CENTER);
                row.add(rightPanel, BorderLayout.EAST);
                cartContent.add(row);
                cartContent.add(Box.createVerticalStrut(10));
            }

            JLabel total = new JLabel("Tổng cộng: " + formatCurrency(subtotal));
            total.setFont(new Font("Segoe UI", Font.BOLD, 16));
            total.setForeground(TEXT_DARK);
            cartContent.add(total);

            JButton checkout = new JButton("Thanh toán");
            checkout.setFocusPainted(false);
            checkout.setBackground(new Color(33, 150, 83));
            checkout.setForeground(Color.WHITE);
            checkout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            checkout.setBorder(new EmptyBorder(10, 14, 10, 14));
            checkout.addActionListener(e -> {
                JOptionPane.showMessageDialog(frame, "Chức năng Thanh toán đang demo. Cảm ơn bạn đã mua hàng!");
                cartItems.clear();
                reloadCartPage();
            });

            cartContent.add(Box.createVerticalStrut(12));
            cartContent.add(checkout);
        }

        cartContent.revalidate();
        cartContent.repaint();
    }

    private void addToCart(ProductService.ProductDetail detail) {
        for (CartItem item : cartItems) {
            if (item.productId == detail.productId) {
                item.quantity += 1;
                return;
            }
        }
        cartItems.add(new CartItem(detail.productId, detail.name, detail.price, 1));
    }

    private void removeFromCart(int productId) {
        cartItems.removeIf(item -> item.productId == productId);
    }

    private static class CartItem {
        final int productId;
        final String name;
        final long unitPrice;
        int quantity;

        CartItem(int productId, String name, long unitPrice, int quantity) {
            this.productId = productId;
            this.name = name;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        long getTotalPrice() {
            return unitPrice * quantity;
        }
    }

    private String formatCurrency(long value) {
        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));
        return format.format(value) + " VNĐ";
    }

    private String categoryIcon(String categoryName) {
        String value = categoryName.toLowerCase(Locale.ROOT);
        if (value.contains("máy") || value.contains("móc")) return "⚙";
        if (value.contains("vận chuyển") || value.contains("phương tiện")) return "🚚";
        if (value.contains("cơ khí")) return "🛠";
        return "📁";
    }
}
