<%@page contentType="text/html" pageEncoding="UTF-8"%>

<style>

.footer{
    background:#ffffff;
    padding:15px 25px;
    margin-top:20px;
    text-align:center;
    color:#6b7280;
    border-top:1px solid #e5e7eb;
    box-shadow:0 -1px 5px rgba(0,0,0,0.05);
}

.footer strong{
    color:#1f2937;
}

</style>

<div class="footer">

    <p>
        © <%= java.time.Year.now().getValue() %>
        <strong>AI Inventory Management System</strong>
        | Developed using JSP, Servlets, MySQL & AI
    </p>

</div>