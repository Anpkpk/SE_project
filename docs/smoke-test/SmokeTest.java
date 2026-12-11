import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import model.User;
import view.common.DatePickerField;
import view.common.ThemeManager;
import view.user.LoginFrm;

/** Drives the real Swing forms like a user would; logs each step under the "SMOKE" logger. */
public class SmokeTest {
    static final Logger LOG = LoggerFactory.getLogger("SMOKE");
    static File shots;
    static int shotNo = 0;
    static int pass = 0, fail = 0;

    public static void main(String[] args) throws Exception {
        shots = new File(args.length > 1 ? args[1] : "screens");
        shots.mkdirs();
        ThemeManager.install();
        try {
            if (args.length > 0 && args[0].equals("dbdown")) {
                dbDown();
            } else {
                full();
            }
        } catch (Exception e) {
            fail++;
            LOG.error("=== {} ABORTED", currentStep, e);
        }
        LOG.info("SUMMARY: {} PASS, {} FAIL", pass, fail);
        System.exit(fail == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ scenarios
    static void full() throws Exception {
        // SM01 wrong password
        step("SM01", "Login with wrong password is rejected");
        LoginFrm login = onEdt(() -> { LoginFrm f = new LoginFrm(); f.setVisible(true); return f; });
        typeLogin(login, "manager", "wrong-pass");
        click(btn(login, "btnLogin"));
        String msg = closeDialog("SM01-wrong-password");
        check(msg.contains("Incorrect username"), "dialog: " + msg);

        // SM02 manager login
        step("SM02", "Manager login opens ManagerHomeFrm");
        typeLogin(login, "manager", "manager");
        click(btn(login, "btnLogin"));
        JFrame mgrHome = waitFrame("ManagerHomeFrm");
        snap(mgrHome, "SM02-manager-home");
        User manager = (User) get(mgrHome, "user");
        check(manager != null && "manager".equals(manager.getPosition()), "user=" + manager.getUsername());

        // SM03 room statistics
        step("SM03", "Room revenue statistics 01/04/2020 - 31/12/2020");
        click(findButton(mgrHome, "Statistics"));
        JFrame select = waitFrame("SelectStatFrm");
        snap(select, "SM03a-select-report");
        click(btn(select, "btnStat"));
        JFrame roomStat = waitFrame("RoomStatFrm");
        setDate(roomStat, "dpStart", LocalDate.of(2020, 4, 1));
        setDate(roomStat, "dpEnd", LocalDate.of(2020, 12, 31));
        click(btn(roomStat, "btnStat"));
        JTable tblStat = (JTable) get(roomStat, "tblStat");
        waitUntil(() -> tblStat.getRowCount() > 0, "stat rows");
        String topRoom = onEdt(() -> String.valueOf(tblStat.getValueAt(0, 1)));
        String topRevenue = onEdt(() -> String.valueOf(tblStat.getValueAt(0, 6)));
        int statRows = onEdt(tblStat::getRowCount);
        snap(roomStat, "SM03b-room-stat");
        check(statRows == 10, "rows=" + statRows + ", top=" + topRoom + " revenue=" + topRevenue);

        // SM04 reversed range
        step("SM04", "Reversed date range is rejected");
        setDate(roomStat, "dpStart", LocalDate.of(2020, 12, 31));
        setDate(roomStat, "dpEnd", LocalDate.of(2020, 4, 1));
        click(btn(roomStat, "btnStat"));
        msg = closeDialog("SM04-reversed-range");
        check(msg.contains("End date must be after start date"), "dialog: " + msg);

        // SM05 detail matches
        step("SM05", "Room detail total matches the statistics row");
        setDate(roomStat, "dpStart", LocalDate.of(2020, 4, 1));
        setDate(roomStat, "dpEnd", LocalDate.of(2020, 12, 31));
        click(btn(roomStat, "btnStat"));
        waitUntil(() -> tblStat.getRowCount() > 0, "stat rows");
        onEdt(() -> { tblStat.setRowSelectionInterval(0, 0); return null; });
        click(btn(roomStat, "btnViewDetail"));
        JFrame detail = waitFrame("RoomDetailFrm");
        JLabel lblSummary = (JLabel) get(detail, "lblSummary");
        waitUntil(() -> lblSummary.getText() != null && lblSummary.getText().contains("Total Revenue"), "detail summary");
        String summary = onEdt(lblSummary::getText);
        snap(detail, "SM05-room-detail");
        check(summary.endsWith(topRevenue), "summary='" + summary + "' vs stat revenue " + topRevenue);
        closeFrame(detail);

        // SM06 seller login
        step("SM06", "Seller login opens SellerHomeFrm");
        LoginFrm login2 = onEdt(() -> { LoginFrm f = new LoginFrm(); f.setVisible(true); return f; });
        typeLogin(login2, "seller", "seller");
        click(btn(login2, "btnLogin"));
        JFrame sellerHome = waitFrame("SellerHomeFrm");
        snap(sellerHome, "SM06-seller-home");
        User seller = (User) get(sellerHome, "user");
        check("seller".equals(seller.getPosition()), "user=" + seller.getUsername());

        // SM07 free rooms
        step("SM07", "Search free rooms 10/01/2021 - 12/01/2021");
        click(findButton(sellerHome, "Book Room"));
        JFrame free = waitFrame("SearchFreeRoomFrm");
        int freeRooms = searchFree(free, LocalDate.of(2021, 1, 10), LocalDate.of(2021, 1, 12));
        snap(free, "SM07-free-rooms");
        check(freeRooms == 10, "free rooms=" + freeRooms);

        // SM08 two rooms in cart, existing client, sale-off above total
        step("SM08", "Multi-room booking: sale-off above total is rejected");
        addToCart(free, 0);
        JTable freeTbl = (JTable) get(free, "tblRoom");
        onEdt(() -> { freeTbl.setRowSelectionInterval(0, 0); return null; });
        click(btn(free, "btnAddToCart"));
        String dup = closeDialog("SM08-duplicate-room-blocked");
        addToCart(free, 1);
        JTable cart = (JTable) get(free, "tblCart");
        int cartRows = onEdt(cart::getRowCount);
        snap(free, "SM08a-cart-two-rooms");
        click(btn(free, "btnNext"));
        JFrame searchClient = waitFrame("SearchClientFrm");
        pickClient(searchClient, "An");
        JFrame confirm = waitFrame("ConfirmFrm");
        setText(confirm, "txtSaleoff", "999999");
        snap(confirm, "SM08b-saleoff-too-high");
        click(btn(confirm, "btnConfirm"));
        msg = closeDialog("SM08c-saleoff-rejected");
        check(cartRows == 2 && dup.contains("already in your booking cart") && msg.contains("Sale-off cannot exceed total"),
                "duplicate blocked; cart=" + cartRows + ", dialog: " + msg);

        // SM09 valid booking
        step("SM09", "Valid multi-room booking is saved");
        setText(confirm, "txtSaleoff", "10");
        snap(confirm, "SM09a-confirm-valid");
        click(btn(confirm, "btnConfirm"));
        msg = closeDialog("SM09b-booking-saved");
        int bookingA = Integer.parseInt(msg.replaceAll("\\D+", " ").trim().split(" ")[0]);
        waitFrame("SellerHomeFrm");
        check(msg.contains("confirmed successfully"), "dialog: " + msg + " (booking id " + bookingA + ")");

        // SM10 new client with invalid email
        step("SM10", "New client with invalid email is rejected");
        JFrame sellerHome2 = waitFrame("SellerHomeFrm");
        click(findButton(sellerHome2, "Book Room"));
        JFrame free2 = waitFrame("SearchFreeRoomFrm");
        searchFree(free2, LocalDate.of(2021, 1, 10), LocalDate.of(2021, 1, 12));
        addToCart(free2, 0);
        click(btn(free2, "btnNext"));
        JFrame searchClient2 = waitFrame("SearchClientFrm");
        click(btn(searchClient2, "btnAddClient"));
        JFrame addClient = waitFrame("AddClientFrm");
        setText(addClient, "txtName", "Smoke Test Guest");
        setText(addClient, "txtIdCard", "079200001234");
        setText(addClient, "txtTel", "0912345678");
        setText(addClient, "txtEmail", "not-an-email");
        click(btn(addClient, "btnSave"));
        msg = closeDialog("SM10-invalid-email");
        check(msg.contains("Invalid email"), "dialog: " + msg);

        // SM11 valid client, second booking
        step("SM11", "Valid new client is saved and a second booking is created");
        setText(addClient, "txtEmail", "guest@example.com");
        click(btn(addClient, "btnSave"));
        msg = closeDialog("SM11a-client-saved");
        boolean clientOk = msg.contains("Client registered successfully");
        JFrame confirm2 = waitFrame("ConfirmFrm");
        click(btn(confirm2, "btnConfirm"));
        msg = closeDialog("SM11b-second-booking-saved");
        int bookingB = Integer.parseInt(msg.replaceAll("\\D+", " ").trim().split(" ")[0]);
        waitFrame("SellerHomeFrm");
        check(clientOk && msg.contains("confirmed successfully"), "booking id " + bookingB);

        // SM12 check-in
        step("SM12", "Front desk: check in all rooms of booking #" + bookingA);
        JFrame desk = onEdt(() -> {
            JFrame f = new view.booking.ManageBookingFrm(seller, "All", 0);
            f.setVisible(true);
            return f;
        });
        selectBooking(desk, bookingA);
        click(btn(desk, "btnCheckinAll"));
        msg = closeDialog("SM12a-checkin");
        selectBooking(desk, bookingA);
        snap(desk, "SM12b-checked-in");
        check(msg.contains("checked in"), "dialog: " + msg);

        // SM13 used service
        step("SM13", "Record used service Breakfast x2");
        JTabbedPane tabs = (JTabbedPane) get(desk, "tabs");
        onEdt(() -> { tabs.setSelectedIndex(1); return null; });
        @SuppressWarnings("unchecked")
        JComboBox<String> cbxService = (JComboBox<String>) get(desk, "cbxService");
        onEdt(() -> {
            for (int i = 0; i < cbxService.getItemCount(); i++) {
                if (cbxService.getItemAt(i).contains("Breakfast")) {
                    cbxService.setSelectedIndex(i);
                }
            }
            ((JSpinner) get(desk, "spnQty")).setValue(2);
            return null;
        });
        click(btn(desk, "btnAddUsedSvc"));
        JTable tblUsed = (JTable) get(desk, "tblUsedServices");
        waitUntil(() -> tblUsed.getRowCount() > 0, "used service row");
        snap(desk, "SM13-used-service");
        check(onEdt(tblUsed::getRowCount) == 1, "used service rows=" + onEdt(tblUsed::getRowCount));

        // SM14 payment
        step("SM14", "Record payment and issue bill");
        onEdt(() -> { tabs.setSelectedIndex(2); return null; });
        JButton btnPay = btn(desk, "btnPay");
        waitUntil(btnPay::isEnabled, "pay button enabled");
        String due = onEdt(() -> ((JTextField) get(desk, "txtPayAmount")).getText());
        snap(desk, "SM14a-before-payment");
        click(btnPay);
        msg = closeDialog("SM14b-payment-receipt");
        check(msg.contains("Payment recorded successfully"), "amount due=" + due + "; dialog: " + msg.replace('\n', ' '));

        // SM15 cancel
        step("SM15", "Cancel pending booking #" + bookingB);
        onEdt(() -> { tabs.setSelectedIndex(0); return null; });
        selectBooking(desk, bookingB);
        click(btn(desk, "btnCancelBooking"));
        String ask = closeDialog("SM15a-confirm-cancel");
        msg = closeDialog("SM15b-cancelled");
        check(ask.contains("Cancel Booking #" + bookingB) && msg.contains("has been cancelled"), "dialog: " + msg);

        LOG.info("BOOKING_IDS A={} B={}", bookingA, bookingB);
    }

    static void dbDown() throws Exception {
        step("SM16", "MySQL unreachable: UI stays responsive and shows Database Error");
        LoginFrm login = onEdt(() -> { LoginFrm f = new LoginFrm(); f.setVisible(true); return f; });
        typeLogin(login, "manager", "manager");
        click(btn(login, "btnLogin"));
        // While the login runs in the background, keep timing how fast the EDT answers.
        long maxMs = 0;
        int probes = 0;
        while (findDialog() == null) {
            long t0 = System.nanoTime();
            SwingUtilities.invokeAndWait(() -> { });
            maxMs = Math.max(maxMs, (System.nanoTime() - t0) / 1_000_000);
            probes++;
            Thread.sleep(50);
        }
        LOG.info("EDT probes while DB call was pending: {} probes, max latency {} ms", probes, maxMs);
        String title = onEdt(() -> findDialog().getTitle());
        String msg = closeDialog("SM16-database-error");
        check("Database Error".equals(title) && maxMs < 200, "title=" + title + ", max EDT latency=" + maxMs + " ms");
    }

    // ------------------------------------------------------------------ helpers
    static void step(String id, String name) {
        LOG.info("=== {} START: {}", id, name);
        currentStep = id;
    }

    static String currentStep;

    static void check(boolean ok, String detail) {
        if (ok) {
            pass++;
        } else {
            fail++;
        }
        LOG.info("=== {} {}: {}", currentStep, ok ? "PASS" : "FAIL", detail);
    }

    static void typeLogin(JFrame login, String user, String pass) throws Exception {
        setText(login, "txtUsername", user);
        onEdt(() -> { ((JPasswordField) get(login, "txtPassword")).setText(pass); return null; });
    }

    static int searchFree(JFrame free, LocalDate in, LocalDate out) throws Exception {
        setDate(free, "dpCheckin", in);
        setDate(free, "dpCheckout", out);
        click(btn(free, "btnSearch"));
        JTable tbl = (JTable) get(free, "tblRoom");
        waitUntil(() -> tbl.getRowCount() > 0, "free room rows");
        return onEdt(tbl::getRowCount);
    }

    static void addToCart(JFrame free, int row) throws Exception {
        JTable tbl = (JTable) get(free, "tblRoom");
        JTable cart = (JTable) get(free, "tblCart");
        int before = onEdt(cart::getRowCount);
        onEdt(() -> { tbl.setRowSelectionInterval(row, row); return null; });
        click(btn(free, "btnAddToCart"));
        waitUntil(() -> cart.getRowCount() == before + 1, "cart row added");
    }

    static void pickClient(JFrame searchClient, String key) throws Exception {
        setText(searchClient, "txtKey", key);
        click(btn(searchClient, "btnSearch"));
        JTable tbl = (JTable) get(searchClient, "tblClient");
        waitUntil(() -> tbl.getRowCount() > 0, "client rows");
        onEdt(() -> { tbl.setRowSelectionInterval(0, 0); return null; });
        snap(searchClient, "client-search-" + key);
        click(btn(searchClient, "btnSelect"));
    }

    static void selectBooking(JFrame desk, int bookingId) throws Exception {
        JTable tbl = (JTable) get(desk, "tblBookings");
        waitUntil(() -> indexOfBooking(desk, bookingId) >= 0 && tbl.getRowCount() > 0, "booking #" + bookingId);
        onEdt(() -> {
            int i = indexOfBooking(desk, bookingId);
            tbl.clearSelection();
            tbl.setRowSelectionInterval(i, i);
            return null;
        });
        waitUntil(() -> {
            model.Booking b = (model.Booking) get(desk, "selectedBooking");
            return b != null && b.getId() == bookingId;
        }, "selected booking #" + bookingId);
    }

    @SuppressWarnings("unchecked")
    static int indexOfBooking(JFrame desk, int bookingId) {
        List<model.Booking> list = (List<model.Booking>) get(desk, "displayedBookings");
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == bookingId) {
                return i;
            }
        }
        return -1;
    }

