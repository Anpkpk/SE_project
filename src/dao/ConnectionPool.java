package dao;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Application-wide HikariCP connection pool.
 * Configuration is read from system properties first, then config/db.properties, then defaults.
 */
public final class ConnectionPool {
    private static final Logger LOG = LoggerFactory.getLogger(ConnectionPool.class);
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/hotel?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh";

    private static volatile HikariDataSource dataSource;

    private ConnectionPool() {
    }

    /**
     * Borrow a connection from the pool. The caller must close it to return it to the pool.
     */
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    private static HikariDataSource getDataSource() {
        HikariDataSource ds = dataSource;
        if (ds == null) {
            synchronized (ConnectionPool.class) {
                ds = dataSource;
                if (ds == null) {
                    ds = createDataSource();
                    dataSource = ds;
                }
            }
        }
        return ds;
    }

    private static HikariDataSource createDataSource() {
        Properties props = loadDbProperties();
        HikariConfig config = new HikariConfig();
        config.setPoolName("hotel-pool");
        config.setJdbcUrl(property(props, "db.url", DEFAULT_URL));
        config.setUsername(property(props, "db.user", "root"));
        config.setPassword(property(props, "db.password", ""));
        config.setDriverClassName(property(props, "db.driver", "com.mysql.cj.jdbc.Driver"));
        config.setMaximumPoolSize(Integer.parseInt(property(props, "db.pool.maxSize", "10")));
        config.setMinimumIdle(Integer.parseInt(property(props, "db.pool.minIdle", "1")));
        config.setConnectionTimeout(Long.parseLong(property(props, "db.pool.connectionTimeoutMs", "5000")));
        // Do not fail at startup if MySQL is down: the error surfaces on the first getConnection() instead.
        config.setInitializationFailTimeout(-1);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        LOG.info("Initializing connection pool for {}", config.getJdbcUrl());
        HikariDataSource ds = new HikariDataSource(config);
        Runtime.getRuntime().addShutdownHook(new Thread(ds::close, "hotel-pool-shutdown"));
        return ds;
    }

    private static String property(Properties props, String key, String defaultValue) {
        String sysVal = System.getProperty(key);
        if (sysVal != null) {
            return sysVal;
        }
        String envKey = key.toUpperCase().replace('.', '_');
        String envVal = System.getenv(envKey);
        if (envVal != null) {
            return envVal;
        }
        return props.getProperty(key, defaultValue);
    }

    private static Properties loadDbProperties() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("config/db.properties")) {
            props.load(in);
        } catch (Exception e) {
            LOG.warn("config/db.properties not found or unreadable, using defaults/system properties");
        }
        // Optional per-machine override (gitignored) so local credentials are never committed
        try (InputStream localIn = new FileInputStream("config/db.local.properties")) {
            props.load(localIn);
            LOG.info("Loaded local database overrides from config/db.local.properties");
        } catch (Exception ignored) {
            // Local override file is optional
        }
        return props;
    }
}
