package dao;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DAO {
    public static Connection con;

    public DAO() {
        try {
            if (con == null || con.isClosed()) {
                Properties props = loadDbProperties();
                String dbUrl = System.getProperty("db.url",
                        props.getProperty("db.url",
                                "jdbc:mysql://localhost:3306/hotel?autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh"));
                String dbUser = System.getProperty("db.user",
                        props.getProperty("db.user", "root"));
                String dbPass = System.getProperty("db.password",
                        props.getProperty("db.password", ""));
                String dbClass = System.getProperty("db.driver",
                        props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));

                try {
                    Class.forName(dbClass);
                } catch (ClassNotFoundException ex) {
                    // Fallback to legacy MySQL Connector/J 5.x driver class
                    Class.forName("com.mysql.jdbc.Driver");
                }
                con = DriverManager.getConnection(dbUrl, dbUser, dbPass);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Properties loadDbProperties() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("config/db.properties")) {
            props.load(in);
        } catch (Exception ignored) {
            // Fall back to default properties if config/db.properties is not present
        }
        return props;
    }
}
