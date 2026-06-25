package com.aiinventory.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void doFilter(javax.servlet.ServletRequest request,
                         javax.servlet.ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String path = req.getServletPath();

        // Allow public pages and static resources
        if (isPublicResource(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        // Authentication check
        if (session == null || session.getAttribute("loggedUser") == null) {
            res.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        String role = (String) session.getAttribute("userRole");

        if (role == null || role.trim().isEmpty()) {
            session.invalidate();
            res.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        role = role.trim().toUpperCase();

        String action = req.getParameter("action");

        // Authorization check
        if (!hasPermission(role, path, action)) {
            res.sendRedirect(contextPath + "/unauthorized.jsp");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicResource(String path) {

        return path.equals("/")
                || path.equals("/index.jsp")
                || path.equals("/login.jsp")
                || path.equals("/login")
                || path.equals("/LoginServlet")
                || path.equals("/unauthorized.jsp")
                || path.startsWith("/assets/")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/META-INF/")
                || path.startsWith("/WEB-INF/");
    }

    private boolean hasPermission(String role, String path, String action) {

        /*
         * ADMIN ROLE
         * Admin can access all pages, servlets, and APIs.
         */
        if ("ADMIN".equals(role)) {
            return true;
        }

        /*
         * STAFF ROLE
         * Staff has limited access.
         */
        if ("STAFF".equals(role)) {

            // Logout allowed
            if (path.equals("/logout") || path.equals("/LogoutServlet")) {
                return true;
            }

            // Dashboard allowed
            if (path.equals("/DashboardServlet")
                    || path.equals("/dashboard.jsp")) {
                return true;
            }

            // REST API access allowed for STAFF
            if (path.equals("/api/dashboard")
                    || path.equals("/api/products")) {
                return true;
            }

            // Sales module allowed
            if (path.equals("/SaleServlet")
                    || path.startsWith("/sales/")) {
                return true;
            }

            // Product list page allowed
            if (path.equals("/products/list.jsp")) {
                return true;
            }

            // ProductServlet: only list, search, view allowed
            if (path.equals("/ProductServlet")) {

                if (action == null || action.trim().isEmpty()) {
                    return true;
                }

                action = action.trim().toLowerCase();

                return action.equals("list")
                        || action.equals("search")
                        || action.equals("view");
            }

            // Other modules blocked for STAFF
            return false;
        }

        // Unknown roles blocked
        return false;
    }

    @Override
    public void destroy() {
        // No cleanup needed
    }
}