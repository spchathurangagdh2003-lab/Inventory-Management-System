package com.aiinventory.controller;

import com.aiinventory.dao.ReportDAO;
import com.aiinventory.dao.AIInsightDAO;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/DashboardServlet")
public class DashboardServlet extends HttpServlet {

    private ReportDAO reportDAO;
    private AIInsightDAO aiInsightDAO;

    @Override
    public void init() throws ServletException {
        reportDAO = new ReportDAO();
        aiInsightDAO = new AIInsightDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // Generate AI predictions and alerts before loading dashboard charts
        aiInsightDAO.generateAIInsights();

        int totalProducts = reportDAO.getTotalProducts();
        int totalStock = reportDAO.getTotalStock();
        int lowStockProducts = reportDAO.getLowStockProducts();
        double todaySales = reportDAO.getTodaySales();
        double monthlySales = reportDAO.getMonthlySales();
        double totalProfit = reportDAO.getTotalProfit();
        int totalSalesCount = reportDAO.getTotalSalesCount();
        int aiAlerts = reportDAO.getAIAlertsCount();

        String monthlySalesLabels = reportDAO.getMonthlySalesLabels();
        String monthlySalesData = reportDAO.getMonthlySalesData();

        String topProductLabels = reportDAO.getTopProductLabels();
        String topProductData = reportDAO.getTopProductData();

        String revenueLabels = reportDAO.getRevenueLabels();
        String revenueData = reportDAO.getRevenueData();

        String aiPredictionLabels = reportDAO.getAIPredictionLabels();
        String aiPredictionData = reportDAO.getAIPredictionData();

        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("totalStock", totalStock);
        request.setAttribute("lowStockProducts", lowStockProducts);
        request.setAttribute("todaySales", todaySales);
        request.setAttribute("monthlySales", monthlySales);
        request.setAttribute("totalProfit", totalProfit);
        request.setAttribute("totalSalesCount", totalSalesCount);
        request.setAttribute("aiAlerts", aiAlerts);

        request.setAttribute("monthlySalesLabels", monthlySalesLabels);
        request.setAttribute("monthlySalesData", monthlySalesData);

        request.setAttribute("topProductLabels", topProductLabels);
        request.setAttribute("topProductData", topProductData);

        request.setAttribute("revenueLabels", revenueLabels);
        request.setAttribute("revenueData", revenueData);

        request.setAttribute("aiPredictionLabels", aiPredictionLabels);
        request.setAttribute("aiPredictionData", aiPredictionData);

        request.getRequestDispatcher("dashboard.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        doGet(request, response);
    }
}