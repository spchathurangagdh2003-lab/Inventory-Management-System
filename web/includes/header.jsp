<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.aiinventory.model.User"%>

<%
    User loggedUser = null;

    if(session.getAttribute("loggedUser") != null){
        loggedUser = (User) session.getAttribute("loggedUser");
    }
%>

<div class="header">

    <div class="header-left">

        <div class="header-title">
            <h2>AI Inventory Management System</h2>
            <span>Smart Inventory & AI Analytics Dashboard</span>
        </div>

    </div>

    <div class="header-right">

        <div class="notification-box">
            🔔
        </div>

        <div class="user-info">

            <span class="welcome-text">
                Welcome Back
            </span>

            <div class="user-name">
                <%= loggedUser != null ? loggedUser.getFullName() : "Guest" %>
            </div>

            <div class="user-role">
                <%= loggedUser != null ? loggedUser.getRole() : "" %>
            </div>

        </div>

        <div class="avatar">

            <%= loggedUser != null
                    ? loggedUser.getFullName().substring(0,1).toUpperCase()
                    : "U" %>

        </div>

    </div>

</div>