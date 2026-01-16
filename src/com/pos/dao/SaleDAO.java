package com.pos.dao;
import com.pos.connection.DBConnection;
import com.pos.model.Vente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    final static String TABLE_NAME = "ventes";
    final static String INSERT_SQL = "INSERT INTO " + TABLE_NAME + " (total, user_id, client_id) VALUES (?, ?, ?)";

    public int createSale(double total, int userId, Integer clientId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, total);
            ps.setInt(2, userId);
            if (clientId != null) {
                ps.setInt(3, clientId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.executeUpdate();
            
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    public List<Object[]> getRevenueByDay(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        String sql = "SELECT DATE(date_vente) as jour, SUM(total) as chiffre_affaires, COUNT(*) as nb_ventes " +
                     "FROM " + TABLE_NAME + " WHERE date_vente BETWEEN ? AND ? " +
                     "GROUP BY DATE(date_vente) ORDER BY jour";
        List<Object[]> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{
                        rs.getDate("jour"),
                        rs.getDouble("chiffre_affaires"),
                        rs.getInt("nb_ventes")
                    });
                }
            }
        }
        return results;
    }

    public List<Object[]> getRevenueByMonth(int year) throws SQLException {
        String sql = "SELECT MONTH(date_vente) as mois, YEAR(date_vente) as annee, " +
                     "SUM(total) as chiffre_affaires, COUNT(*) as nb_ventes " +
                     "FROM " + TABLE_NAME + " WHERE YEAR(date_vente) = ? " +
                     "GROUP BY YEAR(date_vente), MONTH(date_vente) ORDER BY mois";
        List<Object[]> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{
                        rs.getInt("mois"),
                        rs.getInt("annee"),
                        rs.getDouble("chiffre_affaires"),
                        rs.getInt("nb_ventes")
                    });
                }
            }
        }
        return results;
    }

    public List<Object[]> getTopSellingProducts(int limit) throws SQLException {
        String sql = "SELECT p.designation, p.code_barre, SUM(dv.quantite) as total_vendu, " +
                     "SUM(dv.quantite * dv.prix_unitaire) as chiffre_affaires " +
                     "FROM detail_vente dv " +
                     "JOIN produits p ON dv.produit_id = p.id " +
                     "GROUP BY p.id, p.designation, p.code_barre " +
                     "ORDER BY total_vendu DESC LIMIT ?";
        List<Object[]> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{
                        rs.getString("designation"),
                        rs.getString("code_barre"),
                        rs.getInt("total_vendu"),
                        rs.getDouble("chiffre_affaires")
                    });
                }
            }
        }
        return results;
    }

    public List<Object[]> getSalesByCashier(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        String sql = "SELECT u.username, u.role, COUNT(v.id) as nb_ventes, SUM(v.total) as chiffre_affaires " +
                     "FROM " + TABLE_NAME + " v " +
                     "JOIN users u ON v.user_id = u.id " +
                     "WHERE v.date_vente BETWEEN ? AND ? " +
                     "GROUP BY u.id, u.username, u.role " +
                     "ORDER BY chiffre_affaires DESC";
        List<Object[]> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getInt("nb_ventes"),
                        rs.getDouble("chiffre_affaires")
                    });
                }
            }
        }
        return results;
    }

    public double getTotalRevenue(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM " + TABLE_NAME + 
                     " WHERE date_vente BETWEEN ? AND ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0;
    }

    public int getTotalSalesCount(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM " + TABLE_NAME + 
                     " WHERE date_vente BETWEEN ? AND ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        return 0;
    }
}
