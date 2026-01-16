package com.pos.view.Settings;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.pos.dao.ShopSettingsDAO;
import com.pos.model.ShopSettings;

public class ShopPanel extends JPanel {

    private JTextField txtShopName = new JTextField();
    private JTextField txtAddress = new JTextField();
    private JTextField txtPhone = new JTextField();

    private final ShopSettingsDAO shopSettingsDAO = new ShopSettingsDAO();
    private ShopSettings shopSettings;

    public ShopPanel() {
        super(new GridBagLayout());
        setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 10, 20);

        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Nom Boutique :"), gbc);
        gbc.gridx = 1; txtShopName.setPreferredSize(new Dimension(250, 30)); add(txtShopName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Adresse :"), gbc);
        gbc.gridx = 1; add(txtAddress, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Téléphone :"), gbc);
        gbc.gridx = 1; add(txtPhone, gbc);

        JButton btnSave = new JButton("Enregistrer les infos");
        btnSave.setBackground(new Color(13, 110, 253));
        btnSave.setForeground(Color.WHITE);
        btnSave.addActionListener(e -> saveShopSettings());
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.insets = new Insets(30, 20, 10, 20);
        add(btnSave, gbc);

        loadShopSettings();
    }

    private void loadShopSettings() {
        try {
            shopSettings = shopSettingsDAO.getDefault();
            if (shopSettings != null) {
                txtShopName.setText(shopSettings.getShopName());
                txtAddress.setText(shopSettings.getAddress());
                txtPhone.setText(shopSettings.getPhone());
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void saveShopSettings() {
        try {
            shopSettings.setShopName(txtShopName.getText());
            shopSettings.setAddress(txtAddress.getText());
            shopSettings.setPhone(txtPhone.getText());
            shopSettingsDAO.update(shopSettings);
            JOptionPane.showMessageDialog(this, "Informations de la boutique enregistrées avec succès !");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement des informations de la boutique.");
        }
    }
}
