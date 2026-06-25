<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    Integer statusCode = (Integer) request.getAttribute("javax.servlet.error.status_code");
    String requestUri = (String) request.getAttribute("javax.servlet.error.request_uri");

    if (statusCode == null) {
        statusCode = 500;
    }

    if (requestUri == null) {
        requestUri = "Unknown";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Error | AI Inventory System</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<div class="login-container">

    <div class="login-box">

        <h2>Something went wrong</h2>

        <p class="error-msg">
            Sorry, we could not complete your request.
        </p>

        <p>
            Error Code:
            <strong><%= statusCode %></strong>
        </p>

        <p>
            Please go back and try again.
        </p>

        <br>

        <a href="<%= request.getContextPath() %>/DashboardServlet"
           class="btn-login"
           style="text-decoration:none; display:block; text-align:center;">
            Back to Dashboard
        </a>

    </div>

</div>

</body>
</html>