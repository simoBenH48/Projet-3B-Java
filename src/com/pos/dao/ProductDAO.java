package com.pos.dao;

import com.pos.model.Product;
import com.pos.connection.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private final String TABLE_NAME = "produits";
    private final String INSERT_SQL = "INSERT INTO " + TABLE_NAME + " (code_barre, designation, prix_vente, prix_achat, stock, id_categorie) VALUES (?, ?, ?, ?, ?, ?)";
    private final String SELECT_SQL = "SELECT * FROM " + TABLE_NAME;
    private final String UPDATE_SQL = "UPDATE " + TABLE_NAME + " SET prix_vente = ?, stock = ? WHERE id = ?";
    private final String DECREMENT_STOCK_SQL = "UPDATE " + TABLE_NAME + " SET stock = stock - ? WHERE id = ?";
    
    public void create(Product product) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, product.getBarcode());
            ps.setString(2, product.getName());
            ps.setDouble(3, product.getPrice());
            ps.setDouble(4, product.getPurchasePrice());
            ps.setInt(5, product.getStock());
            ps.setInt(6, product.getCategoryId());
            ps.executeUpdate();
        }
    }

    public Product getProductByBarcode(String barcode) {
        String sql = "SELECT id, code_barre, designation, prix_vente, prix_achat, stock, id_categorie FROM " + TABLE_NAME + " WHERE code_barre = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, barcode);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Product(
                        rs.getInt("id"),
                        rs.getString("code_barre"),
                        rs.getString("designation"),
                        rs.getDouble("prix_vente"),
                        rs.getDouble("prix_achat"),
                        rs.getInt("stock"),
                        rs.getInt("id_categorie")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_SQL)) {
            
            while (rs.next()) {
                list.add(new Product(
                    rs.getInt("id"),
                    rs.getString("code_barre"),
                    rs.getString("designation"),
                    rs.getDouble("prix_vente"),
                    rs.getDouble("prix_achat"),
                    rs.getInt("stock"),
                    rs.getInt("id_categorie")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void updateProduct(int id, double newPrice, int newStock) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_SQL)) {
            pstmt.setDouble(1, newPrice);
            pstmt.setInt(2, newStock);
            pstmt.setInt(3, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStock(int productId, int quantitySold) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(DECREMENT_STOCK_SQL)) {
            pstmt.setInt(1, quantitySold);
            pstmt.setInt(2, productId);
            pstmt.executeUpdate();
        }
    }
}
