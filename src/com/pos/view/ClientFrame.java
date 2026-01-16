package com.pos.view;

import com.pos.dao.ClientDAO;
import com.pos.model.Client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ClientFrame extends JFrame {
    private final String[] columnNames = {"ID", "Nom", "Prénom", "Téléphone", "Email"};
    private DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTextField txtNom = new JTextField(15);
    private JTextField txtPrenom = new JTextField(15);
    private JTextField txtTel = new JTextField(15);
    private JTextField txtEmail = new JTextField(15);
    private JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final ClientDAO clientDAO = new ClientDAO();
    private JTable table;

    public ClientFrame() {
        setTitle("Gestion Clients");
        setSize(1080, 550);
        setLocationRelativeTo(null);

        form.setBorder(BorderFactory.createTitledBorder("Nouveau Client"));

        JButton btnAdd = new JButton("Enregistrer");
        initTxtFields();

        table = new JTable(model);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        openEditDialog(row);
                    }
                }
            }
        });

        btnAdd.addActionListener(e -> saveClient());
        add(form, BorderLayout.NORTH);
        form.add(btnAdd);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadClients();
    }

    private void initTxtFields() {
        form.add(new JLabel("Nom:"));
        form.add(txtNom);
        form.add(new JLabel("Prénom:"));
        form.add(txtPrenom);
        form.add(new JLabel("Tel:"));
        form.add(txtTel);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
    }

    private void emptyTxtFields() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtTel.setText("");
        txtEmail.setText("");
    }

    private void saveClient() {
        try {
            clientDAO.createClient(
                    txtNom.getText(),
                    txtPrenom.getText(),
                    txtTel.getText(),
                    txtEmail.getText()
            );
            emptyTxtFields();
            loadClients();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void loadClients() {
        model.setRowCount(0);
        try {
            for (Client client : clientDAO.getAll()) {
                Object[] row = {
                        client.getId(),
                        client.getNom(),
                        client.getPrenom(),
                        client.getTelephone(),
                        client.getEmail()
                };
                model.addRow(row);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void openEditDialog(int row) {
        int id = (int) model.getValueAt(row, 0);
        String nom = (String) model.getValueAt(row, 1);
        String prenom = (String) model.getValueAt(row, 2);
        String telephone = (String) model.getValueAt(row, 3);
        String email = (String) model.getValueAt(row, 4);

        JDialog dialog = new JDialog(this, "Modifier Client", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel editPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        editPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField editNom = new JTextField(nom);
        JTextField editPrenom = new JTextField(prenom);
        JTextField editTel = new JTextField(telephone);
        JTextField editEmail = new JTextField(email);

        editPanel.add(new JLabel("Nom:"));
        editPanel.add(editNom);
        editPanel.add(new JLabel("Prénom:"));
        editPanel.add(editPrenom);
        editPanel.add(new JLabel("Téléphone:"));
        editPanel.add(editTel);
        editPanel.add(new JLabel("Email:"));
        editPanel.add(editEmail);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Enregistrer");
        JButton btnCancel = new JButton("Annuler");

        btnSave.addActionListener(e -> {
            try {
                clientDAO.updateClient(
                        id,
                        editNom.getText(),
                        editPrenom.getText(),
                        editTel.getText(),
                        editEmail.getText()
                );
                loadClients();
                dialog.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Erreur lors de la modification", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);

        dialog.add(editPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
