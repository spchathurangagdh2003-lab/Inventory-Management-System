package com.aiinventory.controller;

import com.aiinventory.dao.InventoryDAO;
import com.aiinventory.model.Inventory;
import com.aiinventory.util.LogUtil;
import com.aiinventory.util.ValidationUtil;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/InventoryServlet")
public class InventoryServlet extends HttpServlet {

    private InventoryDAO inventoryDAO;

    @Override
    public void init() throws ServletException {
        inventoryDAO = new InventoryDAO();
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

            listStockMovements(request, response);

        } catch (Exception e) {

            LogUtil.error(InventoryServlet.class,
                    "Error occurred while loading stock movements", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while loading inventory details.");

            response.sendRedirect(request.getContextPath()
                    + "/DashboardServlet");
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

            addStockMovement(request, response);

        } catch (Exception e) {

            LogUtil.error(InventoryServlet.class,
                    "Error occurred while saving stock movement", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while saving stock movement.");

            response.sendRedirect(request.getContextPath()
                    + "/InventoryServlet?action=list");
        }
    }

    private void addStockMovement(HttpServletRequest request,
                                  HttpServletResponse response)
            throws IOException {

        String productCode = request.getParameter("productCode");
        String movementType = request.getParameter("movementType");
        String quantity = request.getParameter("quantity");
        String note = request.getParameter("note");

        String error = validateStockMovement(productCode, movementType, quantity);

        if (error != null) {
            request.getSession().setAttribute("error", error);

            response.sendRedirect(request.getContextPath()
                    + "/InventoryServlet?action=list");
            return;
        }

        Inventory inventory = new Inventory();

        inventory.setProductCode(productCode.trim());
        inventory.setMovementType(movementType.trim().toUpperCase());
        inventory.setQuantity(ValidationUtil.toInt(quantity));

        if (note == null) {
            inventory.setNote("");
        } else {
            inventory.setNote(note.trim());
        }

        inventoryDAO.addStockMovement(inventory);

        request.getSession().setAttribute("success",
                "Stock movement added successfully.");

        response.sendRedirect(request.getContextPath()
                + "/InventoryServlet?action=list");
    }

    private void listStockMovements(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        List<Inventory> inventoryList =
                inventoryDAO.getAllStockMovements();

        request.setAttribute("inventoryList", inventoryList);

        request.getRequestDispatcher("/inventory/stock.jsp")
                .forward(request, response);
    }

    private String validateStockMovement(String productCode,
                                         String movementType,
                                         String quantity) {

        if (ValidationUtil.isEmpty(productCode)) {
            return "Product code is required.";
        }

        if (ValidationUtil.isEmpty(movementType)) {
            return "Movement type is required.";
        }

        movementType = movementType.trim().toUpperCase();

        if (!movementType.equals("IN")
                && !movementType.equals("OUT")
                && !movementType.equals("ADJUST")) {
            return "Invalid movement type.";
        }

        if (!ValidationUtil.isPositiveInt(quantity)) {
            return "Quantity must be greater than 0.";
        }

        return null;
    }
}