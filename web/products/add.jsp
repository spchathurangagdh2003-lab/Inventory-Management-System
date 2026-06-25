<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Category"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Category> categoryList =
            (List<Category>) request.getAttribute("categoryList");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add Product</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="card">

            <h2>Add New Product</h2>
            <%@ include file="/includes/messages.jsp" %>

            <form action="${pageContext.request.contextPath}/ProductServlet"
                  method="post">

                <input type="hidden" name="action" value="insert">
                
                <div class="form-group">
    <label>Product Code</label>
    <input type="text"
           value="Auto Generated (PRD001, PRD002...)"
           readonly
           class="readonly-field">
</div>

                <div class="form-group">
                    <label>Product Name</label>
                    <input type="text" name="productName" required>
                </div>

                <div class="form-group">
                    <label>Category</label>

                    <select name="categoryId" required>
                        <option value="">Select Category</option>

                        <%
                            if(categoryList != null){
                                for(Category c : categoryList){
                        %>
                            <option value="<%= c.getCategoryId() %>">
                                <%= c.getCategoryName() %>
                            </option>
                        <%
                                }
                            }
                        %>
                    </select>
                </div>

                <div class="form-group">
                    <label>Unit Price</label>
                    <input type="number" step="0.01" name="unitPrice" required>
                </div>

                <div class="form-group">
                    <label>Cost Price</label>
                    <input type="number" step="0.01" name="costPrice" required>
                </div>

                <div class="form-group">
                    <label>Quantity</label>
                    <input type="number" name="quantity" required>
                </div>

                <div class="form-group">
                    <label>Reorder Level</label>
                    <input type="number" name="reorderLevel" required>
                </div>

                <div class="form-group">
                    <label>Expiry Date</label>
                    <input type="date" name="expiryDate">
                </div>

                <div class="form-group">
                    <label>Status</label>
                    <select name="status">
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="INACTIVE">INACTIVE</option>
                    </select>
                </div>

                <a href="${pageContext.request.contextPath}/ProductServlet?action=list"
                   class="btn btn-secondary">
                    Back
                </a>

                <button type="submit" class="btn btn-primary">
                    Save Product
                </button>

            </form>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

</body>
</html>