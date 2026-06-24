<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.AIInsight"%>

<%!
    public String js(String value){
        if(value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<AIInsight> restockList =
            (List<AIInsight>) request.getAttribute("restockList");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Restock Prediction</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">

    <style>
        .page-title{
            background:linear-gradient(135deg,#0f172a,#2563eb);
            color:white;
            padding:28px;
            border-radius:18px;
            margin-bottom:25px;
        }

        .page-title h2{
            margin:0;
            font-size:28px;
        }

        .page-title p{
            margin:8px 0 0;
            opacity:0.9;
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
            background:#fffbeb;
            border-left:5px solid #f59e0b;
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
        <h2>📦 Smart Restock Prediction</h2>
        <p>AI analyzes current stock, reorder level, and sales quantity to suggest restocking.</p>
    </div>

    <div class="modern-section">
        <h3>Stock vs Reorder Level Chart</h3>

        <div class="chart-box">
            <canvas id="restockChart"></canvas>
        </div>
    </div>

    <div class="modern-section">
        <h3>AI Restock Suggestions</h3>

        <%
            if(restockList != null && !restockList.isEmpty()){
                for(AIInsight ai : restockList){
        %>

        <div class="insight-box">
            <strong><%= ai.getProductName() %></strong>
            <br><br>
            <%= ai.getMessage() %>
            <br>
            <strong><%= ai.getRecommendation() %></strong>
            <br><br>
            Current Stock: <b><%= ai.getCurrentStock() %></b> |
            Reorder Level: <b><%= ai.getReorderLevel() %></b> |
            Total Sold: <b><%= ai.getTotalSold() %></b>
        </div>

        <%
                }
            } else {
        %>

        <p>No restock predictions available.</p>

        <%
            }
        %>
    </div>

</div>

<%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
const restockCtx = document.getElementById("restockChart").getContext("2d");

new Chart(restockCtx, {
    type: "bar",
    data: {
        labels: [
            <% if(restockList != null){ for(AIInsight ai : restockList){ %>
                "<%= js(ai.getProductName()) %>",
            <% } } %>
        ],
        datasets: [
            {
                label: "Current Stock",
                data: [
                    <% if(restockList != null){ for(AIInsight ai : restockList){ %>
                        <%= ai.getCurrentStock() %>,
                    <% } } %>
                ],
                borderWidth: 2
            },
            {
                label: "Reorder Level",
                data: [
                    <% if(restockList != null){ for(AIInsight ai : restockList){ %>
                        <%= ai.getReorderLevel() %>,
                    <% } } %>
                ],
                borderWidth: 2
            }
        ]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false
    }
});
</script>

</body>
</html>