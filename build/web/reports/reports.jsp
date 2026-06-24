<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Integer totalProducts = (Integer) request.getAttribute("totalProducts");
    Integer lowStockProducts = (Integer) request.getAttribute("lowStockProducts");
    Double todaySales = (Double) request.getAttribute("todaySales");
    Double monthlySales = (Double) request.getAttribute("monthlySales");
    Double totalProfit = (Double) request.getAttribute("totalProfit");
    Integer totalSalesCount = (Integer) request.getAttribute("totalSalesCount");

    if(totalProducts == null) totalProducts = 0;
    if(lowStockProducts == null) lowStockProducts = 0;
    if(todaySales == null) todaySales = 0.0;
    if(monthlySales == null) monthlySales = 0.0;
    if(totalProfit == null) totalProfit = 0.0;
    if(totalSalesCount == null) totalSalesCount = 0;
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Reports Dashboard</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="page-header">
            <h2>Reports & Analytics</h2>

            <a href="<%= request.getContextPath() %>/DashboardServlet"
               class="btn btn-dashboard">
                Dashboard
            </a>
        </div>

        <div class="cards">

            <div class="report-card">
                <h4>Total Products</h4>
                <h2><%= totalProducts %></h2>
            </div>

            <div class="report-card">
                <h4>Total Sales</h4>
                <h2><%= totalSalesCount %></h2>
            </div>

            <div class="report-card">
                <h4>Low Stock Products</h4>
                <h2><%= lowStockProducts %></h2>
            </div>

            <div class="report-card">
                <h4>Today's Sales</h4>
                <h2>Rs. <%= String.format("%.2f", todaySales) %></h2>
            </div>

            <div class="report-card">
                <h4>Monthly Sales</h4>
                <h2>Rs. <%= String.format("%.2f", monthlySales) %></h2>
            </div>

            <div class="report-card">
                <h4>Total Profit</h4>
                <h2>Rs. <%= String.format("%.2f", totalProfit) %></h2>
            </div>

        </div>

        <div class="card">

            <h3>Business Summary</h3>

            <div class="table-container">

                <table>
                    <thead>
                        <tr>
                            <th>Metric</th>
                            <th>Value</th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr>
                            <td>Total Products</td>
                            <td><%= totalProducts %></td>
                        </tr>

                        <tr>
                            <td>Total Sales Records</td>
                            <td><%= totalSalesCount %></td>
                        </tr>

                        <tr>
                            <td>Low Stock Products</td>
                            <td><%= lowStockProducts %></td>
                        </tr>

                        <tr>
                            <td>Today's Sales</td>
                            <td>Rs. <%= String.format("%.2f", todaySales) %></td>
                        </tr>

                        <tr>
                            <td>Monthly Sales</td>
                            <td>Rs. <%= String.format("%.2f", monthlySales) %></td>
                        </tr>

                        <tr>
                            <td>Total Profit</td>
                            <td>Rs. <%= String.format("%.2f", totalProfit) %></td>
                        </tr>
                    </tbody>
                </table>

            </div>

        </div>

        <div class="chart-grid">

            <div class="card">
                <h3>Sales Overview Chart</h3>
                <canvas id="salesChart"></canvas>
            </div>

            <div class="card">
                <h3>Inventory Overview Chart</h3>
                <canvas id="inventoryChart"></canvas>
            </div>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script src="<%= request.getContextPath() %>/assets/js/chart-config.js"></script>

<script>
    createBarChart(
        "inventoryChart",
        ["Products", "Low Stock", "Sales"],
        [
            <%= totalProducts %>,
            <%= lowStockProducts %>,
            <%= totalSalesCount %>
        ],
        "Inventory Statistics"
    );

    createPieChart(
        "salesChart",
        ["Today Sales", "Monthly Sales", "Profit"],
        [
            <%= todaySales %>,
            <%= monthlySales %>,
            <%= totalProfit %>
        ],
        "Business Performance"
    );
</script>

</body>
</html>