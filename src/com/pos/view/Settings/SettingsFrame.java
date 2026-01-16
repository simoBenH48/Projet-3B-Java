package com.pos.view.Settings;

import javax.swing.*;

public class SettingsFrame extends JFrame {
    private JTabbedPane tabs = new JTabbedPane();

    public SettingsFrame() {
        setTitle("Paramètres Système - Boutique & Utilisateurs");
        setSize(850, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        tabs.addTab("Catégories des produits", new CategoriesPanel());
        tabs.addTab("Utilisateurs", new UserPanel());
        tabs.addTab("Informations Boutique", new ShopPanel());

        add(tabs);
    }
}

