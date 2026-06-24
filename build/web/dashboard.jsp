<%@page import="com.aiinventory.model.User"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    User user = (User) session.getAttribute("loggedUser");

    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    Object totalProducts = request.getAttribute("totalProducts");
    Object totalStock = request.getAttribute("totalStock");
    Object todaySales = request.getAttribute("todaySales");
    Object aiAlerts = request.getAttribute("aiAlerts");
    Object lowStockProducts = request.getAttribute("lowStockProducts");
    Object monthlySales = request.getAttribute("monthlySales");
    Object totalProfit = request.getAttribute("totalProfit");
    Object totalSalesCount = request.getAttribute("totalSalesCount");

    Object monthlySalesLabels = request.getAttribute("monthlySalesLabels");
    Object monthlySalesData = request.getAttribute("monthlySalesData");
    Object topProductLabels = request.getAttribute("topProductLabels");
    Object topProductData = request.getAttribute("topProductData");
    Object revenueLabels = request.getAttribute("revenueLabels");
    Object revenueData = request.getAttribute("revenueData");
    Object aiPredictionLabels = request.getAttribute("aiPredictionLabels");
    Object aiPredictionData = request.getAttribute("aiPredictionData");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Dashboard | AI Inventory System</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <style>
        body {
            background: #f4f7fb;
        }

        .dashboard-hero {
            background: linear-gradient(135deg, #111827, #2563eb);
            border-radius: 22px;
            padding: 28px;
            color: #ffffff;
            margin-bottom: 25px;
            box-shadow: 0 20px 45px rgba(37, 99, 235, 0.25);
        }

        .dashboard-hero h2 {
            margin: 0;
            font-size: 30px;
            font-weight: 800;
        }

        .dashboard-hero p {
            margin-top: 8px;
            opacity: 0.9;
        }

        .stat-grid {
            display: grid;
            grid-template-columns: repeat(4, minmax(180px, 1fr));
            gap: 18px;
            margin-bottom: 22px;
        }

        .stat-card {
            background: #ffffff;
            border-radius: 20px;
            padding: 22px;
            box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
            border: 1px solid #e5e7eb;
            position: relative;
            overflow: hidden;
        }

        .stat-card::before {
            content: "";
            position: absolute;
            right: -35px;
            top: -35px;
            width: 100px;
            height: 100px;
            border-radius: 50%;
            background: rgba(37, 99, 235, 0.12);
        }

        .stat-card h3 {
            margin: 0;
            color: #64748b;
            font-size: 14px;
            font-weight: 700;
        }

        .stat-card h1 {
            margin: 14px 0 0;
            color: #0f172a;
            font-size: 28px;
        }

        .stat-icon {
            font-size: 26px;
            margin-bottom: 10px;
        }

        .chart-grid-modern {
            display: grid;
            grid-template-columns: repeat(2, minmax(300px, 1fr));
            gap: 22px;
            margin-top: 22px;
        }

        .chart-card {
            background: #ffffff;
            border-radius: 22px;
            padding: 24px;
            box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
            border: 1px solid #e5e7eb;
        }

        .chart-card h3 {
            margin: 0 0 18px;
            font-size: 18px;
            color: #0f172a;
        }

        .chart-box {
            height: 320px;
        }

        .chart-box canvas {
            width: 100% !important;
            height: 100% !important;
        }

        @media(max-width: 1100px) {
            .stat-grid,
            .chart-grid-modern {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media(max-width: 700px) {
            .stat-grid,
            .chart-grid-modern {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="dashboard-hero">
            <h2>AI Inventory Dashboard</h2>
            <p>Smart inventory, sales analytics, AI predictions and business insights</p>
        </div>

        <div class="stat-grid">

            <div class="stat-card">
                <div class="stat-icon">📦</div>
                <h3>Total Products</h3>
                <h1><%= totalProducts %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">🏬</div>
                <h3>Available Stock</h3>
                <h1><%= totalStock %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">💰</div>
                <h3>Today Sales</h3>
                <h1>Rs. <%= todaySales %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">🤖</div>
                <h3>AI Alerts</h3>
                <h1><%= aiAlerts %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">⚠️</div>
                <h3>Low Stock Products</h3>
                <h1><%= lowStockProducts %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">📈</div>
                <h3>Monthly Sales</h3>
                <h1>Rs. <%= monthlySales %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">💹</div>
                <h3>Total Profit</h3>
                <h1>Rs. <%= totalProfit %></h1>
            </div>

            <div class="stat-card">
                <div class="stat-icon">🧾</div>
                <h3>Total Sales Count</h3>
                <h1><%= totalSalesCount %></h1>
            </div>

        </div>

        <div class="chart-grid-modern">

            <div class="chart-card">
                <h3>Sales Trend Chart</h3>
                <div class="chart-box">
                    <canvas id="salesLineChart"></canvas>
                </div>
            </div>

            <div class="chart-card">
                <h3>Product Performance Chart</h3>
                <div class="chart-box">
                    <canvas id="productBarChart"></canvas>
                </div>
            </div>

            <div class="chart-card">
                <h3>Revenue Analysis Chart</h3>
                <div class="chart-box">
                    <canvas id="revenuePieChart"></canvas>
                </div>
            </div>

            <div class="chart-card">
                <h3>AI Prediction Chart</h3>
                <div class="chart-box">
                    <canvas id="aiPredictionChart"></canvas>
                </div>
            </div>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>

<script>
    Chart.defaults.font.family = "Arial";
    Chart.defaults.color = "#334155";

    new Chart(document.getElementById("salesLineChart"), {
        type: "line",
        data: {
            labels: [<%= monthlySalesLabels == null ? "" : monthlySalesLabels %>],
            datasets: [{
                label: "Sales Amount",
                data: [<%= monthlySalesData == null ? "" : monthlySalesData %>],
                borderWidth: 3,
                tension: 0.45,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: true },
                tooltip: { enabled: true }
            },
            scales: {
                y: { beginAtZero: true },
                x: { grid: { display: false } }
            }
        }
    });

    new Chart(document.getElementById("productBarChart"), {
        type: "bar",
        data: {
            labels: [<%= topProductLabels == null ? "" : topProductLabels %>],
            datasets: [{
                label: "Sold Quantity",
                data: [<%= topProductData == null ? "" : topProductData %>],
                borderWidth: 1,
                borderRadius: 10
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: true }
            },
            scales: {
                y: { beginAtZero: true },
                x: { grid: { display: false } }
            }
        }
    });

    new Chart(document.getElementById("revenuePieChart"), {
        type: "doughnut",
        data: {
            labels: [<%= revenueLabels == null ? "" : revenueLabels %>],
            datasets: [{
                label: "Revenue",
                data: [<%= revenueData == null ? "" : revenueData %>],
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: "60%",
            plugins: {
                legend: { position: "bottom" }
            }
        }
    });

    new Chart(document.getElementById("aiPredictionChart"), {
        type: "bar",
        data: {
            labels: [<%= aiPredictionLabels == null ? "" : aiPredictionLabels %>],
            datasets: [{
                label: "Predicted Value",
                data: [<%= aiPredictionData == null ? "" : aiPredictionData %>],
                borderWidth: 1,
                borderRadius: 10
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            indexAxis: "y",
            plugins: {
                legend: { display: true }
            },
            scales: {
                x: { beginAtZero: true },
                y: { grid: { display: false } }
            }
        }
    });
</script>

</body>
</html>