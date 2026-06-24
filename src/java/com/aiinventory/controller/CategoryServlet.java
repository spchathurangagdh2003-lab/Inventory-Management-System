package com.aiinventory.controller;

import com.aiinventory.dao.CategoryDAO;
import com.aiinventory.model.Category;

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

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        try {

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
            throw new ServletException(e);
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

        String action = request.getParameter("action");

        if (action == null) {
            action = "insert";
        }

        try {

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
            throw new ServletException(e);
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

        int categoryId = Integer.parseInt(request.getParameter("id"));

        Category category = categoryDAO.getCategoryById(categoryId);

        if (category == null) {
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

        String categoryName = request.getParameter("categoryName");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        Category category = new Category();

        category.setCategoryName(categoryName);
        category.setDescription(description);
        category.setStatus(status);

        categoryDAO.addCategory(category);

        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
    }

    private void updateCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws Exception {

        int categoryId = Integer.parseInt(request.getParameter("categoryId"));
        String categoryName = request.getParameter("categoryName");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        Category category = new Category();

        category.setCategoryId(categoryId);
        category.setCategoryName(categoryName);
        category.setDescription(description);
        category.setStatus(status);

        categoryDAO.updateCategory(category);

        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
    }

    private void deleteCategory(HttpServletRequest request,
                                HttpServletResponse response)
            throws Exception {

        int categoryId = Integer.parseInt(request.getParameter("id"));

        categoryDAO.deleteCategory(categoryId);

        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
    }
}