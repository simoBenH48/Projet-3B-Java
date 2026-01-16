package com.pos.view.Sales;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ProductListPanel extends JPanel {
    
    private JTextField txtBarcode;
    private JTable salesTable;
    private DefaultTableModel tableModel;
    
    public ProductListPanel() {
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        
        initBarcodeInput();
        initTable();
    }
    
    private void initBarcodeInput() {
        txtBarcode = new JTextField();
        txtBarcode.setPreferredSize(new Dimension(0, 50));
        txtBarcode.setFont(new Font("SansSerif", Font.PLAIN, 16));
        txtBarcode.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(10, 15, 10, 15)
        ));
        txtBarcode.setToolTipText("Scanner ou saisir le code-barres");
        
        JPanel barcodeWrapper = new JPanel(new BorderLayout());
        barcodeWrapper.setOpaque(false);
        JLabel scanIcon = new JLabel("🔍 ");
        scanIcon.setFont(new Font("SansSerif", Font.PLAIN, 20));
        barcodeWrapper.add(scanIcon, BorderLayout.WEST);
        barcodeWrapper.add(txtBarcode, BorderLayout.CENTER);
        
        add(barcodeWrapper, BorderLayout.NORTH);
    }
    
    private void initTable() {
        tableModel = new DefaultTableModel(
            new String[]{"#", "Article", "P.U.", "Qté", "Sous-total"}, 0
        ) {
            @Override 
            public boolean isCellEditable(int r, int c) { 
                return false; 
            }
        };
        salesTable = new JTable(tableModel);
        configureTableStyle();
        
        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(SalesTheme.BORDER_LIGHT));
        scrollPane.getViewport().setBackground(SalesTheme.CARD_BG);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void configureTableStyle() {
        salesTable.setRowHeight(45);
        salesTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        salesTable.setSelectionBackground(new Color(
            SalesTheme.PRIMARY.getRed(), 
            SalesTheme.PRIMARY.getGreen(), 
            SalesTheme.PRIMARY.getBlue(), 50
        ));
        salesTable.setSelectionForeground(Color.BLACK);
        salesTable.setShowHorizontalLines(true);
        salesTable.setShowVerticalLines(false);
        salesTable.setGridColor(new Color(240, 240, 240));
        salesTable.setIntercellSpacing(new Dimension(0, 1));
        
        JTableHeader header = salesTable.getTableHeader();
        header.setBackground(SalesTheme.SECONDARY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 40));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < salesTable.getColumnCount(); i++) {
            salesTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }
    
    public void applyTableSecurity(String userRole) {
        boolean isAdmin = userRole != null && 
            (userRole.equalsIgnoreCase("ADMIN") || userRole.equalsIgnoreCase("ADMINISTRATEUR"));
        
        salesTable.setEnabled(isAdmin);
        salesTable.setRowSelectionAllowed(isAdmin);
        salesTable.setCellSelectionEnabled(isAdmin);
        salesTable.setFocusable(isAdmin);
        salesTable.getTableHeader().setReorderingAllowed(false);
    }
    
    public JTextField getBarcodeField() { return txtBarcode; }
    public JTable getTable() { return salesTable; }
    public DefaultTableModel getTableModel() { return tableModel; }
}
