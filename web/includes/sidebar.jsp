<%@page contentType="text/html" pageEncoding="UTF-8"%>

<div class="sidebar">

    <div class="logo">

        <img src="${pageContext.request.contextPath}/assets/images/logo.png"
             alt="Logo"
             class="logo-img">

        <h3>AI Inventory</h3>
        <p>Management System</p>

    </div>

    <div class="menu">

        <span class="menu-title">MAIN MENU</span>

        <a href="${pageContext.request.contextPath}/DashboardServlet">
            📊 Dashboard
        </a>

        <a href="${pageContext.request.contextPath}/ProductServlet?action=list">
            📦 Products
        </a>

        <a href="${pageContext.request.contextPath}/CategoryServlet?action=list">
            🏷 Categories
        </a>

        <a href="${pageContext.request.contextPath}/InventoryServlet?action=list">
            📋 Inventory
        </a>

        <a href="${pageContext.request.contextPath}/SaleServlet?action=new">
            💰 Sales
        </a>

        <a href="${pageContext.request.contextPath}/ReportServlet">
            📈 Reports
        </a>

        <span class="menu-title">ARTIFICIAL INTELLIGENCE</span>

        <a href="${pageContext.request.contextPath}/AIInsightServlet?action=dashboard">
            🤖 AI Dashboard
        </a>

        <a href="${pageContext.request.contextPath}/AIInsightServlet?action=restock">
            📦 Restock Prediction
        </a>

        <a href="${pageContext.request.contextPath}/AIInsightServlet?action=productAnalysis">
            🚀 Product Analysis
        </a>

        <a href="${pageContext.request.contextPath}/AIInsightServlet?action=salesTrend">
            📈 Sales Trend
        </a>

        <a href="${pageContext.request.contextPath}/AIInsightServlet?action=alerts">
            🚨 AI Alerts
        </a>

        <a href="${pageContext.request.contextPath}/AIInsightServlet?action=deadStock">
            🛑 Dead Stock
        </a>

        <span class="menu-title">ACCOUNT</span>

        <a class="logout-btn"
           href="${pageContext.request.contextPath}/logout">
            🚪 Logout
        </a>

    </div>

</div>