package test.unit;

import java.sql.Connection;
import java.util.Date;
import java.util.GregorianCalendar;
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
        Connection con = DAO.con;
        Assert.assertNotNull(
                "Database connection (DAO.con) is null. Check that MySQL is running and config/db.properties is valid.",
                con);
        try {
            con.setAutoCommit(false);
            action.execute();
        } catch (AssertionError ae) {
            throw ae;
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail(e.getMessage());
        } finally {
            try {
                if (!con.getAutoCommit()) {
                    con.rollback();
                    con.setAutoCommit(true);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Build a java.util.Date at 00:00:00 local time.
     *
     * @param year  full year (e.g. 2020)
     * @param month Calendar month constant (e.g. Calendar.MAY)
     * @param day   day of month (1-31)
     */
    protected Date date(int year, int month, int day) {
        return new GregorianCalendar(year, month, day).getTime();
    }
}
