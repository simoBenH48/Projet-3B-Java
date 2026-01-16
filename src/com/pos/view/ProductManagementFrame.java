package com.pos.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import com.pos.connection.DBConnection;
import com.pos.dao.CategoryDAO;
import com.pos.dao.ProductDAO;
import com.pos.model.Category;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.HashMap;

public class ProductManagementFrame extends JFrame {
    private JTable productTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private HashMap<String, Integer> categoryMap = new HashMap<>();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private ProductDAO productDAO = new ProductDAO();

    public ProductManagementFrame(String role) {
        setTitle("Inventaire - POS");
        setSize(1300, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(242, 245, 248));
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(15, 23, 42)); 
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 25));

        JLabel lblTitle = new JLabel("GESTION DU STOCK ET DES RÉFÉRENCES");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblUser = new JLabel("Utilisateur : " + role.toUpperCase());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(new Color(148, 163, 184));

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setOpaque(false);
        centerContainer.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JTextField txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(450, 45));

        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                String text = txtSearch.getText();
                if (text.trim().length() == 0) sorter.setRowFilter(null);
                else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        String[] columns = {"ID", "CODE-BARRE", "DÉSIGNATION", "CATÉGORIE", "PRIX ACHAT", "PRIX VENTE", "STOCK"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        productTable = new JTable(tableModel);
        styleProductTable();

        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    if (role.toUpperCase().contains("ADMIN")) { 
                        int row = productTable.getSelectedRow();
                        if (row != -1) {
                            int modelRow = productTable.convertRowIndexToModel(row);
                            openEditDialog(modelRow);
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Accès refusé : Seul l'ADMIN peut modifier.");
                    }
                }
            }
        });

        centerContainer.add(txtSearch, BorderLayout.NORTH);
        centerContainer.add(new JScrollPane(productTable), BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        footer.setBackground(Color.WHITE);
        JButton btnRefresh = new JButton("ACTUALISER");
        btnRefresh.setPreferredSize(new Dimension(130, 42));
        btnRefresh.addActionListener(ev -> loadProducts());
        footer.add(btnRefresh);
        add(footer, BorderLayout.SOUTH);

        loadProducts();
    }

    private void styleProductTable() {
        productTable.setRowHeight(48);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setShowVerticalLines(false);
        sorter = new TableRowSorter<>(tableModel);
        productTable.setRowSorter(sorter);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        productTable.getTableHeader().setPreferredSize(new Dimension(0, 45));

        productTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                int modelRow = table.convertRowIndexToModel(row);
                try {
                    int stock = Integer.parseInt(tableModel.getValueAt(modelRow, 6).toString());
                    if (stock < 5) {
                        c.setForeground(new Color(220, 38, 38));
                        if (!isSelected) c.setBackground(new Color(255, 241, 242));
                    } else {
                        c.setForeground(new Color(30, 41, 59));
                        if (!isSelected) c.setBackground(Color.WHITE);
                    }
                } catch (Exception e) {}
                if (isSelected) {
                    c.setBackground(new Color(37, 99, 235));
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        });
    }

    private void loadProducts() {
        tableModel.setRowCount(0);
        try {
            for (var product : productDAO.getAllProducts()) {
                String categoryName = "Sans Catégorie";
                try {
                    Category category = categoryDAO.getAll().stream()
                        .filter(cat -> cat.getId() == product.getCategoryId())
                        .findFirst()
                        .orElse(null);
                    if (category != null) categoryName = category.getNom();
                } catch (Exception ex) { }
                
                tableModel.addRow(new Object[]{
                    product.getId(), product.getBarcode(), product.getName(),
                    categoryName,
                    product.getPurchasePrice(), product.getPrice(), product.getStock()
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void openEditDialog(int modelRow) {
        int id = (int) tableModel.getValueAt(modelRow, 0);
        String name = tableModel.getValueAt(modelRow, 2).toString();
        String currentCat = tableModel.getValueAt(modelRow, 3).toString();

        JDialog dialog = new JDialog(this, "MODIFICATION PRODUIT", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JComboBox<String> cbCat = new JComboBox<>();
        loadCategoriesIntoCombo(cbCat);
        cbCat.setSelectedItem(currentCat);

        JTextField fPrix = new JTextField(tableModel.getValueAt(modelRow, 5).toString());
        JTextField fStock = new JTextField(tableModel.getValueAt(modelRow, 6).toString());

        JButton btnSave = new JButton("ENREGISTRER");
        btnSave.setBackground(new Color(37, 99, 235));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel lblProduct = new JLabel("Produit : " + name);
        lblProduct.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnl.add(lblProduct);
        pnl.add(Box.createVerticalStrut(15));

        JLabel lblCat = new JLabel("Catégorie :");
        lblCat.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbCat.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbCat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pnl.add(lblCat);
        pnl.add(Box.createVerticalStrut(5));
        pnl.add(cbCat);
        pnl.add(Box.createVerticalStrut(15));

        JLabel lblPrix = new JLabel("Prix de Vente (DH) :");
        lblPrix.setAlignmentX(Component.LEFT_ALIGNMENT);
        fPrix.setAlignmentX(Component.LEFT_ALIGNMENT);
        fPrix.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pnl.add(lblPrix);
        pnl.add(Box.createVerticalStrut(5));
        pnl.add(fPrix);
        pnl.add(Box.createVerticalStrut(15));

        JLabel lblStock = new JLabel("Quantité en Stock :");
        lblStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        fStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        fStock.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pnl.add(lblStock);
        pnl.add(Box.createVerticalStrut(5));
        pnl.add(fStock);
        pnl.add(Box.createVerticalStrut(20));

        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pnl.add(btnSave);

        btnSave.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection()) {
                int catId = categoryMap.get(cbCat.getSelectedItem().toString());
                String sql = "UPDATE Produit SET prix_vente=?, stock=?, id_cat=? WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setDouble(1, Double.parseDouble(fPrix.getText()));
                ps.setInt(2, Integer.parseInt(fStock.getText()));
                ps.setInt(3, catId);
                ps.setInt(4, id);
                ps.executeUpdate();
                dialog.dispose();
                loadProducts();
                JOptionPane.showMessageDialog(this, "Mis à jour !");
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Erreur !"); }
        });

        dialog.add(pnl, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void loadCategoriesIntoCombo(JComboBox<String> combo) {
        categoryMap.clear();
        try {
            for (Category category : categoryDAO.getAll()) {
                categoryMap.put(category.getNom(), category.getId());
                combo.addItem(category.getNom());
            }
        } catch (Exception ex) { 
            return;
         }
    }
}
