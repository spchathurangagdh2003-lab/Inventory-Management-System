package com.aiinventory.controller;

import com.aiinventory.dao.InventoryDAO;
import com.aiinventory.model.Inventory;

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

        listStockMovements(request, response);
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

        addStockMovement(request, response);
    }

    private void addStockMovement(HttpServletRequest request,
                                  HttpServletResponse response)
            throws IOException {

        Inventory inventory = new Inventory();

        inventory.setProductCode(request.getParameter("productCode"));
        inventory.setMovementType(request.getParameter("movementType"));
        inventory.setQuantity(Integer.parseInt(request.getParameter("quantity")));
        inventory.setNote(request.getParameter("note"));

        inventoryDAO.addStockMovement(inventory);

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
}