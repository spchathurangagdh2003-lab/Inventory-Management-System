<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Inventory"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Inventory> inventoryList =
            (List<Inventory>) request.getAttribute("inventoryList");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Inventory Management</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="page-header">
            <h2>Inventory / Stock Management</h2>

            <a href="<%= request.getContextPath() %>/DashboardServlet"
               class="btn btn-dashboard">
                Dashboard
            </a>
        </div>

        <div class="card">

            <p class="page-subtitle">
                Use product code like PRD001, PRD002 to add, reduce or adjust stock.
            </p>

            <form action="<%= request.getContextPath() %>/InventoryServlet"
                  method="post">

                <input type="hidden" name="action" value="save">

                <div class="form-grid">

                    <div class="form-group">
                        <label>Product Code</label>
                        <input type="text"
                               name="productCode"
                               placeholder="Enter Product Code (PRD001)"
                               required>
                    </div>

                    <div class="form-group">
                        <label>Movement Type</label>
                        <select name="movementType" required>
                            <option value="IN">Stock In</option>
                            <option value="OUT">Stock Out</option>
                            <option value="ADJUST">Adjust Stock</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label>Quantity</label>
                        <input type="number"
                               name="quantity"
                               placeholder="Enter Quantity"
                               min="1"
                               required>
                    </div>

                    <div class="form-group">
                        <label>Note</label>
                        <input type="text"
                               name="note"
                               placeholder="Example: New stock added">
                    </div>

                </div>

                <button type="submit"
                        class="btn btn-primary">
                    Save Stock Movement
                </button>

            </form>

        </div>

        <div class="card">

            <h3>Stock Movement History</h3>

            <div class="table-container">

                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Product Code</th>
                            <th>Product Name</th>
                            <th>Movement Type</th>
                            <th>Quantity</th>
                            <th>Note</th>
                            <th>Date</th>
                        </tr>
                    </thead>

                    <tbody>

                        <%
                            if(inventoryList != null && !inventoryList.isEmpty()){

                                for(Inventory inv : inventoryList){
                        %>

                        <tr>
                            <td><%= inv.getStockId() %></td>
                            <td><%= inv.getProductCode() %></td>
                            <td><%= inv.getProductName() %></td>

                            <td>
                                <%
                                    if("IN".equals(inv.getMovementType())){
                                %>
                                    <span class="badge badge-active">IN</span>
                                <%
                                    } else if("OUT".equals(inv.getMovementType())){
                                %>
                                    <span class="badge badge-inactive">OUT</span>
                                <%
                                    } else {
                                %>
                                    <span class="badge badge-warning">ADJUST</span>
                                <%
                                    }
                                %>
                            </td>

                            <td><%= inv.getQuantity() %></td>
                            <td><%= inv.getNote() == null ? "" : inv.getNote() %></td>
                            <td><%= inv.getMovementDate() %></td>
                        </tr>

                        <%
                                }

                            } else {
                        %>

                        <tr>
                            <td colspan="7" class="no-data">
                                No stock movements found.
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