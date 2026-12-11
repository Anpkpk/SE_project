package dao;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Base class of all DAOs.
 * Each DAO operation borrows a connection from {@link ConnectionPool} and closes it with try-with-resources.
 * Several operations can share one connection/transaction on the current thread with
 * {@link #beginTransaction()} ... {@link #commitTransaction()} / {@link #rollbackTransaction()}.
 */
public class DAO {
    private static final ThreadLocal<Connection> TRANSACTION = new ThreadLocal<Connection>();

    public DAO() {
    }

    /**
     * Get a connection for one DAO operation. Always close it (try-with-resources):
     * a pooled connection goes back to the pool, a transaction-bound one stays open.
     */
    protected Connection getConnection() throws SQLException {
        Connection bound = TRANSACTION.get();
        if (bound != null) {
            return nonClosing(bound);
        }
        return ConnectionPool.getConnection();
    }

    /**
     * Start a transaction bound to the current thread; DAO calls on this thread join it until commit/rollback.
     */
    public static void beginTransaction() {
        if (TRANSACTION.get() != null) {
            throw new IllegalStateException("A transaction is already active on this thread");
        }
        Connection con = null;
        try {
            con = ConnectionPool.getConnection();
            con.setAutoCommit(false);
            TRANSACTION.set(con);
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException ignored) {
                }
            }
            throw new DataAccessException("Cannot start transaction", e);
        }
    }

    public static void commitTransaction() {
        endTransaction(true);
    }

    public static void rollbackTransaction() {
        endTransaction(false);
    }

    /**
     * Connection of the transaction active on the current thread (closing it is a no-op), or null.
     */
    public static Connection currentTransactionConnection() {
        Connection bound = TRANSACTION.get();
        return bound != null ? nonClosing(bound) : null;
    }

    private static void endTransaction(boolean commit) {
        Connection con = TRANSACTION.get();
        if (con == null) {
            throw new IllegalStateException("No active transaction on this thread");
        }
        TRANSACTION.remove();
        try {
            if (commit) {
                con.commit();
            } else {
                con.rollback();
            }
            con.setAutoCommit(true);
        } catch (SQLException e) {
            throw new DataAccessException(commit ? "Commit failed" : "Rollback failed", e);
        } finally {
            try {
                con.close();
            } catch (SQLException ignored) {
                // connection is discarded by the pool
            }
        }
    }

    private static Connection nonClosing(Connection target) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class }, (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        return null;
                    }
                    try {
                        return method.invoke(target, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
