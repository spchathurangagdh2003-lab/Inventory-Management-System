package com.aiinventory.dao;

import com.aiinventory.model.Inventory;
import com.aiinventory.util.DBConnection;
import com.aiinventory.util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public boolean addStockMovement(Inventory inventory) {

        boolean result = false;

        String findProductSql =
                "SELECT product_id FROM products WHERE product_code = ?";

        String insertSql =
                "INSERT INTO stock_movements "
                + "(product_id, movement_type, quantity, note) "
                + "VALUES (?, ?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement findPs = con.prepareStatement(findProductSql);
            findPs.setString(1, inventory.getProductCode());

            ResultSet rs = findPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Product code not found: "
                        + inventory.getProductCode());
                return false;
            }

            int productId = rs.getInt("product_id");

            rs.close();
            findPs.close();

            String updateProductSql = "";

            if ("IN".equals(inventory.getMovementType())) {

                updateProductSql =
                        "UPDATE products SET quantity = quantity + ? "
                        + "WHERE product_id = ?";

            } else if ("OUT".equals(inventory.getMovementType())) {

                updateProductSql =
                        "UPDATE products SET quantity = quantity - ? "
                        + "WHERE product_id = ?";

            } else if ("ADJUST".equals(inventory.getMovementType())) {

                updateProductSql =
                        "UPDATE products SET quantity = ? "
                        + "WHERE product_id = ?";
            }

            PreparedStatement ps1 = con.prepareStatement(insertSql);

            ps1.setInt(1, productId);
            ps1.setString(2, inventory.getMovementType());
            ps1.setInt(3, inventory.getQuantity());
            ps1.setString(4, inventory.getNote());

            int rows1 = ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement(updateProductSql);

            ps2.setInt(1, inventory.getQuantity());
            ps2.setInt(2, productId);

            int rows2 = ps2.executeUpdate();

            if (rows1 > 0 && rows2 > 0) {
                result = true;
            }

            ps1.close();
            ps2.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Add Stock Movement Error");
            e.printStackTrace();
        }

        return result;
    }

    public List<Inventory> getAllStockMovements() {

        List<Inventory> list = new ArrayList<Inventory>();

        String sql =
                "SELECT s.*, p.product_code, p.product_name "
                + "FROM stock_movements s "
                + "LEFT JOIN products p ON s.product_id = p.product_id "
                + "ORDER BY s.stock_id DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Inventory inventory = new Inventory();

                inventory.setStockId(rs.getInt("stock_id"));
                inventory.setProductId(rs.getInt("product_id"));
                inventory.setProductCode(rs.getString("product_code"));
                inventory.setProductName(rs.getString("product_name"));
                inventory.setMovementType(rs.getString("movement_type"));
                inventory.setQuantity(rs.getInt("quantity"));
                inventory.setNote(rs.getString("note"));
                inventory.setMovementDate(rs.getString("movement_date"));

                list.add(inventory);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get Stock Movements Error");
            e.printStackTrace();
        }

        return list;
    }
}