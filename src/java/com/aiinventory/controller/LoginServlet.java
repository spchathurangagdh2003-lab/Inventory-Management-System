package com.aiinventory.controller;

import com.aiinventory.dao.UserDAO;
import com.aiinventory.model.User;
import com.aiinventory.util.ValidationUtil;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(LoginServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            if (!ValidationUtil.isValidUsername(username)) {
                request.setAttribute("error", "Please enter a valid username.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return;
            }

            if (!ValidationUtil.isValidPassword(password)) {
                request.setAttribute("error", "Please enter a valid password.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return;
            }

            UserDAO userDAO = new UserDAO();
            User user = userDAO.login(username.trim(), password.trim());

            if (user != null) {

                if (user.getStatus() != null
                        && user.getStatus().equalsIgnoreCase("INACTIVE")) {

                    request.setAttribute("error", "Your account is inactive. Please contact admin.");
                    request.getRequestDispatcher("login.jsp").forward(request, response);
                    return;
                }

                HttpSession oldSession = request.getSession(false);

                if (oldSession != null) {
                    oldSession.invalidate();
                }

                HttpSession session = request.getSession(true);

                session.setAttribute("loggedUser", user);

                if (user.getRole() != null) {
                    session.setAttribute("userRole", user.getRole().trim().toUpperCase());
                } else {
                    session.setAttribute("userRole", "");
                }

                session.setMaxInactiveInterval(30 * 60);

                response.sendRedirect(request.getContextPath() + "/DashboardServlet");

            } else {

                request.setAttribute("error", "Invalid username or password.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }

        } catch (Exception e) {

            LOGGER.log(Level.SEVERE, "Login error occurred", e);

            request.setAttribute("error", "Something went wrong while logging in. Please try again.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }
}