package com.aiinventory.controller;

import com.aiinventory.dao.AIInsightDAO;
import com.aiinventory.util.LogUtil;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AIInsightServlet")
public class AIInsightServlet extends HttpServlet {

    private AIInsightDAO aiInsightDAO;

    @Override
    public void init() throws ServletException {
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

        try {

            aiInsightDAO.generateAIInsights();

            String action = request.getParameter("action");

            if (action == null || action.trim().isEmpty()) {
                action = "dashboard";
            }

            switch (action) {

                case "dashboard":
                    showDashboardPage(request, response);
                    break;

                case "restock":
                    showRestockPage(request, response);
                    break;

                case "productAnalysis":
                    showProductAnalysisPage(request, response);
                    break;

                case "salesTrend":
                    showSalesTrendPage(request, response);
                    break;

                case "alerts":
                    showAlertsPage(request, response);
                    break;

                case "deadStock":
                    showDeadStockPage(request, response);
                    break;

                case "prediction":
                    showRestockPage(request, response);
                    break;

                case "analytics":
                    showProductAnalysisPage(request, response);
                    break;

                default:
                    showDashboardPage(request, response);
                    break;
            }

        } catch (Exception e) {

            LogUtil.error(AIInsightServlet.class,
                    "Error occurred while processing AI insight request", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while loading AI insights. Please try again.");

            response.sendRedirect(request.getContextPath()
                    + "/DashboardServlet");
        }
    }

    private void showDashboardPage(HttpServletRequest request,
                                   HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("restockList",
                aiInsightDAO.getRestockPredictions());

        request.setAttribute("productAnalysisList",
                aiInsightDAO.getFastSlowMovingProducts());

        request.setAttribute("deadStockList",
                aiInsightDAO.getDeadStockProducts());

        request.setAttribute("salesTrend",
                aiInsightDAO.getSalesTrendInsight());

        request.setAttribute("previousMonthSales",
                aiInsightDAO.getPreviousMonthSales());

        request.setAttribute("currentMonthSales",
                aiInsightDAO.getCurrentMonthSales());

        request.setAttribute("alertList",
                aiInsightDAO.getAllAlerts());

        request.getRequestDispatcher("/ai/dashboard.jsp")
                .forward(request, response);
    }

    private void showRestockPage(HttpServletRequest request,
                                 HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("restockList",
                aiInsightDAO.getRestockPredictions());

        request.getRequestDispatcher("/ai/restock.jsp")
                .forward(request, response);
    }

    private void showProductAnalysisPage(HttpServletRequest request,
                                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("productAnalysisList",
                aiInsightDAO.getFastSlowMovingProducts());

        request.setAttribute("deadStockList",
                aiInsightDAO.getDeadStockProducts());

        request.setAttribute("salesTrend",
                aiInsightDAO.getSalesTrendInsight());

        request.setAttribute("previousMonthSales",
                aiInsightDAO.getPreviousMonthSales());

        request.setAttribute("currentMonthSales",
                aiInsightDAO.getCurrentMonthSales());

        request.setAttribute("alertList",
                aiInsightDAO.getAllAlerts());

        request.getRequestDispatcher("/ai/analytics.jsp")
                .forward(request, response);
    }

    private void showSalesTrendPage(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("salesTrend",
                aiInsightDAO.getSalesTrendInsight());

        request.setAttribute("previousMonthSales",
                aiInsightDAO.getPreviousMonthSales());

        request.setAttribute("currentMonthSales",
                aiInsightDAO.getCurrentMonthSales());

        request.getRequestDispatcher("/ai/sales-trend.jsp")
                .forward(request, response);
    }

    private void showAlertsPage(HttpServletRequest request,
                                HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("alertList",
                aiInsightDAO.getAllAlerts());

        request.getRequestDispatcher("/ai/alerts.jsp")
                .forward(request, response);
    }

    private void showDeadStockPage(HttpServletRequest request,
                                   HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("deadStockList",
                aiInsightDAO.getDeadStockProducts());

        request.getRequestDispatcher("/ai/dead-stock.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        doGet(request, response);
    }
}