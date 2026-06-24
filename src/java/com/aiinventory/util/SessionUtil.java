package com.aiinventory.util;

import javax.servlet.http.HttpSession;

public class SessionUtil {

    public static boolean isLoggedIn(HttpSession session) {

        return session != null
                && session.getAttribute("loggedUser") != null;
    }

    public static Object getLoggedUser(HttpSession session) {

        if (session == null) {
            return null;
        }

        return session.getAttribute("loggedUser");
    }

    public static void invalidateSession(HttpSession session) {

        if (session != null) {
            session.invalidate();
        }
    }

    public static boolean isAdmin(HttpSession session) {

        if (!isLoggedIn(session)) {
            return false;
        }

        try {

            Object role =
                    session.getAttribute("userRole");

            return role != null
                    && role.toString().equals("ADMIN");

        } catch (Exception e) {

            return false;
        }
    }
}