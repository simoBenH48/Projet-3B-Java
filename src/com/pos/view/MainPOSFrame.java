package com.pos.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.pos.view.Settings.SettingsFrame;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainPOSFrame extends JFrame {
    private int userId;
    private String userRole;

    private class MenuOption {
        String label;
        String emoji;
        Color bgColor;
        Color hoverColor;
        JFrame targetFrame;
        boolean accessible;

        MenuOption(String label, String emoji, Color bgColor, Color hoverColor, JFrame targetFrame, boolean accessible) {
            this.label = label;
            this.emoji = emoji;
            this.bgColor = bgColor;
            this.hoverColor = hoverColor;
            this.targetFrame = targetFrame;
            this.accessible = accessible;
        }

        MenuOption(String label, String emoji, Color bgColor, Color hoverColor, JFrame targetFrame) {
            this(label, emoji, bgColor, hoverColor, targetFrame, true);
        }
    }

    public MainPOSFrame(int id, String role) {
        this.userId = id;
        this.userRole = (role != null) ? role.toUpperCase() : "";

        setTitle("POS - Tableau de Bord");
        setSize(1150, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(241, 245, 249));

        boolean hasAdminAccess = userRole.contains("ADMIN") || userRole.contains("RESPONSABLE");
        boolean isFullAdmin = userRole.contains("ADMIN");

        // Top header panel
        JPanel topBar = buildTopBar();
        add(topBar, BorderLayout.NORTH);

        // Left sidebar
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // Center content with menu cards
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(30, 30, 30, 40));

        JLabel sectionTitle = new JLabel("Accès Rapide");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        sectionTitle.setForeground(new Color(30, 41, 59));
        sectionTitle.setBorder(new EmptyBorder(0, 5, 20, 0));
        content.add(sectionTitle, BorderLayout.NORTH);

        java.util.List<MenuOption> options = java.util.List.of(
            new MenuOption("Inventaire", "📦", new Color(59, 130, 246), new Color(37, 99, 235), 
                new ProductManagementFrame(userRole), hasAdminAccess),
            new MenuOption("Caisse", "💳", new Color(16, 185, 129), new Color(5, 150, 105), 
                new MainSalesFrame(userId, userRole)),
            new MenuOption("Clients", "👤", new Color(245, 158, 11), new Color(217, 119, 6), 
                new ClientFrame()),
            new MenuOption("Rapports", "📈", new Color(239, 68, 68), new Color(220, 38, 38), 
                new ReportsFrame(), hasAdminAccess),
            new MenuOption("Comptes", "🔐", new Color(139, 92, 246), new Color(124, 58, 237), 
                new UserManagementFrame(), isFullAdmin),
            new MenuOption("Réglages", "🛠", new Color(107, 114, 128), new Color(75, 85, 99), 
                new SettingsFrame(), isFullAdmin)
        );

        JPanel cardsGrid = new JPanel(new GridLayout(2, 3, 20, 20));
        cardsGrid.setOpaque(false);

        for (MenuOption opt : options) {
            JPanel card = createCard(opt);
            cardsGrid.add(card);
        }

        content.add(cardsGrid, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(15, 23, 42));
        topBar.setPreferredSize(new Dimension(0, 65));
        topBar.setBorder(new EmptyBorder(0, 25, 0, 25));

        JLabel appName = new JLabel("⬡ POINT DE VENTE");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 17));
        appName.setForeground(Color.WHITE);

        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE dd MMM yyyy | HH:mm"));
        JLabel dateLabel = new JLabel(dateStr);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(new Color(148, 163, 184));

        topBar.add(appName, BorderLayout.WEST);
        topBar.add(dateLabel, BorderLayout.EAST);

        return topBar;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 41, 59));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(new EmptyBorder(25, 15, 25, 15));

        // User info section
        JLabel roleIcon = new JLabel("👤");
        roleIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        roleIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        roleIcon.setForeground(Color.WHITE);
        sidebar.add(roleIcon);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel roleLabel = new JLabel(userRole);
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roleLabel.setForeground(new Color(96, 165, 250));
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(roleLabel);

        JLabel userIdLabel = new JLabel("ID: " + userId);
        userIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        userIdLabel.setForeground(new Color(148, 163, 184));
        userIdLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(userIdLabel);

        sidebar.add(Box.createVerticalStrut(30));

        // Separator
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(51, 65, 85));
        sidebar.add(sep);

        sidebar.add(Box.createVerticalGlue());

        // Logout button at bottom
        JButton btnLogout = new JButton("⏻  Déconnexion");
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(51, 65, 85));
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnLogout.setBackground(new Color(239, 68, 68));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnLogout.setBackground(new Color(51, 65, 85));
            }
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(btnLogout);

        return sidebar;
    }

    private JPanel createCard(MenuOption opt) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(opt.accessible ? opt.bgColor : new Color(203, 213, 225));
        card.setCursor(opt.accessible ? new Cursor(Cursor.HAND_CURSOR) : new Cursor(Cursor.DEFAULT_CURSOR));
        card.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel emojiLabel = new JLabel(opt.emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        emojiLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel textLabel = new JLabel(opt.label);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        textLabel.setForeground(Color.WHITE);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);
        textLabel.setBorder(new EmptyBorder(12, 0, 0, 0));

        card.add(emojiLabel, BorderLayout.CENTER);
        card.add(textLabel, BorderLayout.SOUTH);

        if (opt.accessible) {
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    card.setBackground(opt.hoverColor);
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    card.setBackground(opt.bgColor);
                }
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    opt.targetFrame.setVisible(true);
                }
            });
        } else {
            textLabel.setForeground(new Color(100, 116, 139));
            card.setToolTipText("Accès restreint pour ce profil");
        }

        return card;
    }
}
