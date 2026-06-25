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
    <title>Category Management</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/style.css">

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/assets/css/category.css">
</head>

<body>

<%@ include file="/includes/sidebar.jsp" %>

<div class="main">

    <%@ include file="/includes/header.jsp" %>

    <div class="content">

        <div class="page-header">

            <h2>Category Management</h2>
            <%@ include file="/includes/messages.jsp" %>

            <div>
                <a href="<%= request.getContextPath() %>/DashboardServlet"
                   class="btn btn-dashboard">
                    Dashboard
                </a>

                <a href="<%= request.getContextPath() %>/CategoryServlet?action=add"
                   class="btn btn-add">
                    Add Category
                </a>
            </div>

        </div>

        <div class="card">

            <table>

                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Category Name</th>
                        <th>Description</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>

                    <%
                        if(categoryList != null && !categoryList.isEmpty()){

                            for(Category category : categoryList){

                                String editUrl =
                                        request.getContextPath()
                                        + "/CategoryServlet?action=edit&id="
                                        + category.getCategoryId();

                                String deleteUrl =
                                        request.getContextPath()
                                        + "/CategoryServlet?action=delete&id="
                                        + category.getCategoryId();
                    %>

                    <tr>

                        <td>
                            <%= category.getCategoryId() %>
                        </td>

                        <td>
                            <%= category.getCategoryName() %>
                        </td>

                        <td>
                            <%= category.getDescription() == null ? "" : category.getDescription() %>
                        </td>

                        <td>
                            <%
                                if("ACTIVE".equals(category.getStatus())){
                            %>

                                <span class="active">
                                    ACTIVE
                                </span>

                            <%
                                }else{
                            %>

                                <span class="inactive">
                                    INACTIVE
                                </span>

                            <%
                                }
                            %>
                        </td>

                        <td>

                            <a href="<%= editUrl %>"
                               class="btn btn-edit">
                                Edit
                            </a>

                            <a href="<%= deleteUrl %>"
                               class="btn btn-delete"
                               onclick="return confirm('Are you sure you want to delete this category?');">
                                Delete
                            </a>

                        </td>

                    </tr>

                    <%
                            }

                        }else{
                    %>

                    <tr>
                        <td colspan="5" class="no-data">
                            No categories found.
                        </td>
                    </tr>

                    <%
                        }
                    %>

                </tbody>

            </table>

        </div>

    </div>

    <%@ include file="/includes/footer.jsp" %>

</div>

</body>
</html>