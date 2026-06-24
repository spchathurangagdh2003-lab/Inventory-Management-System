<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String salesTrend =
            (String) request.getAttribute("salesTrend");

    Double previousMonthSales =
            (Double) request.getAttribute("previousMonthSales");

    Double currentMonthSales =
            (Double) request.getAttribute("currentMonthSales");

    if(salesTrend == null) salesTrend = "No trend data available.";
    if(previousMonthSales == null) previousMonthSales = 0.0;
    if(currentMonthSales == null) currentMonthSales = 0.0;

    double difference = currentMonthSales - previousMonthSales;
    double percentage = 0;

    if(previousMonthSales > 0){
        percentage = (difference / previousMonthSales) * 100;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Sales Trend Analysis</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">

    <style>
        .page-title{
            background:linear-gradient(135deg,#0f172a,#9333ea);
            color:white;
            padding:28px;
            border-radius:18px;
            margin-bottom:25px;
        }

        .modern-section{
            background:white;
            border-radius:18px;
            padding:25px;
            margin-bottom:25px;
            box-shadow:0 8px 25px rgba(0,0,0,0.08);
        }

        .chart-box{
            height:380px;
            margin-top:20px;
        }

        .insight-box{
            background:#f8fafc;
            border-left:5px solid #9333ea;
            padding:16px;
            border-radius:12px;
            margin-bottom:14px;
        }

        .back-btn{
            display:inline-block;
            margin-bottom:20px;
            background:#0f172a;
            color:white;
            padding:10px 16px;
            border-radius:8px;
            text-decoration:none;
        }
    </style>
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

<%@ include file="/includes/header.jsp" %>

<div class="content">

    <a class="back-btn"
       href="<%= request.getContextPath() %>/AIInsightServlet?action=dashboard">
        ← Back to AI Dashboard
    </a>

    <div class="page-title">
        <h2>📈 Sales Trend Analysis</h2>
        <p>AI compares sales performance and predicts future trend.</p>
    </div>

    <div class="modern-section">
        <h3>AI Sales Insight</h3>

        <div class="insight-box">
            <strong><%= salesTrend %></strong>
            <br><br>
            Previous Month Sales: <b>Rs. <%= String.format("%.2f", previousMonthSales) %></b>
            <br>
            Current Month Sales: <b>Rs. <%= String.format("%.2f", currentMonthSales) %></b>
            <br>
            Difference: <b>Rs. <%= String.format("%.2f", difference) %></b>
            <br>
            Growth / Drop: <b><%= String.format("%.2f", percentage) %>%</b>
        </div>
    </div>

    <div class="modern-section">
        <h3>Sales Trend Chart</h3>

        <div class="chart-box">
            <canvas id="salesTrendChart"></canvas>
        </div>
    </div>

</div>

<%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
const salesTrendCtx =
        document.getElementById("salesTrendChart").getContext("2d");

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