    static void setDate(JFrame f, String field, LocalDate d) throws Exception {
        onEdt(() -> { ((DatePickerField) get(f, field)).setDate(d); return null; });
    }

    static void setText(JFrame f, String field, String text) throws Exception {
        onEdt(() -> { ((JTextField) get(f, field)).setText(text); return null; });
    }

    static JButton btn(Object owner, String field) {
        return (JButton) get(owner, field);
    }

    static JButton findButton(Container root, String textPart) throws Exception {
        return onEdt(() -> {
            Deque<Component> todo = new ArrayDeque<>(List.of(root.getComponents()));
            while (!todo.isEmpty()) {
                Component c = todo.pop();
                if (c instanceof JButton && buttonText((JButton) c).contains(textPart)) {
                    return (JButton) c;
                }
                if (c instanceof Container) {
                    todo.addAll(List.of(((Container) c).getComponents()));
                }
            }
            throw new IllegalStateException("No button containing '" + textPart + "'");
        });
    }

    /** Button label, including labels placed inside dashboard tiles. */
    static String buttonText(Container c) {
        StringBuilder sb = new StringBuilder();
        if (c instanceof AbstractButton && ((AbstractButton) c).getText() != null) {
            sb.append(((AbstractButton) c).getText());
        }
        for (Component k : c.getComponents()) {
            if (k instanceof JLabel && ((JLabel) k).getText() != null) {
                sb.append(' ').append(((JLabel) k).getText());
            } else if (k instanceof Container) {
                sb.append(' ').append(buttonText((Container) k));
            }
        }
        return sb.toString();
    }

