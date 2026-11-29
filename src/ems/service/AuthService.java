package ems.service;

/**
 * Checks the one built-in account. No files, no GUI.
 */
public class AuthService {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    /** true only if both values match exactly. Null-safe. Nothing is trimmed. */
    public boolean authenticate(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }
}
