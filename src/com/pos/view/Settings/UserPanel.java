package com.pos.view.Settings;

import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.pos.dao.UserDAO;
import com.pos.model.User;

public class UserPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private DefaultTableModel userModel = new DefaultTableModel(new String[]{"ID", "Utilisateur", "Rôle"}, 0);
    private JTable userTable = new JTable(userModel);

    public UserPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(new JLabel("Liste des utilisateurs inscrits :"), BorderLayout.NORTH);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        loadUsers();
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        try {
            List<User> users = userDAO.getAll();
            for (User user : users) {
                userModel.addRow(new Object[]{user.getId(), user.getUsername(), user.getRole()});
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }
}
