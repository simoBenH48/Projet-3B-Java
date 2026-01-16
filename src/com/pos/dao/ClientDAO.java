package com.pos.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pos.connection.DBConnection;
import com.pos.model.Client;

public class ClientDAO {

    static final String TABLE_NAME = "clients";
    static final String INSERT_SQL = "INSERT INTO " + TABLE_NAME + " (nom, prenom, telephone, email) VALUES (?, ?, ?, ?)";
    static final String SELECT_SQL = "SELECT * FROM " + TABLE_NAME;
    static final String UPDATE_SQL = "UPDATE " + TABLE_NAME + " SET nom = ?, prenom = ?, telephone = ?, email = ? WHERE id = ?";

    public void createClient(String nom, String prenom, String telephone, String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, telephone);
            ps.setString(4, email);
            ps.executeUpdate();
        }
    }

    public List<Client> getAll() throws SQLException {
        List<Client> clients = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                Client client = new Client(
                    rs.getInt("id"), 
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("email"));
                clients.add(client);
            }
            return clients;
        }
    }

    public void updateClient(int id, String nom, String prenom, String telephone, String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, telephone);
            ps.setString(4, email);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }
}