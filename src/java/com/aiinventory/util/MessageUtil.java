package com.aiinventory.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class MessageUtil {

    public static void setError(HttpServletRequest request, String message) {
        request.setAttribute("error", message);
    }

    public static void setSuccess(HttpServletRequest request, String message) {
        request.setAttribute("success", message);
    }

    public static void setSessionSuccess(HttpServletRequest request, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("success", message);
    }

    public static void setSessionError(HttpServletRequest request, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("error", message);
    }
}