package com.pos.view.Sales;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class HeaderPanel extends JPanel {
    
    public HeaderPanel(String userRole) {
        setLayout(new BorderLayout());
        setBackground(new Color(30, 58, 95));
        setPreferredSize(new Dimension(0, 75));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(56, 189, 248)),
            new EmptyBorder(0, 30, 0, 30)
        ));
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("🛒 ");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        
        JLabel titleLabel = new JLabel("TERMINAL DE VENTE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        leftPanel.add(iconLabel);
        leftPanel.add(titleLabel);
        
        String dateTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy  •  HH:mm"));
        JLabel dateLabel = new JLabel(dateTimeStr);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLabel.setForeground(new Color(186, 230, 253));
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);
        
        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        
        JLabel roleLabel = new JLabel(userRole.toUpperCase());
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        roleLabel.setForeground(new Color(134, 239, 172));
        
        rightPanel.add(userIcon);
        rightPanel.add(roleLabel);
        
        add(leftPanel, BorderLayout.WEST);
        add(dateLabel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }
}
