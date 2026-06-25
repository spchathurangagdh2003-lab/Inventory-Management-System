<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add Category</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="card">

            <h2>Add New Category</h2>

            <form action="<%= request.getContextPath() %>/CategoryServlet"
                  method="post">

                <input type="hidden" name="action" value="insert">

                <div class="form-group">
    <label>Category Name</label>

    <select name="categoryName"
            id="categoryName"
            onchange="toggleCustomCategory()"
            required>

        <option value="">-- Select Category --</option>
        <option value="Electronics">Electronics</option>
        <option value="Computers">Computers</option>
        <option value="Mobile Phones">Mobile Phones</option>
        <option value="Accessories">Accessories</option>
        <option value="Stationery">Stationery</option>
        <option value="Office Supplies">Office Supplies</option>
        <option value="Books">Books</option>
        <option value="Groceries">Groceries</option>
        <option value="Beverages">Beverages</option>
        <option value="Snacks">Snacks</option>
        <option value="Bakery">Bakery</option>
        <option value="Dairy Products">Dairy Products</option>
        <option value="Frozen Food">Frozen Food</option>
        <option value="Household Items">Household Items</option>
        <option value="Cleaning Products">Cleaning Products</option>
        <option value="Personal Care">Personal Care</option>
        <option value="Health & Beauty">Health & Beauty</option>
        <option value="Clothing">Clothing</option>
        <option value="Sports & Fitness">Sports & Fitness</option>
        <option value="Toys & Games">Toys & Games</option>
        <option value="Pet Supplies">Pet Supplies</option>
        <option value="Other">Other</option>

    </select>
</div>

<div class="form-group"
     id="customCategoryDiv"
     style="display:none;">

    <label>Custom Category</label>

    <input type="text"
           name="customCategory"
           placeholder="Enter category name">
</div>

<script>
function toggleCustomCategory() {
    var category =
            document.getElementById("categoryName").value;

    var div =
            document.getElementById("customCategoryDiv");

    if (category === "Other") {
        div.style.display = "block";
    } else {
        div.style.display = "none";
    }
}
</script>

        <div class="form-group">
                    <label>Description</label>

                    <textarea name="description"
                              rows="4"></textarea>
                </div>

                <div class="form-group">
                    <label>Status</label>

                    <select name="status" required>
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="INACTIVE">INACTIVE</option>
                    </select>
                </div>

                <div class="button-group">

                    <a href="<%= request.getContextPath() %>/CategoryServlet?action=list"
                       class="back-btn">
                        Back
                    </a>

                    <button type="submit" class="btn">
                        Save Category
                    </button>

                </div>

            </form>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

</body>
</html>