    static void click(JButton b) {
        SwingUtilities.invokeLater(b::doClick); // later: the click may open a modal dialog
    }

    static Object get(Object owner, String field) {
        try {
            Field f = owner.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static JFrame waitFrame(String simpleName) throws Exception {
        AtomicReference<JFrame> found = new AtomicReference<>();
        waitUntil(() -> {
            for (Frame f : Frame.getFrames()) {
                if (f.isShowing() && f.getClass().getSimpleName().equals(simpleName)) {
                    found.set((JFrame) f);
                    return true;
                }
            }
            return false;
        }, "frame " + simpleName);
        settle();
        return found.get();
    }

    static JDialog findDialog() {
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing()) {
                return (JDialog) w;
            }
        }
        return null;
    }

    /** Waits for the modal JOptionPane, screenshots it, returns its message and presses OK/Yes. */
    static String closeDialog(String shotName) throws Exception {
        waitUntil(() -> findDialog() != null, "dialog");
        settle();
        JDialog d = onEdt(SmokeTest::findDialog);
        snap(d, shotName);
        JOptionPane pane = onEdt(() -> findPane(d.getContentPane()));
        String msg = String.valueOf(pane.getMessage());
        LOG.info("Dialog [{}]: {}", d.getTitle(), msg.replace('\n', ' '));
        SwingUtilities.invokeLater(() -> pane.setValue(JOptionPane.YES_OPTION));
        waitUntil(() -> !d.isShowing(), "dialog closed");
        settle();
        return msg;
    }

