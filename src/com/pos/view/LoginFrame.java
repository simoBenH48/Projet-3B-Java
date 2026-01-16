package com.pos.view;

import com.pos.dao.UserDAO;
import com.pos.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("POS - Authentification");
        setSize(480, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main background
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(30, 41, 59));
        setContentPane(background);

        // Login card panel
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(40, 45, 40, 45)
        ));
        card.setPreferredSize(new Dimension(380, 420));

        // Icon/Logo area
        JLabel iconLabel = new JLabel("\uD83D\uDD10");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(10));

        // Title
        JLabel lblTitle = new JLabel("Bienvenue");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblTitle);

        // Subtitle
        JLabel lblSubtitle = new JLabel("Connectez-vous pour continuer");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(100, 116, 139));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblSubtitle);
        card.add(Box.createVerticalStrut(30));

        // Username field
        JLabel lblUser = new JLabel("Nom d'utilisateur");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(new Color(71, 85, 105));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));

        txtUser = new JTextField();
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUser.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        addFocusBorder(txtUser);
        card.add(txtUser);
        card.add(Box.createVerticalStrut(18));

        // Password field
        JLabel lblPass = new JLabel("Mot de passe");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPass.setForeground(new Color(71, 85, 105));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));

        txtPass = new JPasswordField();
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPass.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        addFocusBorder(txtPass);
        card.add(txtPass);
        card.add(Box.createVerticalStrut(28));

        // Login button
        btnLogin = new JButton("CONNEXION");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(99, 102, 241));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(79, 70, 229));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(99, 102, 241));
            }
        });
        card.add(btnLogin);

        background.add(card);

        // Actions
        btnLogin.addActionListener(e -> performLogin());
        txtPass.addActionListener(e -> performLogin());
    }

    private void addFocusBorder(JComponent field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(99, 102, 241), 2),
                    new EmptyBorder(7, 11, 7, 11)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    private void redirectUser(User user) {
        String role = user.getRole().toLowerCase();
        switch (role) {
            case "admin":
                new MainPOSFrame(user.getId(), user.getRole()).setVisible(true);
                break;
            case "caissier":
                new MainSalesFrame(user.getId(), user.getRole()).setVisible(true);
                break;
            case "responsable":
                new ReportsFrame().setVisible(true);
                break;
            default:
                new MainPOSFrame(user.getId(), user.getRole()).setVisible(true);
        }
    }

    private void performLogin() {
        String username = txtUser.getText().toLowerCase().trim();
        String password = new String(txtPass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez remplir tous les champs.", 
                "Champs requis", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getByUsername(username);

            if (user == null) {
                JOptionPane.showMessageDialog(this, 
                    "Aucun compte trouvé avec ce nom d'utilisateur.", 
                    "Utilisateur inconnu", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!user.getPassword().equals(password)) {
                JOptionPane.showMessageDialog(this, 
                    "Le mot de passe saisi est incorrect.", 
                    "Erreur d'authentification", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            dispose();
            redirectUser(user);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Impossible de se connecter à la base de données.\n" + ex.getMessage(), 
                "Erreur système", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
