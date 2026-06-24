<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.AIInsight"%>
<%@page import="com.aiinventory.model.Alert"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<AIInsight> restockList =
            (List<AIInsight>) request.getAttribute("restockList");

    List<AIInsight> productAnalysisList =
            (List<AIInsight>) request.getAttribute("productAnalysisList");

    List<AIInsight> deadStockList =
            (List<AIInsight>) request.getAttribute("deadStockList");

    List<Alert> alertList =
            (List<Alert>) request.getAttribute("alertList");

    String salesTrend =
            (String) request.getAttribute("salesTrend");

    Double previousMonthSales =
            (Double) request.getAttribute("previousMonthSales");

    Double currentMonthSales =
            (Double) request.getAttribute("currentMonthSales");

    if(salesTrend == null) salesTrend = "No trend data available.";
    if(previousMonthSales == null) previousMonthSales = 0.0;
    if(currentMonthSales == null) currentMonthSales = 0.0;

    int restockCount = restockList == null ? 0 : restockList.size();
    int productAnalysisCount = productAnalysisList == null ? 0 : productAnalysisList.size();
    int deadStockCount = deadStockList == null ? 0 : deadStockList.size();
    int alertCount = alertList == null ? 0 : alertList.size();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>AI Dashboard</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">

    <style>
        .ai-hero {
            background: linear-gradient(135deg, #0f172a, #2563eb);
            color: white;
            padding: 30px;
            border-radius: 18px;
            margin-bottom: 25px;
        }

        .ai-hero h2 {
            margin: 0;
            font-size: 30px;
        }

        .ai-hero p {
            margin-top: 10px;
            opacity: 0.9;
        }

        .ai-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
            gap: 18px;
            margin-bottom: 25px;
        }

        .ai-card {
            background: white;
            border-radius: 16px;
            padding: 22px;
            box-shadow: 0 8px 25px rgba(0,0,0,0.08);
            border-left: 5px solid #2563eb;
            transition: 0.3s;
        }

        .ai-card:hover {
            transform: translateY(-4px);
        }

        .ai-card h3 {
            margin: 0;
            color: #0f172a;
            font-size: 19px;
        }

        .ai-card p {
            color: #64748b;
            font-size: 14px;
            min-height: 45px;
        }

        .ai-count {
            font-size: 34px;
            font-weight: bold;
            color: #2563eb;
            margin: 12px 0;
        }

        .ai-btn {
            display: inline-block;
            background: #2563eb;
            color: white;
            padding: 10px 16px;
            border-radius: 8px;
            text-decoration: none;
            font-weight: 600;
            margin-top: 8px;
        }

        .ai-btn:hover {
            background: #1d4ed8;
        }

        .modern-section {
            background: white;
            border-radius: 18px;
            padding: 25px;
            margin-bottom: 25px;
            box-shadow: 0 8px 25px rgba(0,0,0,0.08);
        }

        .modern-section h3 {
            margin-top: 0;
            color: #0f172a;
            border-bottom: 1px solid #e5e7eb;
            padding-bottom: 12px;
        }

        .chart-box {
            height: 360px;
            margin-top: 20px;
        }

        .two-column {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
            gap: 22px;
        }

        .trend-box {
            background: #f8fafc;
            border-left: 5px solid #2563eb;
            padding: 16px;
            border-radius: 12px;
            margin-bottom: 15px;
        }

        .trend-box span {
            background: #dbeafe;
            color: #1d4ed8;
            padding: 5px 10px;
            border-radius: 20px;
            font-weight: bold;
            font-size: 12px;
        }
    </style>
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

<%@ include file="/includes/header.jsp" %>

<div class="content">

    <div class="ai-hero">
        <h2>🤖 AI Business Intelligence Dashboard</h2>
        <p>
            View smart restock prediction, product movement analysis,
            sales trend analysis, intelligent alerts, and dead stock detection.
        </p>
    </div>

    <div class="ai-grid">

        <div class="ai-card">
            <h3>📦 Smart Restock Prediction</h3>
            <div class="ai-count"><%= restockCount %></div>
            <p>Predict products that may run out soon and recommend restock quantity.</p>

            <a class="ai-btn"
               href="<%= request.getContextPath() %>/AIInsightServlet?action=restock">
                View Chart
            </a>
        </div>

        <div class="ai-card">
            <h3>🚀 Product Analysis</h3>
            <div class="ai-count"><%= productAnalysisCount %></div>
            <p>Analyze fast-moving, slow-moving, and normal products.</p>

            <a class="ai-btn"
               href="<%= request.getContextPath() %>/AIInsightServlet?action=productAnalysis">
                View Chart
            </a>
        </div>

        <div class="ai-card">
            <h3>📈 Sales Trend Analysis</h3>
            <div class="ai-count">AI</div>
            <p>Compare previous month and current month sales performance.</p>

            <a class="ai-btn"
               href="<%= request.getContextPath() %>/AIInsightServlet?action=salesTrend">
                View Chart
            </a>
        </div>

        <div class="ai-card">
            <h3>🚨 Intelligent Alerts</h3>
            <div class="ai-count"><%= alertCount %></div>
            <p>View low stock, overstock, expiry, and sales warning alerts.</p>

            <a class="ai-btn"
               href="<%= request.getContextPath() %>/AIInsightServlet?action=alerts">
                View Chart
            </a>
        </div>

        <div class="ai-card">
            <h3>🛑 Dead Stock Detection</h3>
            <div class="ai-count"><%= deadStockCount %></div>
            <p>Detect products with no sales or very low sales movement.</p>

            <a class="ai-btn"
               href="<%= request.getContextPath() %>/AIInsightServlet?action=deadStock">
                View Chart
            </a>
        </div>

    </div>

    <div class="two-column">

        <div class="modern-section">
            <h3>📊 AI Features Summary Chart</h3>

            <div class="chart-box">
                <canvas id="aiSummaryChart"></canvas>
            </div>
        </div>

        <div class="modern-section">
            <h3>📈 Sales Trend Summary</h3>

            <div class="trend-box">
                <span>AI Trend</span>
                <br><br>
                <strong><%= salesTrend %></strong>
            </div>

            <div class="chart-box">
                <canvas id="salesTrendChart"></canvas>
            </div>
        </div>

    </div>

</div>

<%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
const aiSummaryCtx = document.getElementById("aiSummaryChart").getContext("2d");

new Chart(aiSummaryCtx, {
    type: "bar",
    data: {
        labels: [
            "Restock",
            "Product Analysis",
            "Dead Stock",
            "Alerts"
        ],
        datasets: [{
            label: "AI Insight Count",
            data: [
                <%= restockCount %>,
                <%= productAnalysisCount %>,
                <%= deadStockCount %>,
                <%= alertCount %>
            ],
            borderWidth: 2
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false
    }
});

const salesTrendCtx = document.getElementById("salesTrendChart").getContext("2d");

new Chart(salesTrendCtx, {
    type: "line",
    data: {
        labels: [
            "Previous Month",
            "Current Month"
        ],
        datasets: [{
            label: "Sales Amount",
            data: [
                <%= previousMonthSales %>,
                <%= currentMonthSales %>
            ],
            borderWidth: 3,
            fill: true,
            tension: 0.4,
            pointRadius: 6
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false
    }
});
</script>

</body>
</html>