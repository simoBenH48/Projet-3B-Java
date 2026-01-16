package com.pos.view.Sales;

import com.pos.dao.SaleDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;


public class PaymentService {
    
    private final Component parentComponent;
    private final SaleDAO saleDAO;
    
    public PaymentService(Component parentComponent) {
        this.parentComponent = parentComponent;
        this.saleDAO = new SaleDAO();
    }
    
    public double parseAmount(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        return Double.parseDouble(text.replace(",", "."));
    }
    
    public boolean showCardDialog() {
        JPanel cardPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        cardPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        cardPanel.add(new JLabel("N° Carte :"));
        cardPanel.add(new JTextField());
        cardPanel.add(new JLabel("Expiration :"));
        cardPanel.add(new JTextField("MM/AA"));
        cardPanel.add(new JLabel("Code CVV :"));
        cardPanel.add(new JPasswordField());
        
        int result = JOptionPane.showConfirmDialog(
            parentComponent, cardPanel, "💳 Terminal de paiement", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        return result == JOptionPane.OK_OPTION;
    }
    
    public int persistSale(double totalAmount, int userId, String paymentMode) throws SQLException {
        return persistSale(totalAmount, userId, paymentMode, null);
    }
    
    public int persistSale(double totalAmount, int userId, String paymentMode, Integer clientId) throws SQLException {
        int saleId = saleDAO.createSale(totalAmount, userId, clientId);
        if (saleId == -1) {
            throw new SQLException("Failed to retrieve sale ID");
        }
        return saleId;
    }
    
    public void generateReceipt(int saleId, String mode, double totalAmount, DefaultTableModel tableModel) {
        String filename = "recu_" + saleId + ".txt";
        String cleanMode = mode.contains("Espèces") ? "ESPECES" : "CARTE";
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("================================");
            writer.println("        TICKET DE CAISSE        ");
            writer.println("================================");
            writer.println("N° Transaction : " + saleId);
            writer.println("Date : " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
            writer.println("Paiement : " + cleanMode);
            writer.println("--------------------------------");
            
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String article = (String) tableModel.getValueAt(i, 1);
                Object qty = tableModel.getValueAt(i, 3);
                Object subtotal = tableModel.getValueAt(i, 4);
                writer.printf("%s x%s = %s DH%n", article, qty, subtotal);
            }
            
            writer.println("--------------------------------");
            writer.printf("TOTAL : %.2f DH%n", totalAmount);
            writer.println("================================");
            writer.println("      Merci de votre visite !   ");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(parentComponent, message, title, JOptionPane.WARNING_MESSAGE);
    }
    
    public void showSuccess(String title, String message) {
        JOptionPane.showMessageDialog(parentComponent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
