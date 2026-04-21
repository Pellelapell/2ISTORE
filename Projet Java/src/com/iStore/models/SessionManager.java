package com.iStore.models;

public class SessionManager {

    private static String currentUserEmail;
    private static String currentUserRole;
    private static int currentUserId;


    public SessionManager() {
    }

    public static String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public static void setCurrentUserEmail(String currentUserEmail) {
        SessionManager.currentUserEmail = currentUserEmail;
    }

    public static String getCurrentUserRole() {
        return currentUserRole;
    }

    public static void setCurrentUserRole(String currentUserRole) {
        SessionManager.currentUserRole = currentUserRole;
    }

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(int currentUserId) {
        SessionManager.currentUserId = currentUserId;
    }

    public static void setCurrentUser(String email, String role, int id) {
        currentUserEmail = email;
        currentUserRole = role;
        currentUserId = id;
    }

    public static void clearSession() {
        currentUserEmail = null;
        currentUserRole = null;
        currentUserId = 0;
    }

    @Override
    public String toString() {
        return "SessionManager{}";
    }
}
