<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.AIInsight"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<AIInsight> productAnalysisList =
            (List<AIInsight>) request.getAttribute("productAnalysisList");

    List<AIInsight> deadStockList =
            (List<AIInsight>) request.getAttribute("deadStockList");

    String salesTrend =
            (String) request.getAttribute("salesTrend");

    Double previousMonthSales =
            (Double) request.getAttribute("previousMonthSales");

    Double currentMonthSales =
            (Double) request.getAttribute("currentMonthSales");

    if(salesTrend == null) salesTrend = "No sales trend available.";
    if(previousMonthSales == null) previousMonthSales = 0.0;
    if(currentMonthSales == null) currentMonthSales = 0.0;
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>AI Analytics</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="page-header">

            <h2>AI Analytics & Product Performance</h2>

            <div>
                <a href="<%= request.getContextPath() %>/AIInsightServlet?action=dashboard"
                   class="btn btn-primary">
                    AI Dashboard
                </a>

                <a href="<%= request.getContextPath() %>/DashboardServlet"
                   class="btn btn-dashboard">
                    Dashboard
                </a>
            </div>

        </div>

        <div class="card">

            <h3>Sales Trend Analysis</h3>

            <div class="ai-box">
                <strong>AI Trend :</strong>
                <%= salesTrend %>
            </div>

            <br>

            <div style="height:350px;">
                <canvas id="salesTrendChart"></canvas>
            </div>

        </div>

        <div class="card">

            <h3>Fast / Slow Moving Product Analysis</h3>

            <div class="table-container">

                <table>

                    <thead>
                        <tr>
                            <th>Product ID</th>
                            <th>Product Name</th>
                            <th>Current Stock</th>
                            <th>Total Sold</th>
                            <th>AI Type</th>
                            <th>AI Message</th>
                            <th>Recommendation</th>
                        </tr>
                    </thead>

                    <tbody>

                        <%
                            if(productAnalysisList != null &&
                               !productAnalysisList.isEmpty()){

                                for(AIInsight ai : productAnalysisList){
                        %>

                        <tr>

                            <td><%= ai.getProductId() %></td>
                            <td><%= ai.getProductName() %></td>
                            <td><%= ai.getCurrentStock() %></td>
                            <td><%= ai.getTotalSold() %></td>

                            <td>

                                <%
                                    if("Fast Moving Product"
                                            .equals(ai.getInsightType())){
                                %>

                                <span class="badge badge-active">
                                    Fast Moving
                                </span>

                                <%
                                    }else if("Slow Moving Product"
                                            .equals(ai.getInsightType())){
                                %>

                                <span class="badge badge-inactive">
                                    Slow Moving
                                </span>

                                <%
                                    }else{
                                %>

                                <span class="badge badge-warning">
                                    Normal
                                </span>

                                <%
                                    }
                                %>

                            </td>

                            <td><%= ai.getMessage() %></td>

                            <td>
                                <strong class="recommend-text">
                                    <%= ai.getRecommendation() %>
                                </strong>
                            </td>

                        </tr>

                        <%
                                }

                            }else{
                        %>

                        <tr>
                            <td colspan="7" class="no-data">
                                No product analysis data available.
                            </td>
                        </tr>

                        <%
                            }
                        %>

                    </tbody>

                </table>

            </div>

        </div>

        <div class="card">

            <h3>Dead Stock Detection</h3>

            <div class="table-container">

                <table>

                    <thead>
                        <tr>
                            <th>Product ID</th>
                            <th>Product Name</th>
                            <th>Current Stock</th>
                            <th>Total Sold</th>
                            <th>AI Message</th>
                            <th>Recommendation</th>
                        </tr>
                    </thead>

                    <tbody>

                        <%
                            if(deadStockList != null &&
                               !deadStockList.isEmpty()){

                                for(AIInsight ai : deadStockList){
                        %>

                        <tr>

                            <td><%= ai.getProductId() %></td>
                            <td><%= ai.getProductName() %></td>
                            <td><%= ai.getCurrentStock() %></td>
                            <td><%= ai.getTotalSold() %></td>
                            <td><%= ai.getMessage() %></td>

                            <td>
                                <strong class="recommend-text">
                                    <%= ai.getRecommendation() %>
                                </strong>
                            </td>

                        </tr>

                        <%
                                }

                            }else{
                        %>

                        <tr>
                            <td colspan="6" class="no-data">
                                No dead stock products found.
                            </td>
                        </tr>

                        <%
                            }
                        %>

                    </tbody>

                </table>

            </div>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
const ctx = document.getElementById("salesTrendChart").getContext("2d");

new Chart(ctx, {
    type: "bar",
    data: {
        labels: ["Previous Month", "Current Month"],
        datasets: [{
            label: "Sales Amount (Rs.)",
            data: [
                <%= previousMonthSales %>,
                <%= currentMonthSales %>
            ],
            backgroundColor: [
                "rgba(245, 158, 11, 0.7)",
                "rgba(37, 99, 235, 0.7)"
            ],
            borderColor: [
                "#f59e0b",
                "#2563eb"
            ],
            borderWidth: 2,
            borderRadius: 8
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            title: {
                display: true,
                text: "Previous Month vs Current Month Sales"
            },
            legend: {
                display: true
            }
        },
        scales: {
            y: {
                beginAtZero: true
            }
        }
    }
});
</script>

</body>
</html>