package test.unit;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Assert;
import dao.DAO;

/**
 * Shared test utilities for DAO unit tests:
 * - Automatic transaction rollback wrapper for mutating tests
 * - Concise date builder helper
 */
public abstract class DaoTestSupport {

    @FunctionalInterface
    protected interface TransactionalAction {
        void execute() throws Exception;
    }

    /**
     * Execute a mutating DAO test inside an uncommitted transaction and always roll back afterward.
     */
    protected void runInRollbackTransaction(TransactionalAction action) {
        try {
            DAO.beginTransaction();
        } catch (Exception e) {
            Assert.fail("Cannot open a database transaction. Check that MySQL is running and "
                    + "config/db.properties is valid: " + e.getMessage());
        }
        try {
            action.execute();
        } catch (AssertionError ae) {
            throw ae;
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail(e.getMessage());
        } finally {
            DAO.rollbackTransaction();
        }
    }

    /**
     * Connection of the transaction opened by {@link #runInRollbackTransaction}, for direct SQL in tests.
     */
    protected Connection connection() {
        Connection con = DAO.currentTransactionConnection();
        Assert.assertNotNull("connection() must be called inside runInRollbackTransaction", con);
        return con;
    }

    /**
     * Build a LocalDateTime at 00:00:00.
     *
     * @param year  full year (e.g. 2020)
     * @param month month of year (1-12)
     * @param day   day of month (1-31)
     */
    protected LocalDateTime date(int year, int month, int day) {
        return LocalDate.of(year, month, day).atStartOfDay();
    }

    protected LocalDateTime dateTime(int year, int month, int day, int hour, int minute) {
        return LocalDateTime.of(year, month, day, hour, minute);
    }

    protected void assertMoneyEquals(BigDecimal expected, BigDecimal actual) {
        Assert.assertNotNull("Monetary value should not be null", actual);
        Assert.assertEquals("Expected " + expected + " but was " + actual,
                0, expected.compareTo(actual));
    }
}
