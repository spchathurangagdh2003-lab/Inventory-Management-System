<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Alert"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Alert> alertList =
            (List<Alert>) request.getAttribute("alertList");

    int lowStockCount = 0;
    int outStockCount = 0;
    int overStockCount = 0;
    int expiryCount = 0;
    int salesDropCount = 0;
    int otherCount = 0;

    if(alertList != null){
        for(Alert alert : alertList){
            String type = alert.getAlertType();

            if(type != null && type.toUpperCase().contains("LOW")){
                lowStockCount++;
            } else if(type != null && type.toUpperCase().contains("OUT")){
                outStockCount++;
            } else if(type != null && type.toUpperCase().contains("OVER")){
                overStockCount++;
            } else if(type != null && type.toUpperCase().contains("EXPIR")){
                expiryCount++;
            } else if(type != null && type.toUpperCase().contains("SALES")){
                salesDropCount++;
            } else {
                otherCount++;
            }
        }
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>AI Alerts</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">

    <style>
        .page-title{
            background:linear-gradient(135deg,#0f172a,#dc2626);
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
            background:#fef2f2;
            border-left:5px solid #ef4444;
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
        <h2>🚨 Intelligent Alerts</h2>
        <p>AI generates alerts for low stock, out of stock, overstock, expiry, and sales drops.</p>
    </div>

    <div class="modern-section">
        <h3>Alert Type Chart</h3>

        <div class="chart-box">
            <canvas id="alertChart"></canvas>
        </div>
    </div>

    <div class="modern-section">
        <h3>Alert Details</h3>

        <%
            if(alertList != null && !alertList.isEmpty()){
                for(Alert alert : alertList){
        %>

        <div class="insight-box">
            <strong><%= alert.getAlertType() %></strong>
            <br><br>
            <%= alert.getMessage() %>
            <br><br>
            Status: <b><%= alert.getStatus() %></b>
            <br>
            Created At: <b><%= alert.getCreatedAt() %></b>
        </div>

        <%
                }
            } else {
        %>

        <p>No active alerts found.</p>

        <%
            }
        %>
    </div>

</div>

<%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
const alertCtx = document.getElementById("alertChart").getContext("2d");

new Chart(alertCtx, {
    type: "doughnut",
    data: {
        labels: [
            "Low Stock",
            "Out of Stock",
            "Overstock",
            "Expiring Products",
            "Sales Drop",
            "Other"
        ],
        datasets: [{
            label: "Alert Count",
            data: [
                <%= lowStockCount %>,
                <%= outStockCount %>,
                <%= overStockCount %>,
                <%= expiryCount %>,
                <%= salesDropCount %>,
                <%= otherCount %>
            ],
            borderWidth: 2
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