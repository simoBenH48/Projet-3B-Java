package com.pos.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.pos.connection.DBConnection;
import com.pos.model.ShopSettings;

public class ShopSettingsDAO {

    private final String TABLE_NAME = "shop_settings";
    private final String SELECT_SQL = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
    private final String INSERT_SQL = "INSERT INTO " + TABLE_NAME + " (shop_name, address, phone, email, currency) VALUES (?, ?, ?, ?, ?)";
    private final String UPDATE_SQL = "UPDATE " + TABLE_NAME + " SET shop_name = ?, address = ?, phone = ?, email = ?, currency = ? WHERE id = ?";

    public ShopSettingsDAO() {
    }

    public ShopSettings getById(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ShopSettings(
                        rs.getInt("id"),
                        rs.getString("shop_name"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("currency")
                    );
                }
            }
        }
        return null;
    }

    public ShopSettings getDefault() throws SQLException {
        return getById(1);
    }

    public void create(ShopSettings settings) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, settings.getShopName());
            ps.setString(2, settings.getAddress());
            ps.setString(3, settings.getPhone());
            ps.setString(4, settings.getEmail());
            ps.setString(5, settings.getCurrency());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    settings.setId(rs.getInt(1));
                }
            }
        }
    }

    public void update(ShopSettings settings) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, settings.getShopName());
            ps.setString(2, settings.getAddress());
            ps.setString(3, settings.getPhone());
            ps.setString(4, settings.getEmail());
            ps.setString(5, settings.getCurrency());
            ps.setInt(6, settings.getId());
            ps.executeUpdate();
        }
    }
}
