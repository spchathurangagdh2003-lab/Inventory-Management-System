package com.aiinventory.dao;

import com.aiinventory.model.Category;
import com.aiinventory.util.DBConnection;
import com.aiinventory.util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public boolean addCategory(Category category) {

        boolean result = false;

        String sql = "INSERT INTO categories "
                + "(category_name, description, status) "
                + "VALUES (?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setString(3, category.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                result = true;
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Add Category Error");
            e.printStackTrace();
        }

        return result;
    }

    public List<Category> getAllCategories() {

        List<Category> categoryList = new ArrayList<Category>();

        String sql = "SELECT * FROM categories ORDER BY category_id DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Category category = new Category();

                category.setCategoryId(rs.getInt("category_id"));
                category.setCategoryName(rs.getString("category_name"));
                category.setDescription(rs.getString("description"));
                category.setStatus(rs.getString("status"));

                categoryList.add(category);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get All Categories Error");
            e.printStackTrace();
        }

        return categoryList;
    }

    public Category getCategoryById(int categoryId) {

        Category category = null;

        String sql = "SELECT * FROM categories WHERE category_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, categoryId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                category = new Category();

                category.setCategoryId(rs.getInt("category_id"));
                category.setCategoryName(rs.getString("category_name"));
                category.setDescription(rs.getString("description"));
                category.setStatus(rs.getString("status"));
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get Category By ID Error");
            e.printStackTrace();
        }

        return category;
    }

    public boolean updateCategory(Category category) {

        boolean result = false;

        String sql = "UPDATE categories SET "
                + "category_name = ?, "
                + "description = ?, "
                + "status = ? "
                + "WHERE category_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setString(3, category.getStatus());
            ps.setInt(4, category.getCategoryId());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                result = true;
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Update Category Error");
            e.printStackTrace();
        }

        return result;
    }

    public boolean deleteCategory(int categoryId) {

        boolean result = false;

        String sql = "DELETE FROM categories WHERE category_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, categoryId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                result = true;
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Delete Category Error");
            e.printStackTrace();
        }

        return result;
    }
}