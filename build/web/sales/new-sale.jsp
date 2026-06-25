<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Sale"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String invoiceNo = (String) request.getAttribute("invoiceNo");
    if(invoiceNo == null){
        invoiceNo = "INV-1001";
    }

    List<Sale> saleList =
            (List<Sale>) request.getAttribute("saleList");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Sales Management</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

<%@ include file="/includes/header.jsp" %>

<div class="content">

<div class="page-header">
    <h2>Sales Management</h2>
    <%@ include file="/includes/messages.jsp" %>

    <a href="<%= request.getContextPath() %>/DashboardServlet"
       class="btn btn-dashboard">
        Dashboard
    </a>
</div>

<div class="card">

<h2>Create New Sale</h2>

<form action="<%= request.getContextPath() %>/SaleServlet" method="post">

<input type="hidden" name="action" value="insert">

<div class="form-group">
    <label>Invoice Number</label>
    <input type="text"
           name="invoiceNo"
           value="<%= invoiceNo %>"
           readonly>
</div>

<table>
    <thead>
        <tr>
            <th>Product ID</th>
            <th>Quantity</th>
            <th>Unit Price</th>
            <th>Total</th>
            <th>Action</th>
        </tr>
    </thead>

    <tbody id="saleItems">

        <tr>
            <td>
                <input type="number"
                       name="productId"
                       required>
            </td>

            <td>
                <input type="number"
                       name="quantity"
                       min="1"
                       value="1"
                       oninput="calculateTotal()"
                       required>
            </td>

            <td>
                <input type="number"
                       name="unitPrice"
                       step="0.01"
                       value="0"
                       oninput="calculateTotal()"
                       required>
            </td>

            <td>
                <input type="text"
                       name="lineTotal"
                       value="0.00"
                       readonly>
            </td>

            <td>
                <button type="button"
                        class="btn btn-delete"
                        onclick="removeRow(this)">
                    Remove
                </button>
            </td>
        </tr>

    </tbody>
</table>

<br>

<button type="button"
        class="btn btn-add"
        onclick="addRow()">
    Add Product
</button>

<br><br>

<div class="form-grid">

    <div class="form-group">
        <label>Total Amount</label>
        <input type="text"
               id="totalAmount"
               value="0.00"
               readonly>
    </div>

    <div class="form-group">
        <label>Discount</label>
        <input type="number"
               step="0.01"
               name="discount"
               id="discount"
               value="0"
               oninput="calculateTotal()">
    </div>

    <div class="form-group">
        <label>Net Amount</label>
        <input type="text"
               id="netAmount"
               value="0.00"
               readonly>
    </div>

</div>

<button type="submit"
        class="btn btn-primary">
    Save Sale
</button>

</form>

</div>

<div class="card">

<h2>Sales History</h2>

<div class="table-container">

<table>
<thead>
<tr>
    <th>ID</th>
    <th>Invoice</th>
    <th>Date</th>
    <th>Total</th>
    <th>Discount</th>
    <th>Net Amount</th>
    <th>Created By</th>
    <th>Invoice</th>
</tr>
</thead>

<tbody>

<%
    if(saleList != null && !saleList.isEmpty()){

        for(Sale sale : saleList){

            String invoiceUrl =
                    request.getContextPath()
                    + "/SaleServlet?action=invoice&id="
                    + sale.getSaleId();
%>

<tr>
    <td><%= sale.getSaleId() %></td>
    <td><%= sale.getInvoiceNo() %></td>
    <td><%= sale.getSaleDate() %></td>
    <td><%= sale.getTotalAmount() %></td>
    <td><%= sale.getDiscount() %></td>
    <td><%= sale.getNetAmount() %></td>
    <td><%= sale.getCreatedByName() == null ? "" : sale.getCreatedByName() %></td>
    <td>
        <a href="<%= invoiceUrl %>"
           class="btn btn-primary">
            View
        </a>
    </td>
</tr>

<%
        }

    }else{
%>

<tr>
    <td colspan="8" class="no-data">
        No sales found.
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

<script>
function addRow(){

    let row = `
        <tr>
            <td>
                <input type="number"
                       name="productId"
                       required>
            </td>

            <td>
                <input type="number"
                       name="quantity"
                       min="1"
                       value="1"
                       oninput="calculateTotal()"
                       required>
            </td>

            <td>
                <input type="number"
                       name="unitPrice"
                       step="0.01"
                       value="0"
                       oninput="calculateTotal()"
                       required>
            </td>

            <td>
                <input type="text"
                       name="lineTotal"
                       value="0.00"
                       readonly>
            </td>

            <td>
                <button type="button"
                        class="btn btn-delete"
                        onclick="removeRow(this)">
                    Remove
                </button>
            </td>
        </tr>
    `;

    document.getElementById("saleItems")
            .insertAdjacentHTML("beforeend", row);
}

function removeRow(button){
    let rows = document.querySelectorAll("#saleItems tr");

    if(rows.length > 1){
        button.closest("tr").remove();
        calculateTotal();
    }
}

function calculateTotal(){

    let rows = document.querySelectorAll("#saleItems tr");
    let totalAmount = 0;

    rows.forEach(function(row){

        let quantity =
            parseFloat(row.querySelector('input[name="quantity"]').value) || 0;

        let unitPrice =
            parseFloat(row.querySelector('input[name="unitPrice"]').value) || 0;

        let lineTotal = quantity * unitPrice;

        row.querySelector('input[name="lineTotal"]').value =
            lineTotal.toFixed(2);

        totalAmount += lineTotal;
    });

    let discount =
        parseFloat(document.getElementById("discount").value) || 0;

    let netAmount = totalAmount - discount;

    document.getElementById("totalAmount").value =
        totalAmount.toFixed(2);

    document.getElementById("netAmount").value =
        netAmount.toFixed(2);
}
</script>

</body>
</html>