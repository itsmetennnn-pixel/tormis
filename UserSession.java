package jhin;

public class UserSession {

    private static int userId;
    private static String username;
    private static String role;

    public static void login(int id, String user, String userRole) {
        userId = id;
        username = user;
        role = userRole;
    }

    public static void logout() {
        userId = -1;
        username = null;
        role = null;
    }

    public static int getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }

    public static boolean isLoggedIn() {
        return username != null;
    }

    public static boolean isAdmin() {
        return "Administrator".equalsIgnoreCase(role);
    }

    public static boolean isManager() {
        return "Manager".equalsIgnoreCase(role);
    }

    public static boolean isCashier() {
        return "Cashier".equalsIgnoreCase(role);
    }
}