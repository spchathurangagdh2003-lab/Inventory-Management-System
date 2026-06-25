package com.aiinventory.dao;

import com.aiinventory.model.Product;
import com.aiinventory.util.DBConnection;
import com.aiinventory.util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private String generateProductCode() {

        String code = "PRD001";

        String sql = "SELECT product_id FROM products "
                   + "ORDER BY product_id DESC LIMIT 1";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int nextId = rs.getInt("product_id") + 1;
                code = "PRD" + String.format("%03d", nextId);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Generate Product Code Error");
            e.printStackTrace();
        }

        return code;
    }

    public boolean addProduct(Product product) {

        boolean result = false;

        String sql = "INSERT INTO products "
                + "(product_code, product_name, category_id, unit_price, cost_price, quantity, reorder_level, expiry_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, generateProductCode());
            ps.setString(2, product.getProductName());
            ps.setInt(3, product.getCategoryId());
            ps.setDouble(4, product.getUnitPrice());
            ps.setDouble(5, product.getCostPrice());
            ps.setInt(6, product.getQuantity());
            ps.setInt(7, product.getReorderLevel());
            ps.setString(8, product.getExpiryDate());
            ps.setString(9, product.getStatus());

            result = ps.executeUpdate() > 0;

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Add Product Error");
            e.printStackTrace();
        }

        return result;
    }

    public List<Product> getAllProducts() {

        List<Product> productList = new ArrayList<Product>();

        String sql = "SELECT p.*, c.category_name "
                + "FROM products p "
                + "LEFT JOIN categories c ON p.category_id = c.category_id "
                + "ORDER BY p.product_id DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Product product = new Product();

                product.setProductId(rs.getInt("product_id"));
                product.setProductCode(rs.getString("product_code"));
                product.setProductName(rs.getString("product_name"));
                product.setCategoryId(rs.getInt("category_id"));
                product.setCategoryName(rs.getString("category_name"));
                product.setUnitPrice(rs.getDouble("unit_price"));
                product.setCostPrice(rs.getDouble("cost_price"));
                product.setQuantity(rs.getInt("quantity"));
                product.setReorderLevel(rs.getInt("reorder_level"));
                product.setExpiryDate(rs.getString("expiry_date"));
                product.setStatus(rs.getString("status"));

                productList.add(product);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get All Products Error");
            e.printStackTrace();
        }

        return productList;
    }

    public Product getProductById(int productId) {

        Product product = null;

        String sql = "SELECT p.*, c.category_name "
                + "FROM products p "
                + "LEFT JOIN categories c ON p.category_id = c.category_id "
                + "WHERE p.product_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, productId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                product = new Product();

                product.setProductId(rs.getInt("product_id"));
                product.setProductCode(rs.getString("product_code"));
                product.setProductName(rs.getString("product_name"));
                product.setCategoryId(rs.getInt("category_id"));
                product.setCategoryName(rs.getString("category_name"));
                product.setUnitPrice(rs.getDouble("unit_price"));
                product.setCostPrice(rs.getDouble("cost_price"));
                product.setQuantity(rs.getInt("quantity"));
                product.setReorderLevel(rs.getInt("reorder_level"));
                product.setExpiryDate(rs.getString("expiry_date"));
                product.setStatus(rs.getString("status"));
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get Product By ID Error");
            e.printStackTrace();
        }

        return product;
    }

    public boolean updateProduct(Product product) {

        boolean result = false;

        String sql = "UPDATE products SET "
                + "product_name = ?, "
                + "category_id = ?, "
                + "unit_price = ?, "
                + "cost_price = ?, "
                + "quantity = ?, "
                + "reorder_level = ?, "
                + "expiry_date = ?, "
                + "status = ? "
                + "WHERE product_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, product.getProductName());
            ps.setInt(2, product.getCategoryId());
            ps.setDouble(3, product.getUnitPrice());
            ps.setDouble(4, product.getCostPrice());
            ps.setInt(5, product.getQuantity());
            ps.setInt(6, product.getReorderLevel());
            ps.setString(7, product.getExpiryDate());
            ps.setString(8, product.getStatus());
            ps.setInt(9, product.getProductId());

            result = ps.executeUpdate() > 0;

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Update Product Error");
            e.printStackTrace();
        }

        return result;
    }

    public boolean deleteProduct(int productId) {

        boolean result = false;

        String sql = "DELETE FROM products WHERE product_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, productId);

            result = ps.executeUpdate() > 0;

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Delete Product Error");
            e.printStackTrace();
        }

        return result;
    }

    public List<Product> searchProducts(String keyword) {

        List<Product> productList = new ArrayList<Product>();

        String sql = "SELECT p.*, c.category_name "
                + "FROM products p "
                + "LEFT JOIN categories c ON p.category_id = c.category_id "
                + "WHERE p.product_code LIKE ? "
                + "OR p.product_name LIKE ? "
                + "OR c.category_name LIKE ? "
                + "ORDER BY p.product_id DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Product product = new Product();

                product.setProductId(rs.getInt("product_id"));
                product.setProductCode(rs.getString("product_code"));
                product.setProductName(rs.getString("product_name"));
                product.setCategoryId(rs.getInt("category_id"));
                product.setCategoryName(rs.getString("category_name"));
                product.setUnitPrice(rs.getDouble("unit_price"));
                product.setCostPrice(rs.getDouble("cost_price"));
                product.setQuantity(rs.getInt("quantity"));
                product.setReorderLevel(rs.getInt("reorder_level"));
                product.setExpiryDate(rs.getString("expiry_date"));
                product.setStatus(rs.getString("status"));

                productList.add(product);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Search Products Error");
            e.printStackTrace();
        }

        return productList;
    }
}