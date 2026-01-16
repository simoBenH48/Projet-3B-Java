package com.pos.view.Sales;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class PaymentPanel extends JPanel {
    
    private JLabel lblTotal;
    private JLabel lblChange;
    private JComboBox<String> comboPaymentMode;
    private JTextField txtCashAmount;
    private JTextField txtCardAmount;
    private JButton btnPay;
    
    public PaymentPanel() {
        setPreferredSize(new Dimension(420, 0));
        setBackground(SalesTheme.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SalesTheme.BORDER),
            new EmptyBorder(25, 25, 25, 25)
        ));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        buildTotalSection();
        addSpacer(20);
        buildPaymentModeSection();
        addSpacer(15);
        buildAmountInputs();
        addSpacer(15);
        buildChangeDisplay();
        add(Box.createVerticalGlue());
        buildValidateButton();
    }
    
    private void buildTotalSection() {
        add(createSectionLabel("TOTAL À PAYER"));
        addSpacer(8);
        
        lblTotal = new JLabel("0,00 DH");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 42));
        lblTotal.setForeground(SalesTheme.PRIMARY);
        lblTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblTotal);
        
        addSpacer(15);
        add(createDivider());
    }
    
    private void buildPaymentModeSection() {
        add(createSectionLabel("MODE DE RÈGLEMENT"));
        addSpacer(8);
        
        comboPaymentMode = new JComboBox<>(new String[]{"💵 Espèces", "💳 Carte bancaire"});
        comboPaymentMode.setFont(new Font("SansSerif", Font.PLAIN, 15));
        comboPaymentMode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        comboPaymentMode.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(comboPaymentMode);
    }
    
    private void buildAmountInputs() {
        add(createSectionLabel("ESPÈCES REÇUES"));
        addSpacer(5);
        txtCashAmount = createAmountField();
        add(txtCashAmount);
        
        addSpacer(12);
        add(createSectionLabel("MONTANT CARTE"));
        addSpacer(5);
        txtCardAmount = createAmountField();
        txtCardAmount.setEnabled(false);
        add(txtCardAmount);
    }
    
    private void buildChangeDisplay() {
        add(createDivider());
        addSpacer(15);
        
        lblChange = new JLabel("Rendu : 0,00 DH");
        lblChange.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblChange.setForeground(SalesTheme.SUCCESS);
        lblChange.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblChange);
    }
    
    private void buildValidateButton() {
        btnPay = new JButton("✓  ENCAISSER");
        btnPay.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnPay.setBackground(SalesTheme.SUCCESS);
        btnPay.setForeground(Color.WHITE);
        btnPay.setFocusPainted(false);
        btnPay.setBorderPainted(false);
        btnPay.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPay.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        btnPay.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(btnPay);
    }
    
    private JTextField createAmountField() {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.BOLD, 20));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }
    
    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(SalesTheme.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
    
    private JSeparator createDivider() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(SalesTheme.BORDER_LIGHT);
        return sep;
    }
    
    private void addSpacer(int height) {
        add(Box.createRigidArea(new Dimension(0, height)));
    }
    
    public void setPayButtonListener(ActionListener listener) {
        btnPay.addActionListener(listener);
    }
    
    public JLabel getTotalLabel() { return lblTotal; }
    public JLabel getChangeLabel() { return lblChange; }
    public JComboBox<String> getPaymentModeCombo() { return comboPaymentMode; }
    public JTextField getCashAmountField() { return txtCashAmount; }
    public JTextField getCardAmountField() { return txtCardAmount; }
}
