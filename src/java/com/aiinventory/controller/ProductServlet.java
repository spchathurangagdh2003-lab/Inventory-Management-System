package com.aiinventory.controller;

import com.aiinventory.dao.ProductDAO;
import com.aiinventory.dao.CategoryDAO;
import com.aiinventory.model.Product;
import com.aiinventory.model.Category;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/ProductServlet")
public class ProductServlet extends HttpServlet {

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        switch (action) {

            case "add":
                showAddForm(request, response);
                break;

            case "edit":
                showEditForm(request, response);
                break;

            case "delete":
                deleteProduct(request, response);
                break;

            case "search":
                searchProducts(request, response);
                break;

            default:
                listProducts(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if (action == null) {
            action = "insert";
        }

        switch (action) {

            case "insert":
                insertProduct(request, response);
                break;

            case "update":
                updateProduct(request, response);
                break;

            default:
                response.sendRedirect("ProductServlet?action=list");
                break;
        }
    }

    private void showAddForm(HttpServletRequest request,
                             HttpServletResponse response)
            throws ServletException, IOException {

        List<Category> categoryList =
                categoryDAO.getAllCategories();

        request.setAttribute("categoryList", categoryList);

        request.getRequestDispatcher("products/add.jsp")
                .forward(request, response);
    }

    private void listProducts(HttpServletRequest request,
                              HttpServletResponse response)
            throws ServletException, IOException {

        List<Product> productList = productDAO.getAllProducts();

        request.setAttribute("productList", productList);

        request.getRequestDispatcher("products/list.jsp")
                .forward(request, response);
    }

    private void searchProducts(HttpServletRequest request,
                                HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");

        if (keyword == null) {
            keyword = "";
        }

        List<Product> productList =
                productDAO.searchProducts(keyword);

        request.setAttribute("productList", productList);
        request.setAttribute("keyword", keyword);

        request.getRequestDispatcher("products/list.jsp")
                .forward(request, response);
    }

    private void showEditForm(HttpServletRequest request,
                              HttpServletResponse response)
            throws ServletException, IOException {

        int productId = Integer.parseInt(
                request.getParameter("id")
        );

        Product product =
                productDAO.getProductById(productId);

        List<Category> categoryList =
                categoryDAO.getAllCategories();

        request.setAttribute("product", product);
        request.setAttribute("categoryList", categoryList);

        request.getRequestDispatcher("products/edit.jsp")
                .forward(request, response);
    }

    private void insertProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        Product product = new Product();

        product.setProductName(
                request.getParameter("productName")
        );

        product.setCategoryId(
                Integer.parseInt(request.getParameter("categoryId"))
        );

        product.setUnitPrice(
                Double.parseDouble(request.getParameter("unitPrice"))
        );

        product.setCostPrice(
                Double.parseDouble(request.getParameter("costPrice"))
        );

        product.setQuantity(
                Integer.parseInt(request.getParameter("quantity"))
        );

        product.setReorderLevel(
                Integer.parseInt(request.getParameter("reorderLevel"))
        );

        String expiryDate = request.getParameter("expiryDate");

        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            product.setExpiryDate(null);
        } else {
            product.setExpiryDate(expiryDate);
        }

        product.setStatus(
                request.getParameter("status")
        );

        productDAO.addProduct(product);

        response.sendRedirect("ProductServlet?action=list");
    }

    private void updateProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        Product product = new Product();

        product.setProductId(
                Integer.parseInt(request.getParameter("productId"))
        );

        product.setProductName(
                request.getParameter("productName")
        );

        product.setCategoryId(
                Integer.parseInt(request.getParameter("categoryId"))
        );

        product.setUnitPrice(
                Double.parseDouble(request.getParameter("unitPrice"))
        );

        product.setCostPrice(
                Double.parseDouble(request.getParameter("costPrice"))
        );

        product.setQuantity(
                Integer.parseInt(request.getParameter("quantity"))
        );

        product.setReorderLevel(
                Integer.parseInt(request.getParameter("reorderLevel"))
        );

        String expiryDate = request.getParameter("expiryDate");

        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            product.setExpiryDate(null);
        } else {
            product.setExpiryDate(expiryDate);
        }

        product.setStatus(
                request.getParameter("status")
        );

        productDAO.updateProduct(product);

        response.sendRedirect("ProductServlet?action=list");
    }

    private void deleteProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        int productId = Integer.parseInt(
                request.getParameter("id")
        );

        productDAO.deleteProduct(productId);

        response.sendRedirect("ProductServlet?action=list");
    }
}