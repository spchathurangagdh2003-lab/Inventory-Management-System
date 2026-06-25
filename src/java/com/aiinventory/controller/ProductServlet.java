package com.aiinventory.controller;

import com.aiinventory.dao.ProductDAO;
import com.aiinventory.dao.CategoryDAO;
import com.aiinventory.model.Product;
import com.aiinventory.model.Category;
import com.aiinventory.util.ValidationUtil;
import com.aiinventory.util.LogUtil;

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
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            String action = request.getParameter("action");

            if (action == null || action.trim().isEmpty()) {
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

                case "list":
                default:
                    listProducts(request, response);
                    break;
            }

        } catch (Exception e) {

            LogUtil.error(ProductServlet.class,
                    "Error occurred while processing product request", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while processing the product request.");

            response.sendRedirect(request.getContextPath()
                    + "/ProductServlet?action=list");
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
            String action = request.getParameter("action");

            if (action == null || action.trim().isEmpty()) {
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
                    response.sendRedirect(request.getContextPath()
                            + "/ProductServlet?action=list");
                    break;
            }

        } catch (Exception e) {

            LogUtil.error(ProductServlet.class,
                    "Error occurred while saving product details", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while saving product details.");

            response.sendRedirect(request.getContextPath()
                    + "/ProductServlet?action=list");
        }
    }

    private void showAddForm(HttpServletRequest request,
                             HttpServletResponse response)
            throws ServletException, IOException {

        List<Category> categoryList = categoryDAO.getAllCategories();

        request.setAttribute("categoryList", categoryList);

        request.getRequestDispatcher("/products/add.jsp")
                .forward(request, response);
    }

    private void listProducts(HttpServletRequest request,
                              HttpServletResponse response)
            throws ServletException, IOException {

        List<Product> productList = productDAO.getAllProducts();

        request.setAttribute("productList", productList);

        request.getRequestDispatcher("/products/list.jsp")
                .forward(request, response);
    }

    private void searchProducts(HttpServletRequest request,
                                HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");

        if (keyword == null) {
            keyword = "";
        }

        keyword = keyword.trim();

        List<Product> productList = productDAO.searchProducts(keyword);

        request.setAttribute("productList", productList);
        request.setAttribute("keyword", keyword);

        request.getRequestDispatcher("/products/list.jsp")
                .forward(request, response);
    }

    private void showEditForm(HttpServletRequest request,
                              HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(id)) {

            request.getSession().setAttribute("error",
                    "Invalid product selected.");

            response.sendRedirect(request.getContextPath()
                    + "/ProductServlet?action=list");
            return;
        }

        int productId = ValidationUtil.toInt(id);

        Product product = productDAO.getProductById(productId);

        if (product == null) {

            request.getSession().setAttribute("error",
                    "Product not found.");

            response.sendRedirect(request.getContextPath()
                    + "/ProductServlet?action=list");
            return;
        }

        List<Category> categoryList = categoryDAO.getAllCategories();

        request.setAttribute("product", product);
        request.setAttribute("categoryList", categoryList);

        request.getRequestDispatcher("/products/edit.jsp")
                .forward(request, response);
    }

    private void insertProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws ServletException, IOException {

        String error = validateProductForm(request, false);

        if (error != null) {

            request.setAttribute("error", error);

            List<Category> categoryList = categoryDAO.getAllCategories();
            request.setAttribute("categoryList", categoryList);

            request.getRequestDispatcher("/products/add.jsp")
                    .forward(request, response);
            return;
        }

        Product product = buildProductFromRequest(request, false);

        boolean result = productDAO.addProduct(product);

        if (result) {
            request.getSession().setAttribute("success",
                    "Product added successfully.");
        } else {
            request.getSession().setAttribute("error",
                    "Unable to add product. Please try again.");
        }

        response.sendRedirect(request.getContextPath()
                + "/ProductServlet?action=list");
    }

    private void updateProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws ServletException, IOException {

        String error = validateProductForm(request, true);

        if (error != null) {

            request.setAttribute("error", error);

            List<Category> categoryList = categoryDAO.getAllCategories();
            request.setAttribute("categoryList", categoryList);

            Product product = buildProductForInvalidEdit(request);
            request.setAttribute("product", product);

            request.getRequestDispatcher("/products/edit.jsp")
                    .forward(request, response);
            return;
        }

        Product product = buildProductFromRequest(request, true);

        boolean result = productDAO.updateProduct(product);

        if (result) {
            request.getSession().setAttribute("success",
                    "Product updated successfully.");
        } else {
            request.getSession().setAttribute("error",
                    "Unable to update product. Please try again.");
        }

        response.sendRedirect(request.getContextPath()
                + "/ProductServlet?action=list");
    }

    private void deleteProduct(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(id)) {

            request.getSession().setAttribute("error",
                    "Invalid product selected.");

            response.sendRedirect(request.getContextPath()
                    + "/ProductServlet?action=list");
            return;
        }

        int productId = ValidationUtil.toInt(id);

        boolean result = productDAO.deleteProduct(productId);

        if (result) {
            request.getSession().setAttribute("success",
                    "Product deleted successfully.");
        } else {
            request.getSession().setAttribute("error",
                    "Unable to delete product. Please try again.");
        }

        response.sendRedirect(request.getContextPath()
                + "/ProductServlet?action=list");
    }

    private String validateProductForm(HttpServletRequest request,
                                       boolean isUpdate) {

        String productId = request.getParameter("productId");
        String productName = request.getParameter("productName");
        String categoryId = request.getParameter("categoryId");
        String unitPrice = request.getParameter("unitPrice");
        String costPrice = request.getParameter("costPrice");
        String quantity = request.getParameter("quantity");
        String reorderLevel = request.getParameter("reorderLevel");
        String status = request.getParameter("status");

        if (isUpdate && !ValidationUtil.isPositiveInt(productId)) {
            return "Invalid product ID.";
        }

        if (ValidationUtil.isEmpty(productName)) {
            return "Product name is required.";
        }

        if (productName.trim().length() < 2) {
            return "Product name must contain at least 2 characters.";
        }

        if (productName.trim().length() > 100) {
            return "Product name cannot exceed 100 characters.";
        }

        if (!ValidationUtil.isPositiveInt(categoryId)) {
            return "Please select a valid category.";
        }

        if (!ValidationUtil.isPositiveDouble(unitPrice)) {
            return "Unit price must be greater than 0.";
        }

        if (!ValidationUtil.isNonNegativeDouble(costPrice)) {
            return "Cost price cannot be negative.";
        }

        if (!ValidationUtil.isNonNegativeInt(quantity)) {
            return "Quantity cannot be negative.";
        }

        if (!ValidationUtil.isNonNegativeInt(reorderLevel)) {
            return "Reorder level cannot be negative.";
        }

        if (!ValidationUtil.isValidStatus(status)) {
            return "Please select a valid product status.";
        }

        return null;
    }

    private Product buildProductFromRequest(HttpServletRequest request,
                                            boolean isUpdate) {

        Product product = new Product();

        if (isUpdate) {
            product.setProductId(
                    ValidationUtil.toInt(request.getParameter("productId"))
            );
        }

        product.setProductName(
                request.getParameter("productName").trim()
        );

        product.setCategoryId(
                ValidationUtil.toInt(request.getParameter("categoryId"))
        );

        product.setUnitPrice(
                ValidationUtil.toDouble(request.getParameter("unitPrice"))
        );

        product.setCostPrice(
                ValidationUtil.toDouble(request.getParameter("costPrice"))
        );

        product.setQuantity(
                ValidationUtil.toInt(request.getParameter("quantity"))
        );

        product.setReorderLevel(
                ValidationUtil.toInt(request.getParameter("reorderLevel"))
        );

        String expiryDate = request.getParameter("expiryDate");

        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            product.setExpiryDate(null);
        } else {
            product.setExpiryDate(expiryDate.trim());
        }

        product.setStatus(
                request.getParameter("status").trim().toUpperCase()
        );

        return product;
    }

    private Product buildProductForInvalidEdit(HttpServletRequest request) {

        Product product = new Product();

        String productId = request.getParameter("productId");
        String productName = request.getParameter("productName");
        String categoryId = request.getParameter("categoryId");
        String unitPrice = request.getParameter("unitPrice");
        String costPrice = request.getParameter("costPrice");
        String quantity = request.getParameter("quantity");
        String reorderLevel = request.getParameter("reorderLevel");
        String expiryDate = request.getParameter("expiryDate");
        String status = request.getParameter("status");

        if (ValidationUtil.isPositiveInt(productId)) {
            product.setProductId(ValidationUtil.toInt(productId));
        }

        product.setProductName(productName);

        if (ValidationUtil.isPositiveInt(categoryId)) {
            product.setCategoryId(ValidationUtil.toInt(categoryId));
        }

        if (ValidationUtil.isNonNegativeDouble(unitPrice)) {
            product.setUnitPrice(ValidationUtil.toDouble(unitPrice));
        }

        if (ValidationUtil.isNonNegativeDouble(costPrice)) {
            product.setCostPrice(ValidationUtil.toDouble(costPrice));
        }

        if (ValidationUtil.isNonNegativeInt(quantity)) {
            product.setQuantity(ValidationUtil.toInt(quantity));
        }

        if (ValidationUtil.isNonNegativeInt(reorderLevel)) {
            product.setReorderLevel(ValidationUtil.toInt(reorderLevel));
        }

        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            product.setExpiryDate(null);
        } else {
            product.setExpiryDate(expiryDate.trim());
        }

        if (status == null || status.trim().isEmpty()) {
            product.setStatus("ACTIVE");
        } else {
            product.setStatus(status.trim().toUpperCase());
        }

        return product;
    }
}