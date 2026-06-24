package com.aiinventory.controller;

import com.aiinventory.dao.SaleDAO;
import com.aiinventory.dao.AIInsightDAO;
import com.aiinventory.model.Sale;
import com.aiinventory.model.SaleItem;
import com.aiinventory.model.User;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SaleServlet")
public class SaleServlet extends HttpServlet {

    private SaleDAO saleDAO;
    private AIInsightDAO aiInsightDAO;

    @Override
    public void init() throws ServletException {
        saleDAO = new SaleDAO();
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

        String action = request.getParameter("action");

        if (action == null || action.trim().isEmpty()) {
            action = "list";
        }

        switch (action) {
            case "invoice":
                showInvoice(request, response);
                break;

            case "new":
            case "list":
            default:
                listSales(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        createSale(request, response, session);
    }

    private void createSale(HttpServletRequest request,
                            HttpServletResponse response,
                            HttpSession session)
            throws IOException {

        User user = (User) session.getAttribute("loggedUser");

        String invoiceNo = request.getParameter("invoiceNo");

        if (invoiceNo == null || invoiceNo.trim().isEmpty()) {
            invoiceNo = saleDAO.generateInvoiceNo();
        }

        String[] productIds = request.getParameterValues("productId");
        String[] quantities = request.getParameterValues("quantity");
        String[] unitPrices = request.getParameterValues("unitPrice");

        if (productIds == null || quantities == null || unitPrices == null) {
            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        String discountValue = request.getParameter("discount");
        double discount = 0;

        try {
            if (discountValue != null && !discountValue.trim().isEmpty()) {
                discount = Double.parseDouble(discountValue);
            }
        } catch (Exception e) {
            discount = 0;
        }

        List<SaleItem> itemList = new ArrayList<SaleItem>();
        double totalAmount = 0;

        for (int i = 0; i < productIds.length; i++) {

            if (productIds[i] == null || productIds[i].trim().isEmpty()) {
                continue;
            }

            try {
                int productId = Integer.parseInt(productIds[i]);
                int quantity = Integer.parseInt(quantities[i]);
                double unitPrice = Double.parseDouble(unitPrices[i]);

                if (productId <= 0 || quantity <= 0 || unitPrice < 0) {
                    continue;
                }

                double totalPrice = quantity * unitPrice;

                SaleItem item = new SaleItem();
                item.setProductId(productId);
                item.setQuantity(quantity);
                item.setUnitPrice(unitPrice);
                item.setTotalPrice(totalPrice);

                itemList.add(item);
                totalAmount += totalPrice;

            } catch (Exception e) {
                System.out.println("Invalid sale item skipped");
                e.printStackTrace();
            }
        }

        if (itemList.isEmpty()) {
            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        double netAmount = totalAmount - discount;

        if (netAmount < 0) {
            netAmount = 0;
        }

        Sale sale = new Sale();
        sale.setInvoiceNo(invoiceNo);
        sale.setTotalAmount(totalAmount);
        sale.setDiscount(discount);
        sale.setNetAmount(netAmount);
        sale.setCreatedBy(user.getUserId());

        int saleId = saleDAO.createSale(sale, itemList);

        if (saleId > 0) {

            aiInsightDAO.generateAIInsights();

            System.out.println("Sale saved successfully. Sale ID: " + saleId);
            System.out.println("AI predictions and alerts generated.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=invoice&id=" + saleId);

        } else {

            System.out.println("Sale not saved. AI predictions not generated.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
        }
    }

    private void listSales(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        List<Sale> saleList = saleDAO.getAllSales();

        String invoiceNo = saleDAO.generateInvoiceNo();

        request.setAttribute("saleList", saleList);
        request.setAttribute("invoiceNo", invoiceNo);

        request.getRequestDispatcher("/sales/new-sale.jsp")
                .forward(request, response);
    }

    private void showInvoice(HttpServletRequest request,
                             HttpServletResponse response)
            throws ServletException, IOException {

        int saleId = Integer.parseInt(request.getParameter("id"));

        Sale sale = saleDAO.getSaleById(saleId);
        List<SaleItem> itemList =
                saleDAO.getSaleItemsBySaleId(saleId);

        request.setAttribute("sale", sale);
        request.setAttribute("itemList", itemList);

        request.getRequestDispatcher("/sales/invoice.jsp")
                .forward(request, response);
    }
}