    static JOptionPane findPane(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof JOptionPane) {
                return (JOptionPane) k;
            }
            if (k instanceof Container) {
                JOptionPane p = findPane((Container) k);
                if (p != null) {
                    return p;
                }
            }
        }
        return null;
    }

    static void closeFrame(JFrame f) throws Exception {
        onEdt(() -> { f.dispose(); return null; });
    }

    static void snap(Window w, String name) throws Exception {
        settle();
        BufferedImage img = onEdt(() -> {
            JRootPane root = ((RootPaneContainer) w).getRootPane();
            BufferedImage i = new BufferedImage(Math.max(1, root.getWidth()), Math.max(1, root.getHeight()),
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g = i.createGraphics();
            root.paint(g);
            g.dispose();
            return i;
        });
        String file = String.format("%02d-%s.png", ++shotNo, name);
        ImageIO.write(img, "png", new File(shots, file));
        LOG.info("Screenshot {}", file);
    }

    static void settle() throws Exception {
        Thread.sleep(300);
        SwingUtilities.invokeAndWait(() -> { });
    }

    static void waitUntil(Callable<Boolean> cond, String what) throws Exception {
        long end = System.currentTimeMillis() + 20_000;
        while (System.currentTimeMillis() < end) {
            if (onEdt(cond)) {
                return;
            }
            Thread.sleep(100);
        }
        LOG.error("Timed out waiting for {}", what);
        throw new IllegalStateException("Timed out waiting for " + what);
    }

    static <T> T onEdt(Callable<T> c) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            return c.call();
        }
        AtomicReference<T> out = new AtomicReference<>();
        AtomicReference<Exception> err = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                out.set(c.call());
            } catch (Exception e) {
                err.set(e);
            }
        });
        if (err.get() != null) {
            throw err.get();
        }
        return out.get();
    }
}
