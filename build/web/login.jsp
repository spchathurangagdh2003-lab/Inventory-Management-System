<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if (session != null && session.getAttribute("loggedUser") != null) {
        response.sendRedirect(request.getContextPath() + "/DashboardServlet");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login | AI Inventory System</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<div class="login-container">

    <div class="login-box">

        <h2>AI Inventory System</h2>
        <p>Login to continue</p>

        <%
            String error = (String) request.getAttribute("error");

            if (error != null) {
        %>
            <div class="error-msg">
                <%= error %>
            </div>
        <%
            }
        %>

        <form action="<%= request.getContextPath() %>/login"
              method="post">

            <div class="form-group">
                <label>Username</label>
                <input type="text"
                       name="username"
                       placeholder="Enter username"
                       required>
            </div>

            <div class="form-group">
                <label>Password</label>
                <input type="password"
                       name="password"
                       placeholder="Enter password"
                       required>
            </div>

            <button type="submit" class="btn-login">
                Login
            </button>

        </form>

    </div>

</div>

</body>
</html>