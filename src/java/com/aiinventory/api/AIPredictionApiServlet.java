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

@WebServlet("/api/ai-predictions")
public class AIPredictionApiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder json = new StringBuilder();

        json.append("[");

        String sql = "SELECT ap.prediction_id, p.product_name, "
                + "ap.prediction_type, ap.prediction_message, "
                + "ap.predicted_value, ap.created_at "
                + "FROM ai_predictions ap "
                + "INNER JOIN products p ON ap.product_id = p.product_id "
                + "ORDER BY ap.created_at DESC "
                + "LIMIT 20";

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
                json.append("\"predictionId\":").append(rs.getInt("prediction_id")).append(",");
                json.append("\"productName\":").append(JsonUtil.quote(rs.getString("product_name"))).append(",");
                json.append("\"predictionType\":").append(JsonUtil.quote(rs.getString("prediction_type"))).append(",");
                json.append("\"predictionMessage\":").append(JsonUtil.quote(rs.getString("prediction_message"))).append(",");
                json.append("\"predictedValue\":").append(rs.getDouble("predicted_value")).append(",");
                json.append("\"createdAt\":").append(JsonUtil.quote(String.valueOf(rs.getTimestamp("created_at"))));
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