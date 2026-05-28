package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/restaurant_reservation"
                    + "?serverTimezone=Asia/Taipei&characterEncoding=utf8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    private DBUtil() {
    }

    public static void configure(String newUrl, String newUser, String newPassword) {
        url = isBlank(newUrl) ? DEFAULT_URL : newUrl.trim();
        user = isBlank(newUser) ? DEFAULT_USER : newUser.trim();
        password = newPassword == null ? DEFAULT_PASSWORD : newPassword;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static String getDefaultUrl() {
        return DEFAULT_URL;
    }

    public static String getDefaultUser() {
        return DEFAULT_USER;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
