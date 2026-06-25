package com.aiinventory.controller;

import com.aiinventory.dao.ReportDAO;
import com.aiinventory.util.LogUtil;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/ReportServlet")
public class ReportServlet extends HttpServlet {

    private ReportDAO reportDAO;

    @Override
    public void init() throws ServletException {
        reportDAO = new ReportDAO();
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

            int totalProducts = reportDAO.getTotalProducts();
            int lowStockProducts = reportDAO.getLowStockProducts();
            double todaySales = reportDAO.getTodaySales();
            double monthlySales = reportDAO.getMonthlySales();
            double totalProfit = reportDAO.getTotalProfit();
            int totalSalesCount = reportDAO.getTotalSalesCount();

            request.setAttribute("totalProducts", totalProducts);
            request.setAttribute("lowStockProducts", lowStockProducts);
            request.setAttribute("todaySales", todaySales);
            request.setAttribute("monthlySales", monthlySales);
            request.setAttribute("totalProfit", totalProfit);
            request.setAttribute("totalSalesCount", totalSalesCount);

            request.getRequestDispatcher("/reports/reports.jsp")
                    .forward(request, response);

        } catch (Exception e) {

            LogUtil.error(ReportServlet.class,
                    "Error occurred while loading report data", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while loading reports. Please try again.");

            response.sendRedirect(request.getContextPath()
                    + "/DashboardServlet");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        doGet(request, response);
    }
}