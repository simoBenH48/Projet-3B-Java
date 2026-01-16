package com.pos.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.pos.connection.DBConnection;
import com.pos.model.Category;

public class CategoryDAO {

    private final String TABLE_NAME = "categories";
    private final String INSERT_SQL = "INSERT INTO " + TABLE_NAME + " (nom, description) VALUES (?, ?)";
    private final String SELECT_SQL = "SELECT * FROM " + TABLE_NAME;

    public CategoryDAO() {
    }

    public List<Category> getAll() throws Exception {
        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_SQL, Statement.RETURN_GENERATED_KEYS)
        ) {
            List<Category> categories = new ArrayList<>();
            var rs = ps.executeQuery();
            while (rs.next()) {
                Category category = new Category();
                category.setId(rs.getInt("id"));
                category.setNom(rs.getString("nom"));
                category.setDescription(rs.getString("description"));
                categories.add(category);
            }
            return categories;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    public void create(Category category) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, category.getNom());
            ps.setString(2, category.getDescription());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}
