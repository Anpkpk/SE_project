package test.unit;

import java.math.BigDecimal;
import java.util.ArrayList;
import org.junit.Assert;
import org.junit.Test;
import dao.BillDAO;
import model.Bill;
import model.Booking;
import model.User;

public class BillDaoTest extends DaoTestSupport {
    private BillDAO bd = new BillDAO();

    @Test
    public void testGetBillByBookingStandard() {
        ArrayList<Bill> bills = bd.getBillByBooking(1);
        Assert.assertNotNull(bills);
        Assert.assertEquals(1, bills.size());
        assertMoneyEquals(new BigDecimal("420"), bills.get(0).getAmount());
    }

    @Test
    public void testGetBillByBookingException() {
        ArrayList<Bill> bills = bd.getBillByBooking(9999);
        Assert.assertNotNull(bills);
        Assert.assertEquals(0, bills.size());
    }

    @Test
    public void testAddBill() {
        Booking booking = new Booking();
        booking.setId(2);
        User creator = new User();
        creator.setId(2);

        Bill bill = new Bill(
                date(2020, 5, 10),
                new BigDecimal("950"), "card", "JUnit test bill", creator, booking);

        runInRollbackTransaction(() -> {
            Assert.assertTrue(bd.addBill(bill));
            Assert.assertTrue(bill.getId() > 0);

            ArrayList<Bill> bills = bd.getBillByBooking(2);
            Assert.assertNotNull(bills);
            Assert.assertEquals(1, bills.size());
            assertMoneyEquals(new BigDecimal("950"), bills.get(0).getAmount());
        });
    }

    @Test
    public void testAddBillInvalidBookingReturnsFalse() {
        Booking invalidBooking = new Booking();
        invalidBooking.setId(99999);
        User creator = new User();
        creator.setId(2);
        Bill bill = new Bill(date(2020, 5, 10), new BigDecimal("100"), "cash", "", creator, invalidBooking);
        runInRollbackTransaction(() -> Assert.assertFalse(bd.addBill(bill)));
    }
}
