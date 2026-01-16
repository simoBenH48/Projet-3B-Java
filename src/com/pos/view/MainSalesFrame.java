package com.pos.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.pos.dao.ProductDAO;
import com.pos.model.Product;
import com.pos.view.Sales.*;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

public class MainSalesFrame extends JFrame {
    
    // UI Components
    private ProductListPanel productListPanel;
    private PaymentPanel paymentPanel;
    
    // Data
    private double totalAmount = 0.0;
    private final ProductDAO productDAO = new ProductDAO();
    private final int userId;
    private final String userRole;
    
    // Services
    private PaymentService paymentService;

    public MainSalesFrame(int userId, String role) {
        this.userId = userId;
        this.userRole = role;
        this.paymentService = new PaymentService(this);
        
        initializeFrame();
        buildUI();
        attachListeners();
    }
    
    private void initializeFrame() {
        setTitle("Point de Vente - Terminal");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(SalesTheme.BG_LIGHT);
    }
    
    private void buildUI() {
        setLayout(new BorderLayout());
        add(new HeaderPanel(userRole), BorderLayout.NORTH);
        
        JPanel contentWrapper = new JPanel(new BorderLayout(20, 0));
        contentWrapper.setBorder(new EmptyBorder(25, 25, 25, 25));
        contentWrapper.setBackground(SalesTheme.BG_LIGHT);
        
        productListPanel = new ProductListPanel();
        productListPanel.applyTableSecurity(userRole);
        
        paymentPanel = new PaymentPanel();
        
        contentWrapper.add(productListPanel, BorderLayout.CENTER);
        contentWrapper.add(paymentPanel, BorderLayout.EAST);
        
        add(contentWrapper, BorderLayout.CENTER);
    }
    
    private void attachListeners() {
        // Barcode input handler
        productListPanel.getBarcodeField().addActionListener(e -> {
            String barcode = productListPanel.getBarcodeField().getText().trim();
            if (!barcode.isEmpty()) {
                addProductToSale(barcode);
                productListPanel.getBarcodeField().setText("");
            }
        });
        
        // Payment mode change handler
        paymentPanel.getPaymentModeCombo().addActionListener(e -> handlePaymentModeChange());
        
        // Change calculator on amount input
        KeyAdapter calcHandler = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calculateChange();
            }
        };
        paymentPanel.getCashAmountField().addKeyListener(calcHandler);
        paymentPanel.getCardAmountField().addKeyListener(calcHandler);
        
        // Pay button
        paymentPanel.setPayButtonListener(e -> processPayment());
    }
    
    // ==================== BUSINESS LOGIC ====================
    
    private void handlePaymentModeChange() {
        String mode = (String) paymentPanel.getPaymentModeCombo().getSelectedItem();
        boolean isCash = mode.contains("Espèces");
        
        paymentPanel.getCashAmountField().setEnabled(isCash);
        paymentPanel.getCardAmountField().setEnabled(!isCash);
        
        if (!isCash) {
            paymentPanel.getCardAmountField().setText(String.format("%.2f", totalAmount));
            paymentPanel.getCashAmountField().setText("0");
        }
        calculateChange();
    }

    private void calculateChange() {
        try {
            double cash = paymentService.parseAmount(paymentPanel.getCashAmountField().getText());
            double card = paymentService.parseAmount(paymentPanel.getCardAmountField().getText());
            double diff = (cash + card) - totalAmount;
            
            JLabel lblChange = paymentPanel.getChangeLabel();
            if (diff >= 0) {
                lblChange.setText(String.format("Rendu : %.2f DH", diff));
                lblChange.setForeground(SalesTheme.SUCCESS);
            } else {
                lblChange.setText(String.format("Reste dû : %.2f DH", Math.abs(diff)));
                lblChange.setForeground(SalesTheme.DANGER);
            }
        } catch (NumberFormatException ex) {
            paymentPanel.getChangeLabel().setText("Montant invalide");
            paymentPanel.getChangeLabel().setForeground(SalesTheme.DANGER);
        }
    }

    private void processPayment() {
        DefaultTableModel tableModel = productListPanel.getTableModel();
        
        if (tableModel.getRowCount() == 0) {
            paymentService.showWarning("Panier vide", "Veuillez scanner des articles avant d'encaisser.");
            return;
        }

        String mode = (String) paymentPanel.getPaymentModeCombo().getSelectedItem();
        if (mode.contains("Carte") && !paymentService.showCardDialog()) {
            return;
        }

        try {
            double cash = paymentService.parseAmount(paymentPanel.getCashAmountField().getText());
            double card = paymentService.parseAmount(paymentPanel.getCardAmountField().getText());

            if ((cash + card) < totalAmount) {
                paymentService.showWarning("Paiement insuffisant", "Le montant total n'est pas couvert.");
                return;
            }
            
            int saleId = paymentService.persistSale(totalAmount, userId, mode);
            paymentService.showSuccess("Vente validée", "Transaction #" + saleId + " enregistrée avec succès !");
            paymentService.generateReceipt(saleId, mode, totalAmount, tableModel);
            resetTerminal();
            
        } catch (NumberFormatException ex) {
            paymentService.showWarning("Erreur de saisie", "Veuillez entrer des montants valides.");
        } catch (SQLException ex) {
            paymentService.showWarning("Erreur base de données", ex.getMessage());
        }
    }

    private void addProductToSale(String barcode) {
        Product product = productDAO.getProductByBarcode(barcode);
        
        if (product != null && product.getStock() > 0) {
            productListPanel.getTableModel().addRow(new Object[]{
                product.getId(),
                product.getName(),
                String.format("%.2f", product.getPrice()),
                1,
                String.format("%.2f", product.getPrice())
            });
            totalAmount += product.getPrice();
            paymentPanel.getTotalLabel().setText(String.format("%.2f DH", totalAmount));
            calculateChange();
        } else {
            paymentService.showWarning("Article introuvable", "Code-barres non reconnu ou stock épuisé.");
        }
    }

    private void resetTerminal() {
        productListPanel.getTableModel().setRowCount(0);
        totalAmount = 0.0;
        paymentPanel.getTotalLabel().setText("0,00 DH");
        paymentPanel.getCashAmountField().setText("");
        paymentPanel.getCardAmountField().setText("");
        paymentPanel.getChangeLabel().setText("Rendu : 0,00 DH");
        paymentPanel.getChangeLabel().setForeground(SalesTheme.SUCCESS);
        productListPanel.getBarcodeField().requestFocus();
    }
}

