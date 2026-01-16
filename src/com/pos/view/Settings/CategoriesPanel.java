package com.pos.view.Settings;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.pos.dao.CategoryDAO;
import com.pos.model.Category;

public class CategoriesPanel extends JPanel {

    private JButton btnAdd = new JButton("Ajouter");
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final JTextField txtCat = new JTextField(20);
    DefaultTableModel categoryModel = new DefaultTableModel(new String[]{"ID", "Nom de Catégorie"}, 0);
    JTable table = new JTable(categoryModel);


    private class AddCategoryButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if(txtCat.getText().isEmpty()) return;
            try {
                Category category = new Category();
                category.setNom(txtCat.getText());
                category.setDescription("");
                categoryDAO.create(category);
                loadCategories(categoryModel);
                txtCat.setText("");
            } catch (Exception ex) { JOptionPane.showMessageDialog(CategoriesPanel.this, "Erreur ou doublon !"); }
        }
    }

    private void loadCategories(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            List<Category> categories = categoryDAO.getAll();
            for (Category cat : categories) {
                model.addRow(new Object[]{cat.getId(), cat.getNom()});
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public CategoriesPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Nouvelle Catégorie :")); 
        top.add(txtCat);
        top.add(btnAdd);
        add(top, BorderLayout.NORTH);

        btnAdd.addActionListener(new AddCategoryButtonListener());
        loadCategories(categoryModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}
