package view.booking;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import model.BookedRoom;
import model.Booking;
import model.Room;
import model.User;
import service.RoomService;
import view.common.BackgroundTask;
import view.common.DatePickerField;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.SellerHomeFrm;

/**
 * Multi-room booking step 1: search available rooms with DatePickers and add one or more rooms to a booking cart.
 */
public class SearchFreeRoomFrm extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter SHORT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final User user;
    private final Booking booking;
    private ArrayList<Room> listRoom = new ArrayList<Room>();
    private LocalDateTime checkinDate;
    private LocalDateTime checkoutDate;

    private DatePickerField dpCheckin;
    private DatePickerField dpCheckout;
    private JButton btnSearch;
    private JButton btnAddToCart;
    private JButton btnRemoveFromCart;
    private JButton btnNext;
    private JButton btnBack;
    private JTable tblRoom;
    private JTable tblCart;
    private JLabel lblCartSummary;

    public SearchFreeRoomFrm(User user) {
        this(createEmptyBooking(user));
    }

    public SearchFreeRoomFrm(Booking booking) {
        super("Book Room - Step 1: Select Rooms");
        this.booking = booking;
        this.user = booking.getCreator();

        UIHelper.initFrame(this, 1020, 620);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Book Room \u2022 Step 1 of 3",
                "Search available rooms by date and add one or more rooms to your booking", user),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Search filter card
        JPanel filterCard = UIHelper.createCardPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterCard.add(UIHelper.createFieldLabel("Check-in:"));
        dpCheckin = new DatePickerField(LocalDate.now());
        filterCard.add(dpCheckin);

        filterCard.add(UIHelper.createFieldLabel("Check-out:"));
        dpCheckout = new DatePickerField(LocalDate.now().plusDays(1));
        filterCard.add(dpCheckout);

        btnSearch = UIHelper.createPrimaryButton("Search Free Rooms");
        btnSearch.addActionListener(e -> searchFreeRooms());
        filterCard.add(btnSearch);
        body.add(filterCard, BorderLayout.NORTH);

        // Split pane: Available rooms (left) vs Selected cart (right)
        JPanel leftCard = UIHelper.createCardPanel(new BorderLayout(0, 10));
        JPanel leftTop = new JPanel(new BorderLayout());
        leftTop.setOpaque(false);
        leftTop.add(UIHelper.createSectionLabel("Available Rooms"), BorderLayout.WEST);
        btnAddToCart = UIHelper.createSuccessButton("+ Add Selected");
        btnAddToCart.setEnabled(false);
        btnAddToCart.addActionListener(e -> addSelectedRoomToCart());
        leftTop.add(btnAddToCart, BorderLayout.EAST);
        leftCard.add(leftTop, BorderLayout.NORTH);

        tblRoom = new JTable();
        UIHelper.styleTable(tblRoom);
        tblRoom.getSelectionModel().addListSelectionListener(
                e -> btnAddToCart.setEnabled(tblRoom.getSelectedRow() >= 0));
        UIHelper.onDoubleClick(tblRoom, row -> addSelectedRoomToCart());
        leftCard.add(UIHelper.wrapTable(tblRoom), BorderLayout.CENTER);

        JLabel leftHint = new JLabel("Double-click a room or click '+ Add Selected' to add it to the booking.");
        leftHint.setFont(ThemeManager.FONT_SMALL);
        leftHint.setForeground(ThemeManager.TEXT_MUTED);
        leftCard.add(leftHint, BorderLayout.SOUTH);

        JPanel rightCard = UIHelper.createCardPanel(new BorderLayout(0, 10));
        JPanel rightTop = new JPanel(new BorderLayout());
        rightTop.setOpaque(false);
        rightTop.add(UIHelper.createSectionLabel("Selected Rooms Cart"), BorderLayout.WEST);
        btnRemoveFromCart = UIHelper.createDangerButton("Remove");
        btnRemoveFromCart.setEnabled(false);
        btnRemoveFromCart.addActionListener(e -> removeSelectedFromCart());
        rightTop.add(btnRemoveFromCart, BorderLayout.EAST);
        rightCard.add(rightTop, BorderLayout.NORTH);

        tblCart = new JTable();
        UIHelper.styleTable(tblCart);
        tblCart.getSelectionModel().addListSelectionListener(
                e -> btnRemoveFromCart.setEnabled(tblCart.getSelectedRow() >= 0));
        rightCard.add(UIHelper.wrapTable(tblCart), BorderLayout.CENTER);

        lblCartSummary = new JLabel("0 rooms selected \u2022 Subtotal: 0");
        lblCartSummary.setFont(ThemeManager.FONT_BODY_BOLD);
        lblCartSummary.setForeground(ThemeManager.PRIMARY);
        rightCard.add(lblCartSummary, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftCard, rightCard);
        splitPane.setResizeWeight(0.54);
        splitPane.setDividerSize(10);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        body.add(splitPane, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Home");
        btnBack.addActionListener(e -> {
            new SellerHomeFrm(user).setVisible(true);
            dispose();
        });
        btnNext = UIHelper.createPrimaryButton("Continue to Client Selection \u2192");
        btnNext.addActionListener(e -> proceedToClientSelection());
        footer.add(btnBack);
        footer.add(btnNext);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSearch);

        refreshCartTable();
    }

    private static Booking createEmptyBooking(User user) {
        Booking b = new Booking();
        b.setCreator(user);
        b.setBookedDate(LocalDateTime.now());
        b.setSaleoff(BigDecimal.ZERO);
        b.setNote("");
        return b;
    }

    private void searchFreeRooms() {
        LocalDateTime checkin;
        LocalDateTime checkout;
        try {
            checkin = dpCheckin.getLocalDateTime();
            checkout = dpCheckout.getLocalDateTime();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format! Use the calendar picker or enter dd/MM/yyyy.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BackgroundTask.run(this, () -> new RoomService().searchFreeRoom(checkin, checkout),
                rooms -> showRooms(checkin, checkout, rooms), btnSearch);
    }

    private void showRooms(LocalDateTime checkin, LocalDateTime checkout, ArrayList<Room> rooms) {
        this.checkinDate = checkin;
        this.checkoutDate = checkout;
        this.listRoom = rooms;

        String[] columnNames = { "ID", "Room", "Type", "Price / Night", "Description" };
        Object[][] value = new Object[listRoom.size()][5];
        for (int i = 0; i < listRoom.size(); i++) {
            Room rm = listRoom.get(i);
            value[i][0] = rm.getId();
            value[i][1] = rm.getName();
            value[i][2] = rm.getType();
            value[i][3] = UIHelper.formatMoney(rm.getPrice());
            value[i][4] = rm.getDes();
        }
        tblRoom.setModel(UIHelper.readOnlyTableModel(value, columnNames));
        UIHelper.alignColumn(tblRoom, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRoom, 2, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRoom, 3, SwingConstants.RIGHT);
        btnAddToCart.setEnabled(false);

        if (listRoom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No free rooms available for the selected period!");
        }
    }

    private void addSelectedRoomToCart() {
        int row = tblRoom.getSelectedRow();
        if (row < 0 || row >= listRoom.size() || checkinDate == null || checkoutDate == null) {
            return;
        }
        Room selected = listRoom.get(row);

        // Prevent duplicate overlapping room in the cart
        for (BookedRoom existing : booking.getBookedRoom()) {
            if (existing.getRoom().getId() == selected.getId()
                    && existing.getCheckout().isAfter(checkinDate)
                    && existing.getCheckin().isBefore(checkoutDate)) {
                JOptionPane.showMessageDialog(this,
                        "Room " + selected.getName() + " is already in your booking cart for overlapping dates.",
                        "Already Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }

        BookedRoom br = new BookedRoom();
        br.setRoom(selected);
        br.setCheckin(checkinDate);
        br.setCheckout(checkoutDate);
        br.setPrice(selected.getPrice());
        br.setSaleoff(BigDecimal.ZERO);
        br.setChecked(false);
        booking.getBookedRoom().add(br);
        refreshCartTable();
    }

    private void removeSelectedFromCart() {
        int row = tblCart.getSelectedRow();
        if (row >= 0 && row < booking.getBookedRoom().size()) {
            booking.getBookedRoom().remove(row);
            refreshCartTable();
        }
    }

    private void refreshCartTable() {
        ArrayList<BookedRoom> cart = booking.getBookedRoom();
        String[] cols = { "Room", "Check-in", "Check-out", "Nights", "Subtotal" };
        Object[][] data = new Object[cart.size()][5];
        for (int i = 0; i < cart.size(); i++) {
            BookedRoom br = cart.get(i);
            data[i][0] = br.getRoom().getName() + " (" + br.getRoom().getType() + ")";
            data[i][1] = br.getCheckin() != null ? br.getCheckin().format(SHORT_FMT) : "";
            data[i][2] = br.getCheckout() != null ? br.getCheckout().format(SHORT_FMT) : "";
            data[i][3] = br.getTotalDay();
            data[i][4] = UIHelper.formatMoney(br.getTotal());
        }
        tblCart.setModel(UIHelper.readOnlyTableModel(data, cols));
        UIHelper.alignColumn(tblCart, 1, SwingConstants.CENTER);
        UIHelper.alignColumn(tblCart, 2, SwingConstants.CENTER);
        UIHelper.alignColumn(tblCart, 3, SwingConstants.CENTER);
        UIHelper.alignColumn(tblCart, 4, SwingConstants.RIGHT);
        btnRemoveFromCart.setEnabled(false);

        int count = cart.size();
        lblCartSummary.setText(count + (count == 1 ? " room" : " rooms")
                + " selected \u2022 Subtotal: " + UIHelper.formatMoney(booking.getSubtotal()));
        btnNext.setEnabled(count > 0);
    }

    private void proceedToClientSelection() {
        if (booking.getBookedRoom().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one room to the booking cart first!");
            return;
        }
        booking.setBookedDate(LocalDateTime.now());
        new SearchClientFrm(booking).setVisible(true);
        dispose();
    }
}
