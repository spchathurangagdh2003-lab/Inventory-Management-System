<%
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");

    String sessionError = null;
    String sessionSuccess = null;

    if (session != null) {
        sessionError = (String) session.getAttribute("error");
        sessionSuccess = (String) session.getAttribute("success");

        session.removeAttribute("error");
        session.removeAttribute("success");
    }

    if (error != null) {
%>
    <div class="error-msg">
        <%= error %>
    </div>
<%
    }

    if (success != null) {
%>
    <div class="success-msg">
        <%= success %>
    </div>
<%
    }

    if (sessionError != null) {
%>
    <div class="error-msg">
        <%= sessionError %>
    </div>
<%
    }

    if (sessionSuccess != null) {
%>
    <div class="success-msg">
        <%= sessionSuccess %>
    </div>
<%
    }
%>