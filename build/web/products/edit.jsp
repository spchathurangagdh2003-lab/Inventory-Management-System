<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Product"%>
<%@page import="com.aiinventory.model.Category"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Product product = (Product) request.getAttribute("product");
    List<Category> categoryList =
            (List<Category>) request.getAttribute("categoryList");

    if(product == null){
        response.sendRedirect(request.getContextPath() + "/ProductServlet?action=list");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Product</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">

</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="card">

            <h2>Edit Product</h2>
            <%@ include file="/includes/messages.jsp" %>

            <form action="<%= request.getContextPath() %>/ProductServlet"
                  method="post">

                <input type="hidden" name="action" value="update">

                <input type="hidden"
                       name="productId"
                       value="<%= product.getProductId() %>">

                <div class="form-group">
                    <label>Product Code</label>
                    <input type="text"
                           name="productCode"
                           value="<%= product.getProductCode() %>"
                           readonly>
                </div>

                <div class="form-group">
                    <label>Product Name</label>
                    <input type="text"
                           name="productName"
                           value="<%= product.getProductName() %>"
                           required>
                </div>

                <div class="form-group">
                    <label>Category</label>

                    <select name="categoryId" required>
                        <option value="">-- Select Category --</option>

                        <%
                            if(categoryList != null){
                                for(Category category : categoryList){
                        %>
                            <option value="<%= category.getCategoryId() %>"
                                <%= product.getCategoryId() == category.getCategoryId()
                                        ? "selected" : "" %>>
                                <%= category.getCategoryName() %>
                            </option>
                        <%
                                }
                            }
                        %>
                    </select>
                </div>

                <div class="form-group">
                    <label>Unit Price</label>
                    <input type="number"
                           step="0.01"
                           name="unitPrice"
                           value="<%= product.getUnitPrice() %>"
                           required>
                </div>

                <div class="form-group">
                    <label>Cost Price</label>
                    <input type="number"
                           step="0.01"
                           name="costPrice"
                           value="<%= product.getCostPrice() %>"
                           required>
                </div>

                <div class="form-group">
                    <label>Quantity</label>
                    <input type="number"
                           name="quantity"
                           value="<%= product.getQuantity() %>"
                           required>
                </div>

                <div class="form-group">
                    <label>Reorder Level</label>
                    <input type="number"
                           name="reorderLevel"
                           value="<%= product.getReorderLevel() %>"
                           required>
                </div>

                <div class="form-group">
                    <label>Expiry Date</label>
                    <input type="date"
                           name="expiryDate"
                           value="<%= product.getExpiryDate() == null 
                                   ? "" 
                                   : product.getExpiryDate() %>">
                </div>

                <div class="form-group">
                    <label>Status</label>

                    <select name="status" required>
                        <option value="ACTIVE"
                            <%= "ACTIVE".equals(product.getStatus()) ? "selected" : "" %>>
                            ACTIVE
                        </option>

                        <option value="INACTIVE"
                            <%= "INACTIVE".equals(product.getStatus()) ? "selected" : "" %>>
                            INACTIVE
                        </option>
                    </select>
                </div>

                <a href="<%= request.getContextPath() %>/ProductServlet?action=list"
                   class="back-btn">
                    Back
                </a>

                <button type="submit" class="btn">
                    Update Product
                </button>

            </form>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

</body>
</html>