package com.aiinventory.api;

import com.aiinventory.util.DBConnection;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/api/dashboard")
public class DashboardApiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        int totalProducts = 0;
        int totalStock = 0;
        int lowStockProducts = 0;
        double todaySales = 0.0;
        double monthlySales = 0.0;
        int totalAlerts = 0;
        int totalPredictions = 0;

        try {
            Connection con = DBConnection.getConnection();

            totalProducts = getIntValue(con,
                    "SELECT COUNT(*) FROM products WHERE status = 'ACTIVE'");

            totalStock = getIntValue(con,
                    "SELECT IFNULL(SUM(quantity), 0) FROM products WHERE status = 'ACTIVE'");

            lowStockProducts = getIntValue(con,
                    "SELECT COUNT(*) FROM products WHERE quantity <= reorder_level AND status = 'ACTIVE'");

            todaySales = getDoubleValue(con,
                    "SELECT IFNULL(SUM(net_amount), 0) FROM sales WHERE DATE(sale_date) = CURDATE()");

            monthlySales = getDoubleValue(con,
                    "SELECT IFNULL(SUM(net_amount), 0) FROM sales "
                    + "WHERE YEAR(sale_date) = YEAR(CURDATE()) "
                    + "AND MONTH(sale_date) = MONTH(CURDATE())");

            totalAlerts = getIntValue(con,
                    "SELECT COUNT(*) FROM alerts WHERE status = 'NEW'");

            totalPredictions = getIntValue(con,
                    "SELECT COUNT(*) FROM ai_predictions");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        String json = "{"
                + "\"totalProducts\":" + totalProducts + ","
                + "\"totalStock\":" + totalStock + ","
                + "\"lowStockProducts\":" + lowStockProducts + ","
                + "\"todaySales\":" + todaySales + ","
                + "\"monthlySales\":" + monthlySales + ","
                + "\"totalAlerts\":" + totalAlerts + ","
                + "\"totalPredictions\":" + totalPredictions
                + "}";

        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
    }

    private int getIntValue(Connection con, String sql) throws Exception {

        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt(1);
        }

        return 0;
    }

    private double getDoubleValue(Connection con, String sql) throws Exception {

        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getDouble(1);
        }

        return 0.0;
    }
}