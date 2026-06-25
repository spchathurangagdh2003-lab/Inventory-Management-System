<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Unauthorized Access</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<div class="login-container">

    <div class="login-card">

        <h2>Access Denied</h2>

        <p style="color:red;">
            You do not have permission to access this page.
        </p>

        <br>

        <a href="<%= request.getContextPath() %>/DashboardServlet">
            Back to Dashboard
        </a>

    </div>

</div>

</body>
</html>