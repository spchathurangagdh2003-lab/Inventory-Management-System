<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.aiinventory.model.Category"%>

<%
    if(session.getAttribute("loggedUser") == null){
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Category category =
            (Category) request.getAttribute("category");

    if(category == null){
        response.sendRedirect(request.getContextPath()
                + "/CategoryServlet?action=list");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Category</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="card">

            <h2>Edit Category</h2>
            <%@ include file="/includes/messages.jsp" %>

            <form action="<%= request.getContextPath() %>/CategoryServlet"
                  method="post">

                <input type="hidden"
                       name="action"
                       value="update">

                <input type="hidden"
                       name="categoryId"
                       value="<%= category.getCategoryId() %>">

                <div class="form-group">
                    <label>Category Name</label>

                    <input type="text"
                           name="categoryName"
                           value="<%= category.getCategoryName() %>"
                           required>
                </div>

                <div class="form-group">
                    <label>Description</label>

                    <textarea name="description"
                              rows="4"><%= category.getDescription() == null ? "" : category.getDescription() %></textarea>
                </div>

                <div class="form-group">
                    <label>Status</label>

                    <select name="status">

                        <option value="ACTIVE"
                            <%= "ACTIVE".equals(category.getStatus()) ? "selected" : "" %>>
                            ACTIVE
                        </option>

                        <option value="INACTIVE"
                            <%= "INACTIVE".equals(category.getStatus()) ? "selected" : "" %>>
                            INACTIVE
                        </option>

                    </select>
                </div>

                <a href="<%= request.getContextPath() %>/CategoryServlet?action=list"
                   class="btn back-btn">
                    Back
                </a>

                <button type="submit"
                        class="btn btn-primary">
                    Update Category
                </button>

            </form>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

</body>
</html>