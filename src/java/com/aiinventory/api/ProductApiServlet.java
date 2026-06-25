package com.aiinventory.api;

import com.aiinventory.util.DBConnection;
import com.aiinventory.util.JsonUtil;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/api/products")
public class ProductApiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder json = new StringBuilder();

        json.append("[");

        String sql = "SELECT p.product_id, p.product_code, p.product_name, "
                + "c.category_name, p.unit_price, p.cost_price, "
                + "p.quantity, p.reorder_level, p.expiry_date, p.status "
                + "FROM products p "
                + "LEFT JOIN categories c ON p.category_id = c.category_id "
                + "ORDER BY p.product_id DESC";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean first = true;

            while (rs.next()) {

                if (!first) {
                    json.append(",");
                }

                json.append("{");
                json.append("\"productId\":").append(rs.getInt("product_id")).append(",");
                json.append("\"productCode\":").append(JsonUtil.quote(rs.getString("product_code"))).append(",");
                json.append("\"productName\":").append(JsonUtil.quote(rs.getString("product_name"))).append(",");
                json.append("\"categoryName\":").append(JsonUtil.quote(rs.getString("category_name"))).append(",");
                json.append("\"unitPrice\":").append(rs.getDouble("unit_price")).append(",");
                json.append("\"costPrice\":").append(rs.getDouble("cost_price")).append(",");
                json.append("\"quantity\":").append(rs.getInt("quantity")).append(",");
                json.append("\"reorderLevel\":").append(rs.getInt("reorder_level")).append(",");
                json.append("\"expiryDate\":").append(JsonUtil.quote(String.valueOf(rs.getDate("expiry_date")))).append(",");
                json.append("\"status\":").append(JsonUtil.quote(rs.getString("status")));
                json.append("}");

                first = false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        json.append("]");

        PrintWriter out = response.getWriter();
        out.print(json.toString());
        out.flush();
    }
}