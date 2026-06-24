<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.AIInsight"%>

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
    <title>AI Restock Prediction</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="page-header">
            <h2>AI Restock Prediction</h2>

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

            <h3>Smart Restock Suggestions</h3>

            <div class="table-container">

                <table>
                    <thead>
                        <tr>
                            <th>Product ID</th>
                            <th>Product Name</th>
                            <th>Current Stock</th>
                            <th>Reorder Level</th>
                            <th>Total Sold</th>
                            <th>AI Insight</th>
                            <th>Recommendation</th>
                        </tr>
                    </thead>

                    <tbody>

                        <%
                            if(restockList != null && !restockList.isEmpty()){

                                for(AIInsight ai : restockList){
                        %>

                        <tr>
                            <td><%= ai.getProductId() %></td>
                            <td><%= ai.getProductName() %></td>
                            <td>
                                <span class="badge badge-inactive">
                                    <%= ai.getCurrentStock() %>
                                </span>
                            </td>
                            <td><%= ai.getReorderLevel() %></td>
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

                            } else {
                        %>

                        <tr>
                            <td colspan="7" class="no-data">
                                No AI restock predictions available.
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

</body>
</html>