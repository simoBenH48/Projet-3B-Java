package com.pos.view;

import com.pos.dao.SaleDAO;
import com.pos.connection.DBConnection;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.*;
import net.sf.jasperreports.engine.type.HorizontalTextAlignEnum;
import net.sf.jasperreports.engine.type.VerticalTextAlignEnum;
import net.sf.jasperreports.view.JasperViewer;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class ReportsFrame extends JFrame {

    private final SaleDAO saleDAO;
    private final DecimalFormat currencyFormat = new DecimalFormat("#,##0.00 MAD");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // UI Components
    private JTabbedPane tabbedPane;
    private JSpinner startDateSpinner, endDateSpinner;
    private JSpinner yearSpinner;
    private JSpinner topNSpinner;
    private JTable revenueByDayTable, revenueByMonthTable, topProductsTable, salesByCashierTable;
    private JLabel totalRevenueLabel, totalSalesLabel;
    
    // Colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 73, 94);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);

    public ReportsFrame() {
        super("📊 Rapports et Statistiques");
        this.saleDAO = new SaleDAO();
        initializeUI();
    }

    private void initializeUI() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);

        // Header Panel
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Main Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("📅 CA par Jour", createRevenueByDayPanel());
        tabbedPane.addTab("📆 CA par Mois", createRevenueByMonthPanel());
        tabbedPane.addTab("🏆 Produits Top Ventes", createTopProductsPanel());
        tabbedPane.addTab("👤 Ventes par Caissier", createSalesByCashierPanel());
        add(tabbedPane, BorderLayout.CENTER);

        // Footer with export buttons
        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("📊 Tableau de Bord - Rapports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // Summary Panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        summaryPanel.setOpaque(false);

        totalRevenueLabel = createSummaryLabel("CA Total: --");
        totalSalesLabel = createSummaryLabel("Ventes: --");

        summaryPanel.add(totalRevenueLabel);
        summaryPanel.add(totalSalesLabel);
        header.add(summaryPanel, BorderLayout.EAST);

        return header;
    }

    private JLabel createSummaryLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1),
            new EmptyBorder(8, 15, 8, 15)
        ));
        return label;
    }

    private JPanel createRevenueByDayPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(BACKGROUND_COLOR);

        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR), "📅 Période",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR
        ));

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        Date defaultStart = cal.getTime();
        Date defaultEnd = new Date();

        filterPanel.add(new JLabel("Du:"));
        startDateSpinner = new JSpinner(new SpinnerDateModel(defaultStart, null, null, Calendar.DAY_OF_MONTH));
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "dd/MM/yyyy"));
        filterPanel.add(startDateSpinner);

        filterPanel.add(new JLabel("Au:"));
        endDateSpinner = new JSpinner(new SpinnerDateModel(defaultEnd, null, null, Calendar.DAY_OF_MONTH));
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "dd/MM/yyyy"));
        filterPanel.add(endDateSpinner);

        JButton refreshBtn = createStyledButton("🔄 Actualiser", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> loadRevenueByDay());
        filterPanel.add(refreshBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Date", "Chiffre d'Affaires", "Nombre de Ventes"};
        revenueByDayTable = createStyledTable(columns);
        panel.add(new JScrollPane(revenueByDayTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRevenueByMonthPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(BACKGROUND_COLOR);

        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR), "📆 Année",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR
        ));

        filterPanel.add(new JLabel("Année:"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(
            Calendar.getInstance().get(Calendar.YEAR), 2020, 2030, 1
        ));
        yearSpinner.setEditor(new JSpinner.NumberEditor(yearSpinner, "####"));
        filterPanel.add(yearSpinner);

        JButton refreshBtn = createStyledButton("🔄 Actualiser", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> loadRevenueByMonth());
        filterPanel.add(refreshBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Mois", "Année", "Chiffre d'Affaires", "Nombre de Ventes"};
        revenueByMonthTable = createStyledTable(columns);
        panel.add(new JScrollPane(revenueByMonthTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTopProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(BACKGROUND_COLOR);

        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR), "🏆 Top Produits",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR
        ));

        filterPanel.add(new JLabel("Afficher Top:"));
        topNSpinner = new JSpinner(new SpinnerNumberModel(10, 5, 100, 5));
        filterPanel.add(topNSpinner);

        JButton refreshBtn = createStyledButton("🔄 Actualiser", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> loadTopProducts());
        filterPanel.add(refreshBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Rang", "Produit", "Code Barre", "Quantité Vendue", "Chiffre d'Affaires"};
        topProductsTable = createStyledTable(columns);
        panel.add(new JScrollPane(topProductsTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSalesByCashierPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(BACKGROUND_COLOR);

        // Filter Panel (reuses date spinners concept)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR), "👤 Performance Caissiers",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14), PRIMARY_COLOR
        ));

        filterPanel.add(new JLabel("Période: Utiliser les dates de l'onglet 'CA par Jour'"));

        JButton refreshBtn = createStyledButton("🔄 Actualiser", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> loadSalesByCashier());
        filterPanel.add(refreshBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Caissier", "Rôle", "Nombre de Ventes", "Chiffre d'Affaires"};
        salesByCashierTable = createStyledTable(columns);
        panel.add(new JScrollPane(salesByCashierTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        footer.setBackground(SECONDARY_COLOR);

        JButton pdfBtn = createStyledButton("📄 Exporter PDF", new Color(192, 57, 43));
        pdfBtn.addActionListener(e -> exportToPDF());
        footer.add(pdfBtn);

        JButton excelBtn = createStyledButton("📊 Exporter Excel", SUCCESS_COLOR);
        excelBtn.addActionListener(e -> exportToExcel());
        footer.add(excelBtn);

        JButton previewBtn = createStyledButton("👁 Aperçu Rapport", PRIMARY_COLOR);
        previewBtn.addActionListener(e -> previewReport());
        footer.add(previewBtn);

        JButton loadAllBtn = createStyledButton("📥 Charger Tous", new Color(142, 68, 173));
        loadAllBtn.addActionListener(e -> loadAllData());
        footer.add(loadAllBtn);

        return footer;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JTable createStyledTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(174, 214, 241));
        
        // Center align all cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        return table;
    }

    // Data Loading Methods
    private void loadRevenueByDay() {
        try {
            Date startDate = (Date) startDateSpinner.getValue();
            Date endDate = (Date) endDateSpinner.getValue();
            
            List<Object[]> data = saleDAO.getRevenueByDay(startDate, endDate);
            DefaultTableModel model = (DefaultTableModel) revenueByDayTable.getModel();
            model.setRowCount(0);
            
            for (Object[] row : data) {
                model.addRow(new Object[]{
                    dateFormat.format(row[0]),
                    currencyFormat.format(row[1]),
                    row[2]
                });
            }
            
            updateSummary(startDate, endDate);
        } catch (SQLException ex) {
            showError("Erreur lors du chargement des données: " + ex.getMessage());
        }
    }

    private void loadRevenueByMonth() {
        try {
            int year = (Integer) yearSpinner.getValue();
            List<Object[]> data = saleDAO.getRevenueByMonth(year);
            DefaultTableModel model = (DefaultTableModel) revenueByMonthTable.getModel();
            model.setRowCount(0);
            
            String[] monthNames = {"", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
            
            for (Object[] row : data) {
                int monthNum = (Integer) row[0];
                model.addRow(new Object[]{
                    monthNames[monthNum],
                    row[1],
                    currencyFormat.format(row[2]),
                    row[3]
                });
            }
        } catch (SQLException ex) {
            showError("Erreur lors du chargement des données: " + ex.getMessage());
        }
    }

    private void loadTopProducts() {
        try {
            int limit = (Integer) topNSpinner.getValue();
            List<Object[]> data = saleDAO.getTopSellingProducts(limit);
            DefaultTableModel model = (DefaultTableModel) topProductsTable.getModel();
            model.setRowCount(0);
            
            int rank = 1;
            for (Object[] row : data) {
                model.addRow(new Object[]{
                    rank++,
                    row[0],
                    row[1],
                    row[2],
                    currencyFormat.format(row[3])
                });
            }
        } catch (SQLException ex) {
            showError("Erreur lors du chargement des données: " + ex.getMessage());
        }
    }

    private void loadSalesByCashier() {
        try {
            Date startDate = (Date) startDateSpinner.getValue();
            Date endDate = (Date) endDateSpinner.getValue();
            
            List<Object[]> data = saleDAO.getSalesByCashier(startDate, endDate);
            DefaultTableModel model = (DefaultTableModel) salesByCashierTable.getModel();
            model.setRowCount(0);
            
            for (Object[] row : data) {
                model.addRow(new Object[]{
                    row[0],
                    row[1],
                    row[2],
                    currencyFormat.format(row[3])
                });
            }
        } catch (SQLException ex) {
            showError("Erreur lors du chargement des données: " + ex.getMessage());
        }
    }

    private void loadAllData() {
        loadRevenueByDay();
        loadRevenueByMonth();
        loadTopProducts();
        loadSalesByCashier();
        JOptionPane.showMessageDialog(this, "✅ Toutes les données ont été chargées!", 
            "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateSummary(Date startDate, Date endDate) {
        try {
            double totalRevenue = saleDAO.getTotalRevenue(startDate, endDate);
            int totalSales = saleDAO.getTotalSalesCount(startDate, endDate);
            
            totalRevenueLabel.setText("CA Total: " + currencyFormat.format(totalRevenue));
            totalSalesLabel.setText("Ventes: " + totalSales);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // JasperReports Export Methods
    private void exportToPDF() {
        try {
            JasperPrint jasperPrint = generateJasperReport();
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Exporter en PDF");
            fileChooser.setSelectedFile(new File("rapport_ventes_" + 
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".pdf")) {
                    filePath += ".pdf";
                }
                
                JasperExportManager.exportReportToPdfFile(jasperPrint, filePath);
                JOptionPane.showMessageDialog(this, 
                    "✅ Rapport PDF exporté avec succès!\n" + filePath,
                    "Export PDF", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Erreur lors de l'export PDF: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void exportToExcel() {
        try {
            JasperPrint jasperPrint = generateJasperReport();
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Exporter en Excel");
            fileChooser.setSelectedFile(new File("rapport_ventes_" + 
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".xlsx")) {
                    filePath += ".xlsx";
                }
                
                JRXlsxExporter exporter = new JRXlsxExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(filePath));
                
                SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
                configuration.setOnePagePerSheet(false);
                configuration.setDetectCellType(true);
                configuration.setWhitePageBackground(false);
                exporter.setConfiguration(configuration);
                
                exporter.exportReport();
                
                JOptionPane.showMessageDialog(this, 
                    "✅ Rapport Excel exporté avec succès!\n" + filePath,
                    "Export Excel", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Erreur lors de l'export Excel: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void previewReport() {
        try {
            JasperPrint jasperPrint = generateJasperReport();
            JasperViewer.viewReport(jasperPrint, false);
        } catch (Exception ex) {
            showError("Erreur lors de l'aperçu: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private JasperPrint generateJasperReport() throws JRException, SQLException {
        // Create report design programmatically
        JasperDesign jasperDesign = new JasperDesign();
        jasperDesign.setName("SalesReport");
        jasperDesign.setPageWidth(595);
        jasperDesign.setPageHeight(842);
        jasperDesign.setColumnWidth(515);
        jasperDesign.setLeftMargin(40);
        jasperDesign.setRightMargin(40);
        jasperDesign.setTopMargin(50);
        jasperDesign.setBottomMargin(50);

        // Define fields
        addField(jasperDesign, "productName", String.class);
        addField(jasperDesign, "quantitySold", Integer.class);
        addField(jasperDesign, "revenue", Double.class);

        // Title Band
        JRDesignBand titleBand = new JRDesignBand();
        titleBand.setHeight(80);
        
        JRDesignStaticText titleText = new JRDesignStaticText();
        titleText.setX(0);
        titleText.setY(10);
        titleText.setWidth(515);
        titleText.setHeight(40);
        titleText.setText("📊 Rapport des Ventes - Top Produits");
        titleText.setFontSize(22f);
        titleText.setBold(true);
        titleText.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        titleBand.addElement(titleText);
        
        JRDesignStaticText dateText = new JRDesignStaticText();
        dateText.setX(0);
        dateText.setY(55);
        dateText.setWidth(515);
        dateText.setHeight(20);
        dateText.setText("Généré le: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        dateText.setFontSize(10f);
        dateText.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        titleBand.addElement(dateText);
        
        jasperDesign.setTitle(titleBand);

        // Column Header Band
        JRDesignBand columnHeaderBand = new JRDesignBand();
        columnHeaderBand.setHeight(30);
        
        addColumnHeader(columnHeaderBand, "Produit", 0, 250);
        addColumnHeader(columnHeaderBand, "Qté Vendue", 250, 130);
        addColumnHeader(columnHeaderBand, "CA (MAD)", 380, 135);
        
        jasperDesign.setColumnHeader(columnHeaderBand);

        // Detail Band
        JRDesignBand detailBand = new JRDesignBand();
        detailBand.setHeight(25);
        
        addDetailField(detailBand, "productName", 0, 250);
        addDetailFieldExpression(detailBand, "$F{quantitySold}", 250, 130);
        addDetailFieldExpression(detailBand, "new java.text.DecimalFormat(\"#,##0.00\").format($F{revenue})", 380, 135);
        
        ((JRDesignSection) jasperDesign.getDetailSection()).addBand(detailBand);

        // Compile report
        JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

        // Prepare data
        List<Map<String, Object>> dataList = new ArrayList<>();
        List<Object[]> topProducts = saleDAO.getTopSellingProducts((Integer) topNSpinner.getValue());
        
        for (Object[] row : topProducts) {
            Map<String, Object> dataRow = new HashMap<>();
            dataRow.put("productName", row[0]);
            dataRow.put("quantitySold", row[2]);
            dataRow.put("revenue", row[3]);
            dataList.add(dataRow);
        }

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataList);
        
        // Fill report
        Map<String, Object> parameters = new HashMap<>();
        return JasperFillManager.fillReport(jasperReport, parameters, dataSource);
    }

    private void addField(JasperDesign design, String name, Class<?> clazz) throws JRException {
        JRDesignField field = new JRDesignField();
        field.setName(name);
        field.setValueClass(clazz);
        design.addField(field);
    }

    private void addColumnHeader(JRDesignBand band, String text, int x, int width) {
        JRDesignStaticText staticText = new JRDesignStaticText();
        staticText.setX(x);
        staticText.setY(0);
        staticText.setWidth(width);
        staticText.setHeight(25);
        staticText.setText(text);
        staticText.setFontSize(12f);
        staticText.setBold(true);
        staticText.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        staticText.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        staticText.setMode(net.sf.jasperreports.engine.type.ModeEnum.OPAQUE);
        staticText.setBackcolor(new Color(41, 128, 185));
        staticText.setForecolor(Color.WHITE);
        band.addElement(staticText);
    }

    private void addDetailField(JRDesignBand band, String fieldName, int x, int width) {
        JRDesignTextField textField = new JRDesignTextField();
        textField.setX(x);
        textField.setY(0);
        textField.setWidth(width);
        textField.setHeight(20);
        textField.setExpression(new JRDesignExpression("$F{" + fieldName + "}"));
        textField.setHorizontalTextAlign(HorizontalTextAlignEnum.LEFT);
        textField.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        band.addElement(textField);
    }

    private void addDetailFieldExpression(JRDesignBand band, String expression, int x, int width) {
        JRDesignTextField textField = new JRDesignTextField();
        textField.setX(x);
        textField.setY(0);
        textField.setWidth(width);
        textField.setHeight(20);
        textField.setExpression(new JRDesignExpression(expression));
        textField.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        textField.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        band.addElement(textField);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
