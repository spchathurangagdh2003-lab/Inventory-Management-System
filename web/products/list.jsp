<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Product"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Product> productList =
            (List<Product>) request.getAttribute("productList");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Product Management</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="card">

            <h2>Product Management</h2>
            <%@ include file="/includes/messages.jsp" %>

            <div class="top-bar">

                <a href="${pageContext.request.contextPath}/ProductServlet?action=add"
                   class="btn add-btn">
                    + Add Product
                </a>

                <form action="${pageContext.request.contextPath}/ProductServlet"
                      method="get">

                    <input type="hidden"
                           name="action"
                           value="search">

                    <div class="search-box">

                        <input type="text"
                               name="keyword"
                               placeholder="Search Product">

                        <button class="search-btn"
                                type="submit">
                            Search
                        </button>

                    </div>

                </form>

            </div>

            <div class="table-container">

                <table>

    <tr>
        <th>Product Code</th>
        <th>Product</th>
        <th>Category</th>
        <th>Unit Price</th>
        <th>Cost Price</th>
        <th>Qty</th>
        <th>Reorder</th>
        <th>Status</th>
        <th>Action</th>
    </tr>

    <%
        if(productList != null && !productList.isEmpty()){

            for(Product p : productList){
    %>

    <tr>

        <td>
            <span class="product-code">
                <%= p.getProductCode() %>
            </span>
        </td>

        <td><%= p.getProductName() %></td>

        <td><%= p.getCategoryName() %></td>

        <td>Rs. <%= p.getUnitPrice() %></td>

        <td>Rs. <%= p.getCostPrice() %></td>

        <td><%= p.getQuantity() %></td>

        <td><%= p.getReorderLevel() %></td>

        <td>
            <span class="status-badge">
                <%= p.getStatus() %>
            </span>
        </td>

        <td>

            <a class="edit"
               href="${pageContext.request.contextPath}/ProductServlet?action=edit&id=<%= p.getProductId() %>">
                Edit
            </a>

            <a class="delete"
               onclick="return confirm('Delete Product?')"
               href="${pageContext.request.contextPath}/ProductServlet?action=delete&id=<%= p.getProductId() %>">
                Delete
            </a>

        </td>

    </tr>

    <%
            }

        } else {
    %>

    <tr>
        <td colspan="9" style="text-align:center;">
            No products found.
        </td>
    </tr>

    <%
        }
    %>

</table>

            </div>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

</body>
</html>