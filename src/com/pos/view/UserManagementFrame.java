package com.pos.view;

import com.pos.dao.UserDAO;
import com.pos.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class UserManagementFrame extends JFrame {
    private JTable userTable;
    private DefaultTableModel model;

    public UserManagementFrame() {
        setTitle("Gestion des Utilisateurs - POS");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        String[] columns = {"ID", "Nom d'utilisateur", "Rôle"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(model);
        
        loadUsers();

        add(new JScrollPane(userTable), BorderLayout.CENTER);

        JButton btnClose = new JButton("Fermer");
        btnClose.addActionListener(e -> dispose());
        JPanel pnl = new JPanel();
        pnl.add(btnClose);
        add(pnl, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        model.setRowCount(0);
        try {
            UserDAO userDAO = new UserDAO();
            List<User> users = userDAO.getAll();
            for (User user : users) {
                model.addRow(new Object[]{user.getId(), user.getUsername(), user.getRole()});
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
    }
}
