package com.aiinventory.controller;

import com.aiinventory.dao.SaleDAO;
import com.aiinventory.dao.AIInsightDAO;
import com.aiinventory.model.Sale;
import com.aiinventory.model.SaleItem;
import com.aiinventory.model.User;
import com.aiinventory.util.LogUtil;
import com.aiinventory.util.ValidationUtil;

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

        try {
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

        } catch (Exception e) {

            LogUtil.error(SaleServlet.class,
                    "Error occurred while processing sale request", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while processing sale details.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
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

        try {

            createSale(request, response, session);

        } catch (Exception e) {

            LogUtil.error(SaleServlet.class,
                    "Error occurred while creating sale", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while saving the sale.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
        }
    }

    private void createSale(HttpServletRequest request,
                            HttpServletResponse response,
                            HttpSession session)
            throws IOException {

        User user = (User) session.getAttribute("loggedUser");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String invoiceNo = request.getParameter("invoiceNo");

        if (invoiceNo == null || invoiceNo.trim().isEmpty()) {
            invoiceNo = saleDAO.generateInvoiceNo();
        }

        String[] productIds = request.getParameterValues("productId");
        String[] quantities = request.getParameterValues("quantity");
        String[] unitPrices = request.getParameterValues("unitPrice");

        if (productIds == null || quantities == null || unitPrices == null) {

            session.setAttribute("error",
                    "Please add at least one product to complete the sale.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        double discount = 0.0;
        String discountValue = request.getParameter("discount");

        if (discountValue != null && !discountValue.trim().isEmpty()) {

            if (ValidationUtil.isNonNegativeDouble(discountValue)) {
                discount = ValidationUtil.toDouble(discountValue);
            } else {
                session.setAttribute("error",
                        "Discount cannot be negative.");

                response.sendRedirect(request.getContextPath()
                        + "/SaleServlet?action=list");
                return;
            }
        }

        List<SaleItem> itemList = new ArrayList<SaleItem>();
        double totalAmount = 0.0;

        for (int i = 0; i < productIds.length; i++) {

            String productIdValue = productIds[i];
            String quantityValue = quantities[i];
            String unitPriceValue = unitPrices[i];

            if (ValidationUtil.isEmpty(productIdValue)) {
                continue;
            }

            if (!ValidationUtil.isPositiveInt(productIdValue)
                    || !ValidationUtil.isPositiveInt(quantityValue)
                    || !ValidationUtil.isNonNegativeDouble(unitPriceValue)) {

                LogUtil.warning(SaleServlet.class,
                        "Invalid sale item skipped while creating sale.");
                continue;
            }

            int productId = ValidationUtil.toInt(productIdValue);
            int quantity = ValidationUtil.toInt(quantityValue);
            double unitPrice = ValidationUtil.toDouble(unitPriceValue);

            double totalPrice = quantity * unitPrice;

            SaleItem item = new SaleItem();
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setUnitPrice(unitPrice);
            item.setTotalPrice(totalPrice);

            itemList.add(item);
            totalAmount += totalPrice;
        }

        if (itemList.isEmpty()) {

            session.setAttribute("error",
                    "No valid sale items found. Please add valid product details.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        if (discount > totalAmount) {

            session.setAttribute("error",
                    "Discount cannot be greater than total amount.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        double netAmount = totalAmount - discount;

        Sale sale = new Sale();
        sale.setInvoiceNo(invoiceNo.trim());
        sale.setTotalAmount(totalAmount);
        sale.setDiscount(discount);
        sale.setNetAmount(netAmount);
        sale.setCreatedBy(user.getUserId());

        int saleId = saleDAO.createSale(sale, itemList);

        if (saleId > 0) {

            aiInsightDAO.generateAIInsights();

            LogUtil.info(SaleServlet.class,
                    "Sale saved successfully. Sale ID: " + saleId);

            session.setAttribute("success",
                    "Sale completed successfully.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=invoice&id=" + saleId);

        } else {

            LogUtil.warning(SaleServlet.class,
                    "Sale was not saved. SaleDAO returned invalid sale ID.");

            session.setAttribute("error",
                    "Sale could not be saved. Please try again.");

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

        String id = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(id)) {

            request.getSession().setAttribute("error",
                    "Invalid invoice selected.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        int saleId = ValidationUtil.toInt(id);

        Sale sale = saleDAO.getSaleById(saleId);

        if (sale == null) {

            request.getSession().setAttribute("error",
                    "Invoice not found.");

            response.sendRedirect(request.getContextPath()
                    + "/SaleServlet?action=list");
            return;
        }

        List<SaleItem> itemList =
                saleDAO.getSaleItemsBySaleId(saleId);

        request.setAttribute("sale", sale);
        request.setAttribute("itemList", itemList);

        request.getRequestDispatcher("/sales/invoice.jsp")
                .forward(request, response);
    }
}