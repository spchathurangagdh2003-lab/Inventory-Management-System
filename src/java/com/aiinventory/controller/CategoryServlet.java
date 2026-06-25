package com.aiinventory.controller;

import com.aiinventory.dao.CategoryDAO;
import com.aiinventory.model.Category;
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

@WebServlet("/CategoryServlet")
public class CategoryServlet extends HttpServlet {

    private CategoryDAO categoryDAO;

    @Override
    public void init() throws ServletException {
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
                    deleteCategory(request, response);
                    break;

                case "list":
                default:
                    listCategories(request, response);
                    break;
            }

        } catch (Exception e) {

            LogUtil.error(CategoryServlet.class,
                    "Error occurred while processing category request", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while processing category request.");

            response.sendRedirect(request.getContextPath()
                    + "/CategoryServlet?action=list");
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
                    insertCategory(request, response);
                    break;

                case "update":
                    updateCategory(request, response);
                    break;

                default:
                    response.sendRedirect(request.getContextPath()
                            + "/CategoryServlet?action=list");
                    break;
            }

        } catch (Exception e) {

            LogUtil.error(CategoryServlet.class,
                    "Error occurred while saving category details", e);

            request.getSession().setAttribute("error",
                    "Something went wrong while saving category details.");

            response.sendRedirect(request.getContextPath()
                    + "/CategoryServlet?action=list");
        }
    }

    private void listCategories(HttpServletRequest request,
                                HttpServletResponse response)
            throws Exception {

        List<Category> categoryList = categoryDAO.getAllCategories();

        request.setAttribute("categoryList", categoryList);

        request.getRequestDispatcher("/categories/list.jsp")
                .forward(request, response);
    }

    private void showAddForm(HttpServletRequest request,
                             HttpServletResponse response)
            throws Exception {

        request.getRequestDispatcher("/categories/add.jsp")
                .forward(request, response);
    }

    private void showEditForm(HttpServletRequest request,
                              HttpServletResponse response)
            throws Exception {

        String id = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(id)) {

            request.getSession().setAttribute("error",
                    "Invalid category selected.");

            response.sendRedirect(request.getContextPath()
                    + "/CategoryServlet?action=list");
            return;
        }

        int categoryId = ValidationUtil.toInt(id);

        Category category = categoryDAO.getCategoryById(categoryId);

        if (category == null) {

            request.getSession().setAttribute("error",
                    "Category not found.");

            response.sendRedirect(request.getContextPath()
                    + "/CategoryServlet?action=list");
            return;
        }

        request.setAttribute("category", category);

        request.getRequestDispatcher("/categories/edit.jsp")
                .forward(request, response);
    }

    private void insertCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws Exception {

        String error = validateCategoryForm(request, false);

        if (error != null) {
            request.setAttribute("error", error);

            request.getRequestDispatcher("/categories/add.jsp")
                    .forward(request, response);
            return;
        }

        Category category = buildCategoryFromRequest(request, false);

        categoryDAO.addCategory(category);

        request.getSession().setAttribute("success",
                "Category added successfully.");

        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
    }

    private void updateCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws Exception {

        String error = validateCategoryForm(request, true);

        if (error != null) {

            Category category = buildCategoryFromRequest(request, true);

            request.setAttribute("category", category);
            request.setAttribute("error", error);

            request.getRequestDispatcher("/categories/edit.jsp")
                    .forward(request, response);
            return;
        }

        Category category = buildCategoryFromRequest(request, true);

        categoryDAO.updateCategory(category);

        request.getSession().setAttribute("success",
                "Category updated successfully.");

        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
    }

    private void deleteCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws Exception {

        String id = request.getParameter("id");

        if (!ValidationUtil.isPositiveInt(id)) {

            request.getSession().setAttribute("error",
                    "Invalid category selected.");

            response.sendRedirect(request.getContextPath()
                    + "/CategoryServlet?action=list");
            return;
        }

        int categoryId = ValidationUtil.toInt(id);

        categoryDAO.deleteCategory(categoryId);

        request.getSession().setAttribute("success",
                "Category deleted successfully.");

        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
    }

    private String validateCategoryForm(HttpServletRequest request,
                                        boolean isUpdate) {

        String categoryId = request.getParameter("categoryId");
        String categoryName = request.getParameter("categoryName");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        if (isUpdate && !ValidationUtil.isPositiveInt(categoryId)) {
            return "Invalid category ID.";
        }

        if (ValidationUtil.isEmpty(categoryName)) {
            return "Category name is required.";
        }

        if (categoryName.trim().length() < 2) {
            return "Category name must contain at least 2 characters.";
        }

        if (categoryName.trim().length() > 100) {
            return "Category name cannot exceed 100 characters.";
        }

        if (description != null && description.length() > 255) {
            return "Description cannot exceed 255 characters.";
        }

        if (!ValidationUtil.isValidStatus(status)) {
            return "Please select a valid category status.";
        }

        return null;
    }

    private Category buildCategoryFromRequest(HttpServletRequest request,
                                              boolean isUpdate) {

        Category category = new Category();

        if (isUpdate) {
            String categoryId = request.getParameter("categoryId");

            if (ValidationUtil.isPositiveInt(categoryId)) {
                category.setCategoryId(ValidationUtil.toInt(categoryId));
            }
        }

        String categoryName = request.getParameter("categoryName");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        category.setCategoryName(categoryName == null ? "" : categoryName.trim());
        category.setDescription(description == null ? "" : description.trim());
        category.setStatus(status == null ? "ACTIVE" : status.trim().toUpperCase());

        return category;
    }
}