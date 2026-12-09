package dao;

/**
 * Thrown when a database operation fails for a technical reason (connection lost, SQL error, ...).
 * Lets the UI tell a database failure apart from an empty result or a rejected business rule.
 */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
