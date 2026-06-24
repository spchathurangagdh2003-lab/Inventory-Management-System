<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.aiinventory.model.Sale"%>
<%@page import="com.aiinventory.model.SaleItem"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Sale sale = (Sale) request.getAttribute("sale");
    List<SaleItem> itemList =
            (List<SaleItem>) request.getAttribute("itemList");

    if(sale == null){
        response.sendRedirect(request.getContextPath()
                + "/SaleServlet?action=list");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Invoice</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<div class="invoice-box">

    <div class="invoice-header">
        <h2>AI Inventory Management System</h2>
        <p>Sales Invoice</p>
    </div>

    <div class="invoice-info">

        <div>
            <p><strong>Invoice No:</strong> <%= sale.getInvoiceNo() %></p>
            <p><strong>Date:</strong> <%= sale.getSaleDate() %></p>
        </div>

        <div>
            <p><strong>Cashier:</strong> <%= sale.getCreatedByName() == null ? "" : sale.getCreatedByName() %></p>
        </div>

    </div>

    <table>
        <thead>
            <tr>
                <th>Product ID</th>
                <th>Product Name</th>
                <th>Qty</th>
                <th>Unit Price</th>
                <th>Total</th>
            </tr>
        </thead>

        <tbody>

            <%
                if(itemList != null && !itemList.isEmpty()){

                    for(SaleItem item : itemList){
            %>

            <tr>
                <td><%= item.getProductId() %></td>
                <td><%= item.getProductName() %></td>
                <td><%= item.getQuantity() %></td>
                <td>Rs. <%= item.getUnitPrice() %></td>
                <td>Rs. <%= item.getTotalPrice() %></td>
            </tr>

            <%
                    }

                }else{
            %>

            <tr>
                <td colspan="5" class="no-data">
                    No invoice items found.
                </td>
            </tr>

            <%
                }
            %>

        </tbody>
    </table>

    <div class="invoice-total">
        <p><strong>Total Amount:</strong> Rs. <%= sale.getTotalAmount() %></p>
        <p><strong>Discount:</strong> Rs. <%= sale.getDiscount() %></p>
        <p><strong>Net Amount:</strong> Rs. <%= sale.getNetAmount() %></p>
    </div>

    <p class="thank-you">
        Thank you for your purchase!
    </p>

</div>

<div class="invoice-btn-area">
    <a href="<%= request.getContextPath() %>/SaleServlet?action=list"
       class="btn btn-secondary">
        Back to Sales
    </a>

    <button onclick="window.print()"
            class="btn btn-success">
        Print Invoice
    </button>
</div>

</body>
</html>