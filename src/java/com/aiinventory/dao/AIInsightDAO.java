package com.aiinventory.dao;

import com.aiinventory.model.AIInsight;
import com.aiinventory.model.Alert;
import com.aiinventory.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AIInsightDAO {

    public void generateAIInsights() {
        generateAIPredictions();
        generateIntelligentAlerts();
    }

    public void generateAIPredictions() {

        String deleteSql = "DELETE FROM ai_predictions";

        String insertSql =
                "INSERT INTO ai_predictions " +
                "(product_id, prediction_type, prediction_message, predicted_value) " +
                "SELECT p.product_id, " +
                "'RESTOCK_PREDICTION', " +
                "CONCAT(p.product_name, ' may run out within ', " +
                "CASE " +
                "WHEN IFNULL(SUM(si.quantity),0) = 0 THEN 999 " +
                "ELSE ROUND(p.quantity / (IFNULL(SUM(si.quantity),0) / 30)) END, " +
                "' days. Recommended restock quantity: ', " +
                "CASE " +
                "WHEN IFNULL(SUM(si.quantity),0) >= 100 THEN p.reorder_level * 5 " +
                "WHEN IFNULL(SUM(si.quantity),0) >= 50 THEN p.reorder_level * 4 " +
                "WHEN IFNULL(SUM(si.quantity),0) >= 20 THEN p.reorder_level * 3 " +
                "ELSE p.reorder_level * 2 END, ' units.'), " +
                "CASE " +
                "WHEN IFNULL(SUM(si.quantity),0) >= 100 THEN p.reorder_level * 5 " +
                "WHEN IFNULL(SUM(si.quantity),0) >= 50 THEN p.reorder_level * 4 " +
                "WHEN IFNULL(SUM(si.quantity),0) >= 20 THEN p.reorder_level * 3 " +
                "ELSE p.reorder_level * 2 END " +
                "FROM products p " +
                "LEFT JOIN sale_items si ON p.product_id = si.product_id " +
                "GROUP BY p.product_id, p.product_name, p.quantity, p.reorder_level";

        executeUpdate(deleteSql);
        executeUpdate(insertSql);
    }

    public void generateIntelligentAlerts() {

        String lowStockSql =
                "INSERT INTO alerts(product_id, alert_type, message, status) " +
                "SELECT p.product_id, 'LOW_STOCK', " +
                "CONCAT(p.product_name, ' stock is low. Current stock: ', p.quantity), 'NEW' " +
                "FROM products p " +
                "WHERE p.quantity > 0 AND p.quantity <= p.reorder_level " +
                "AND NOT EXISTS (SELECT 1 FROM alerts a WHERE a.product_id=p.product_id " +
                "AND a.alert_type='LOW_STOCK' AND a.status='NEW')";

        String outOfStockSql =
                "INSERT INTO alerts(product_id, alert_type, message, status) " +
                "SELECT p.product_id, 'OUT_OF_STOCK', " +
                "CONCAT(p.product_name, ' is out of stock.'), 'NEW' " +
                "FROM products p " +
                "WHERE p.quantity <= 0 " +
                "AND NOT EXISTS (SELECT 1 FROM alerts a WHERE a.product_id=p.product_id " +
                "AND a.alert_type='OUT_OF_STOCK' AND a.status='NEW')";

        String overStockSql =
                "INSERT INTO alerts(product_id, alert_type, message, status) " +
                "SELECT p.product_id, 'OVER_STOCK', " +
                "CONCAT(p.product_name, ' has overstock. Current stock: ', p.quantity), 'NEW' " +
                "FROM products p " +
                "WHERE p.reorder_level > 0 AND p.quantity >= p.reorder_level * 10 " +
                "AND NOT EXISTS (SELECT 1 FROM alerts a WHERE a.product_id=p.product_id " +
                "AND a.alert_type='OVER_STOCK' AND a.status='NEW')";

        String expirySql =
                "INSERT INTO alerts(product_id, alert_type, message, status) " +
                "SELECT p.product_id, 'EXPIRING_PRODUCT', " +
                "CONCAT(p.product_name, ' will expire soon. Expiry date: ', p.expiry_date), 'NEW' " +
                "FROM products p " +
                "WHERE p.expiry_date IS NOT NULL " +
                "AND p.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                "AND NOT EXISTS (SELECT 1 FROM alerts a WHERE a.product_id=p.product_id " +
                "AND a.alert_type='EXPIRING_PRODUCT' AND a.status='NEW')";

        String salesDropSql =
                "INSERT INTO alerts(product_id, alert_type, message, status) " +
                "SELECT NULL, 'SALES_DROP', " +
                "'Sudden sales drop detected. Current week sales are lower than previous week.', 'NEW' " +
                "WHERE " +
                "(SELECT IFNULL(SUM(net_amount),0) FROM sales " +
                "WHERE YEARWEEK(sale_date,1)=YEARWEEK(CURDATE(),1)) " +
                "< " +
                "(SELECT IFNULL(SUM(net_amount),0) FROM sales " +
                "WHERE YEARWEEK(sale_date,1)=YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK),1)) " +
                "AND NOT EXISTS (SELECT 1 FROM alerts a " +
                "WHERE a.alert_type='SALES_DROP' AND a.status='NEW')";

        executeUpdate(lowStockSql);
        executeUpdate(outOfStockSql);
        executeUpdate(overStockSql);
        executeUpdate(expirySql);
        executeUpdate(salesDropSql);
    }

    public List<AIInsight> getRestockPredictions() {

        List<AIInsight> list = new ArrayList<AIInsight>();

        String sql =
                "SELECT p.product_id, p.product_name, p.quantity, p.reorder_level, " +
                "IFNULL(SUM(si.quantity),0) AS total_sold " +
                "FROM products p " +
                "LEFT JOIN sale_items si ON p.product_id = si.product_id " +
                "GROUP BY p.product_id, p.product_name, p.quantity, p.reorder_level " +
                "ORDER BY p.quantity ASC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int currentStock = rs.getInt("quantity");
                int reorderLevel = rs.getInt("reorder_level");
                int totalSold = rs.getInt("total_sold");

                if (currentStock <= reorderLevel || totalSold >= 20) {

                    int daysLeft = 999;

                    if (totalSold > 0) {
                        double avgDailySales = totalSold / 30.0;
                        daysLeft = (int) Math.ceil(currentStock / avgDailySales);
                    }

                    int recommendedQty;

                    if (totalSold >= 100) {
                        recommendedQty = reorderLevel * 5;
                    } else if (totalSold >= 50) {
                        recommendedQty = reorderLevel * 4;
                    } else if (totalSold >= 20) {
                        recommendedQty = reorderLevel * 3;
                    } else {
                        recommendedQty = reorderLevel * 2;
                    }

                    AIInsight insight = new AIInsight();

                    insight.setProductId(rs.getInt("product_id"));
                    insight.setProductName(rs.getString("product_name"));
                    insight.setCurrentStock(currentStock);
                    insight.setReorderLevel(reorderLevel);
                    insight.setTotalSold(totalSold);
                    insight.setInsightType("Smart Restock Prediction");

                    insight.setMessage(
                            rs.getString("product_name")
                                    + " may run out within "
                                    + daysLeft
                                    + " days."
                    );

                    insight.setRecommendation(
                            "Recommended restock quantity: "
                                    + recommendedQty
                                    + " units."
                    );

                    list.add(insight);
                }
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Restock Prediction Error");
            e.printStackTrace();
        }

        return list;
    }

    public List<AIInsight> getFastSlowMovingProducts() {

        List<AIInsight> list = new ArrayList<AIInsight>();

        String sql =
                "SELECT p.product_id, p.product_name, p.quantity, p.reorder_level, " +
                "IFNULL(SUM(si.quantity),0) AS total_sold " +
                "FROM products p " +
                "LEFT JOIN sale_items si ON p.product_id = si.product_id " +
                "GROUP BY p.product_id, p.product_name, p.quantity, p.reorder_level " +
                "ORDER BY total_sold DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int totalSold = rs.getInt("total_sold");

                AIInsight insight = new AIInsight();

                insight.setProductId(rs.getInt("product_id"));
                insight.setProductName(rs.getString("product_name"));
                insight.setCurrentStock(rs.getInt("quantity"));
                insight.setReorderLevel(rs.getInt("reorder_level"));
                insight.setTotalSold(totalSold);

                if (totalSold == 0) {
                    insight.setInsightType("Dead Stock");
                    insight.setMessage(rs.getString("product_name") + " has no sales records.");
                    insight.setRecommendation("Apply discount or avoid restocking.");

                } else if (totalSold >= 50) {
                    insight.setInsightType("Fast Moving Product");
                    insight.setMessage(rs.getString("product_name") + " is selling fast.");
                    insight.setRecommendation("Increase stock and monitor weekly demand.");

                } else if (totalSold <= 5) {
                    insight.setInsightType("Slow Moving Product");
                    insight.setMessage(rs.getString("product_name") + " has low sales movement.");
                    insight.setRecommendation("Use promotions or reduce future purchasing.");

                } else {
                    insight.setInsightType("Normal Product");
                    insight.setMessage(rs.getString("product_name") + " has normal sales performance.");
                    insight.setRecommendation("Maintain current stock level.");
                }

                list.add(insight);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Product Analysis Error");
            e.printStackTrace();
        }

        return list;
    }

    public List<AIInsight> getDeadStockProducts() {

        List<AIInsight> list = new ArrayList<AIInsight>();

        String sql =
                "SELECT p.product_id, p.product_name, p.quantity, p.reorder_level, " +
                "IFNULL(SUM(si.quantity),0) AS total_sold " +
                "FROM products p " +
                "LEFT JOIN sale_items si ON p.product_id = si.product_id " +
                "GROUP BY p.product_id, p.product_name, p.quantity, p.reorder_level " +
                "HAVING total_sold = 0";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                AIInsight insight = new AIInsight();

                insight.setProductId(rs.getInt("product_id"));
                insight.setProductName(rs.getString("product_name"));
                insight.setCurrentStock(rs.getInt("quantity"));
                insight.setReorderLevel(rs.getInt("reorder_level"));
                insight.setTotalSold(rs.getInt("total_sold"));
                insight.setInsightType("Dead Stock");
                insight.setMessage(rs.getString("product_name") + " has no sales records.");
                insight.setRecommendation("Apply discount or avoid restocking this product.");

                list.add(insight);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Dead Stock Error");
            e.printStackTrace();
        }

        return list;
    }

    public String getSalesTrendInsight() {

        double today = getTodaySales();
        double yesterday = getYesterdaySales();
        double currentWeek = getCurrentWeekSales();
        double previousWeek = getPreviousWeekSales();
        double currentMonth = getCurrentMonthSales();
        double previousMonth = getPreviousMonthSales();

        String message = "";

        message += getTrendText("Daily", today, yesterday) + " ";
        message += getTrendText("Weekly", currentWeek, previousWeek) + " ";
        message += getTrendText("Monthly", currentMonth, previousMonth) + " ";

        double predictedNextMonth = currentMonth;

        if (previousMonth > 0) {
            double growth = (currentMonth - previousMonth) / previousMonth;
            predictedNextMonth = currentMonth + (currentMonth * growth);
        }

        message += "Predicted next month sales: Rs. "
                + String.format("%.2f", predictedNextMonth) + ".";

        return message;
    }

    private String getTrendText(String period,
                                double current,
                                double previous) {

        if (current > previous) {
            return period + " sales are increasing.";

        } else if (current < previous) {
            return period + " sales are decreasing.";

        } else {
            return period + " sales are stable.";
        }
    }

    public double getTodaySales() {
        return getSalesBySql(
                "SELECT IFNULL(SUM(net_amount),0) AS total " +
                "FROM sales WHERE DATE(sale_date)=CURDATE()");
    }

    public double getYesterdaySales() {
        return getSalesBySql(
                "SELECT IFNULL(SUM(net_amount),0) AS total " +
                "FROM sales WHERE DATE(sale_date)=DATE_SUB(CURDATE(), INTERVAL 1 DAY)");
    }

    public double getCurrentWeekSales() {
        return getSalesBySql(
                "SELECT IFNULL(SUM(net_amount),0) AS total " +
                "FROM sales WHERE YEARWEEK(sale_date,1)=YEARWEEK(CURDATE(),1)");
    }

    public double getPreviousWeekSales() {
        return getSalesBySql(
                "SELECT IFNULL(SUM(net_amount),0) AS total " +
                "FROM sales WHERE YEARWEEK(sale_date,1)=YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK),1)");
    }

    public double getCurrentMonthSales() {
        return getSalesBySql(
                "SELECT IFNULL(SUM(net_amount),0) AS total " +
                "FROM sales WHERE MONTH(sale_date)=MONTH(CURDATE()) " +
                "AND YEAR(sale_date)=YEAR(CURDATE())");
    }

    public double getPreviousMonthSales() {
        return getSalesBySql(
                "SELECT IFNULL(SUM(net_amount),0) AS total " +
                "FROM sales WHERE MONTH(sale_date)=MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) " +
                "AND YEAR(sale_date)=YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))");
    }

    private double getSalesBySql(String sql) {

        double total = 0;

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
            System.out.println("Sales Trend SQL Error");
            e.printStackTrace();
        }

        return total;
    }

    public List<Alert> getAllAlerts() {

        List<Alert> list = new ArrayList<Alert>();

        String sql =
                "SELECT * FROM alerts " +
                "ORDER BY created_at DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Alert alert = new Alert();

                alert.setAlertId(rs.getInt("alert_id"));
                alert.setProductId(rs.getInt("product_id"));
                alert.setAlertType(rs.getString("alert_type"));
                alert.setMessage(rs.getString("message"));
                alert.setStatus(rs.getString("status"));
                alert.setCreatedAt(rs.getString("created_at"));

                list.add(alert);
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Get Alerts Error");
            e.printStackTrace();
        }

        return list;
    }

    private void executeUpdate(String sql) {

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.executeUpdate();

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("AI Auto Generate Error");
            e.printStackTrace();
        }
    }
}