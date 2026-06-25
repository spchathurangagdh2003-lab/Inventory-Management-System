package com.aiinventory.dao;

import com.aiinventory.model.Sale;
import com.aiinventory.model.SaleItem;
import com.aiinventory.util.DBConnection;
import com.aiinventory.util.LogUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    public int createSale(Sale sale, List<SaleItem> itemList) {

        int saleId = 0;
        Connection con = null;

        String saleSql = "INSERT INTO sales "
                + "(invoice_no, total_amount, discount, net_amount, created_by) "
                + "VALUES (?, ?, ?, ?, ?)";

        String itemSql = "INSERT INTO sale_items "
                + "(sale_id, product_id, quantity, unit_price, total_price) "
                + "VALUES (?, ?, ?, ?, ?)";

        String stockSql = "UPDATE products SET quantity = quantity - ? "
                + "WHERE product_id = ?";

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            PreparedStatement salePs =
                    con.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);

            salePs.setString(1, sale.getInvoiceNo());
            salePs.setDouble(2, sale.getTotalAmount());
            salePs.setDouble(3, sale.getDiscount());
            salePs.setDouble(4, sale.getNetAmount());
            salePs.setInt(5, sale.getCreatedBy());

            int saleRows = salePs.executeUpdate();

            if (saleRows > 0) {

                ResultSet generatedKeys = salePs.getGeneratedKeys();

                if (generatedKeys.next()) {
                    saleId = generatedKeys.getInt(1);
                }

                generatedKeys.close();

                PreparedStatement itemPs = con.prepareStatement(itemSql);
                PreparedStatement stockPs = con.prepareStatement(stockSql);

                for (SaleItem item : itemList) {

                    itemPs.setInt(1, saleId);
                    itemPs.setInt(2, item.getProductId());
                    itemPs.setInt(3, item.getQuantity());
                    itemPs.setDouble(4, item.getUnitPrice());
                    itemPs.setDouble(5, item.getTotalPrice());
                    itemPs.addBatch();

                    stockPs.setInt(1, item.getQuantity());
                    stockPs.setInt(2, item.getProductId());
                    stockPs.addBatch();
                }

                itemPs.executeBatch();
                stockPs.executeBatch();

                itemPs.close();
                stockPs.close();

                con.commit();
            }

            salePs.close();

        } catch (Exception e) {

            saleId = 0;
            System.out.println("Create Sale Error");
            e.printStackTrace();

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return saleId;
    }

    public String generateInvoiceNo() {

        String invoiceNo = "INV-1001";

        String sql = "SELECT sale_id FROM sales ORDER BY sale_id DESC LIMIT 1";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int lastId = rs.getInt("sale_id");
                int newId = lastId + 1001;

                invoiceNo = "INV-" + newId;
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Generate Invoice Error");
            e.printStackTrace();
        }

        return invoiceNo;
    }

    public List<Sale> getAllSales() {

        List<Sale> saleList = new ArrayList<Sale>();

        String sql = "SELECT s.*, u.full_name "
                + "FROM sales s "
                + "LEFT JOIN users u ON s.created_by = u.user_id "
                + "ORDER BY s.sale_id DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Sale sale = new Sale();

                sale.setSaleId(rs.getInt("sale_id"));
                sale.setInvoiceNo(rs.getString("invoice_no"));
                sale.setSaleDate(rs.getString("sale_date"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setDiscount(rs.getDouble("discount"));
                sale.setNetAmount(rs.getDouble("net_amount"));
                sale.setCreatedBy(rs.getInt("created_by"));
                sale.setCreatedByName(rs.getString("full_name"));

                saleList.add(sale);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get All Sales Error");
            e.printStackTrace();
        }

        return saleList;
    }

    public Sale getSaleById(int saleId) {

        Sale sale = null;

        String sql = "SELECT s.*, u.full_name "
                + "FROM sales s "
                + "LEFT JOIN users u ON s.created_by = u.user_id "
                + "WHERE s.sale_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, saleId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                sale = new Sale();

                sale.setSaleId(rs.getInt("sale_id"));
                sale.setInvoiceNo(rs.getString("invoice_no"));
                sale.setSaleDate(rs.getString("sale_date"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setDiscount(rs.getDouble("discount"));
                sale.setNetAmount(rs.getDouble("net_amount"));
                sale.setCreatedBy(rs.getInt("created_by"));
                sale.setCreatedByName(rs.getString("full_name"));
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get Sale By ID Error");
            e.printStackTrace();
        }

        return sale;
    }

    public List<SaleItem> getSaleItemsBySaleId(int saleId) {

        List<SaleItem> itemList = new ArrayList<SaleItem>();

        String sql = "SELECT si.*, p.product_name "
                + "FROM sale_items si "
                + "LEFT JOIN products p ON si.product_id = p.product_id "
                + "WHERE si.sale_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, saleId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                SaleItem item = new SaleItem();

                item.setItemId(rs.getInt("item_id"));
                item.setSaleId(rs.getInt("sale_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setTotalPrice(rs.getDouble("total_price"));

                itemList.add(item);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get Sale Items Error");
            e.printStackTrace();
        }

        return itemList;
    }
}