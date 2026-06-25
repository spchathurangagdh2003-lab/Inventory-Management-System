package com.aiinventory.dao;

import com.aiinventory.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.aiinventory.util.LogUtil;

public class ReportDAO {

    public void generateLowStockAlerts() {

        String sql = "INSERT INTO alerts(product_id, alert_type, message, status) "
                + "SELECT p.product_id, 'LOW_STOCK', "
                + "CONCAT(p.product_name, ' stock is low. Current stock: ', p.quantity), "
                + "'NEW' "
                + "FROM products p "
                + "WHERE p.quantity <= p.reorder_level "
                + "AND NOT EXISTS ( "
                + "SELECT 1 FROM alerts a "
                + "WHERE a.product_id = p.product_id "
                + "AND a.alert_type = 'LOW_STOCK' "
                + "AND a.status = 'NEW')";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.executeUpdate();

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Generate Low Stock Alerts Error");
            e.printStackTrace();
        }
    }

    public int getAIAlertsCount() {
        int count = 0;

        String sql = "SELECT COUNT(*) AS total FROM alerts WHERE status = 'NEW'";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Alerts Count Error");
            e.printStackTrace();
        }

        return count;
    }

    public int getTotalProducts() {
        int count = 0;
        String sql = "SELECT COUNT(*) AS total FROM products";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Total Products Report Error");
            e.printStackTrace();
        }

        return count;
    }

    public int getTotalStock() {
        int total = 0;
        String sql = "SELECT IFNULL(SUM(quantity),0) AS total FROM products";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                total = rs.getInt("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Total Stock Report Error");
            e.printStackTrace();
        }

        return total;
    }

    public int getLowStockProducts() {
        int count = 0;
        String sql = "SELECT COUNT(*) AS total FROM products WHERE quantity <= reorder_level";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Low Stock Report Error");
            e.printStackTrace();
        }

        return count;
    }

    public double getTodaySales() {
        double total = 0;
        String sql = "SELECT IFNULL(SUM(net_amount),0) AS total FROM sales WHERE DATE(sale_date) = CURDATE()";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                total = rs.getDouble("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Today Sales Report Error");
            e.printStackTrace();
        }

        return total;
    }

    public double getMonthlySales() {
        double total = 0;
        String sql = "SELECT IFNULL(SUM(net_amount),0) AS total FROM sales "
                + "WHERE MONTH(sale_date) = MONTH(CURDATE()) "
                + "AND YEAR(sale_date) = YEAR(CURDATE())";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                total = rs.getDouble("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Monthly Sales Report Error");
            e.printStackTrace();
        }

        return total;
    }

    public double getTotalProfit() {
        double profit = 0;
        String sql = "SELECT IFNULL(SUM((si.unit_price - p.cost_price) * si.quantity),0) AS profit "
                + "FROM sale_items si "
                + "INNER JOIN products p ON si.product_id = p.product_id";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                profit = rs.getDouble("profit");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Profit Report Error");
            e.printStackTrace();
        }

        return profit;
    }

    public int getTotalSalesCount() {
        int count = 0;
        String sql = "SELECT COUNT(*) AS total FROM sales";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("total");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Total Sales Count Error");
            e.printStackTrace();
        }

        return count;
    }

    public String getMonthlySalesLabels() {
        return "'Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'";
    }

    public String getMonthlySalesData() {
        double[] sales = new double[12];

        String sql = "SELECT MONTH(sale_date) AS month_no, IFNULL(SUM(net_amount),0) AS total "
                + "FROM sales WHERE YEAR(sale_date) = YEAR(CURDATE()) "
                + "GROUP BY MONTH(sale_date)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int month = rs.getInt("month_no");
                if (month >= 1 && month <= 12) {
                    sales[month - 1] = rs.getDouble("total");
                }
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Monthly Sales Chart Error");
            e.printStackTrace();
        }

        return joinDoubleArray(sales);
    }

    public String getTopProductLabels() {
        String labels = "";

        String sql = "SELECT p.product_name "
                + "FROM sale_items si "
                + "INNER JOIN products p ON si.product_id = p.product_id "
                + "GROUP BY p.product_name "
                + "ORDER BY SUM(si.quantity) DESC LIMIT 5";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                labels += "'" + escapeJs(rs.getString("product_name")) + "',";
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Top Product Labels Error");
            e.printStackTrace();
        }

        return removeLastComma(labels, "'No Sales'");
    }

    public String getTopProductData() {
        String data = "";

        String sql = "SELECT IFNULL(SUM(si.quantity),0) AS total "
                + "FROM sale_items si "
                + "INNER JOIN products p ON si.product_id = p.product_id "
                + "GROUP BY p.product_name "
                + "ORDER BY total DESC LIMIT 5";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                data += rs.getInt("total") + ",";
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Top Product Data Error");
            e.printStackTrace();
        }

        return removeLastComma(data, "0");
    }

    public String getRevenueLabels() {
        String labels = "";

        String sql = "SELECT p.product_name "
                + "FROM sale_items si "
                + "INNER JOIN products p ON si.product_id = p.product_id "
                + "GROUP BY p.product_name "
                + "ORDER BY SUM(si.total_price) DESC LIMIT 5";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                labels += "'" + escapeJs(rs.getString("product_name")) + "',";
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Revenue Labels Error");
            e.printStackTrace();
        }

        return removeLastComma(labels, "'No Revenue'");
    }

    public String getRevenueData() {
        String data = "";

        String sql = "SELECT IFNULL(SUM(si.total_price),0) AS revenue "
                + "FROM sale_items si "
                + "INNER JOIN products p ON si.product_id = p.product_id "
                + "GROUP BY p.product_name "
                + "ORDER BY revenue DESC LIMIT 5";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                data += rs.getDouble("revenue") + ",";
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Revenue Data Error");
            e.printStackTrace();
        }

        return removeLastComma(data, "0");
    }

    public String getAIPredictionLabels() {
        String labels = "";

        String sql = "SELECT p.product_name "
                + "FROM ai_predictions ai "
                + "INNER JOIN products p ON ai.product_id = p.product_id "
                + "ORDER BY ai.prediction_id DESC LIMIT 5";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                labels += "'" + escapeJs(rs.getString("product_name")) + "',";
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Prediction Labels Error");
            e.printStackTrace();
        }

        return removeLastComma(labels, "'No Prediction'");
    }

    public String getAIPredictionData() {
        String data = "";

        String sql = "SELECT predicted_value "
                + "FROM ai_predictions "
                + "ORDER BY prediction_id DESC LIMIT 5";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                data += rs.getDouble("predicted_value") + ",";
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Prediction Data Error");
            e.printStackTrace();
        }

        return removeLastComma(data, "0");
    }

    private String joinDoubleArray(double[] arr) {
        String data = "";

        for (int i = 0; i < arr.length; i++) {
            data += arr[i];

            if (i < arr.length - 1) {
                data += ",";
            }
        }

        return data;
    }

    private String removeLastComma(String value, String defaultValue) {
        if (value == null || value.length() == 0) {
            return defaultValue;
        }

        if (value.endsWith(",")) {
            value = value.substring(0, value.length() - 1);
        }

        return value;
    }

    private String escapeJs(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\").replace("'", "\\'");
    }
}