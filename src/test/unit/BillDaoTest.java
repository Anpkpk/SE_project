package test.unit;

import java.util.ArrayList;
import java.util.Calendar;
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
        Assert.assertEquals(420f, bills.get(0).getAmount(), 0.00001f);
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
                date(2020, Calendar.MAY, 10),
                950f, "card", "JUnit test bill", creator, booking);

        runInRollbackTransaction(() -> {
            Assert.assertTrue(bd.addBill(bill));
            Assert.assertTrue(bill.getId() > 0);

            ArrayList<Bill> bills = bd.getBillByBooking(2);
            Assert.assertNotNull(bills);
            Assert.assertEquals(1, bills.size());
            Assert.assertEquals(950f, bills.get(0).getAmount(), 0.00001f);
        });
    }
}
