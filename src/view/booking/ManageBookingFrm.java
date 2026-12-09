package view.booking;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import model.Bill;
import model.BookedRoom;
import model.Booking;
import model.Service;
import model.UsedService;
import model.User;
import service.BillService;
import service.BookingService;
import service.ServiceService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.ManagerHomeFrm;
import view.user.SellerHomeFrm;

/**
 * Unified Front Desk & Booking Operations workspace:
 * - Search/filter bookings
 * - Cancel pending bookings
 * - Check-in rooms
 * - Record extra hotel services used by guests
 * - Process check-out & payment bills (tblBill)
 */
public class ManageBookingFrm extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final User user;
    private ArrayList<Booking> allBookings = new ArrayList<Booking>();
    private ArrayList<Booking> displayedBookings = new ArrayList<Booking>();
    private Map<Integer, BigDecimal> paidByBookingId = new HashMap<Integer, BigDecimal>();
    private ArrayList<Service> catalogServices = new ArrayList<Service>();

    private Booking selectedBooking;
    private ArrayList<Bill> currentBills = new ArrayList<Bill>();

    // Search & filter
    private JTextField txtSearch;
    private JComboBox<String> cbxStatus;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JTable tblBookings;

    // Detail tabs
    private JTabbedPane tabs;
    private JLabel lblSelectedHeader;

    // Tab 1: Rooms & Check-in / Cancel
    private JTable tblBookedRooms;
    private JButton btnCheckinRoom;
    private JButton btnCheckinAll;
    private JButton btnCancelBooking;

    // Tab 2: Used Services
    private JComboBox<String> cbxBookedRoomForSvc;
    private JComboBox<String> cbxService;
    private JSpinner spnQty;
    private JTextField txtSvcSaleoff;
    private JButton btnAddUsedSvc;
    private JButton btnRemoveUsedSvc;
    private JTable tblUsedServices;
    private ArrayList<UsedService> currentUsedServices = new ArrayList<UsedService>();

    // Tab 3: Checkout & Payment (Bills)
    private JLabel lblSumRooms;
    private JLabel lblSumServices;
    private JLabel lblSumDiscount;
    private JLabel lblSumGrand;
    private JLabel lblSumPaid;
    private JLabel lblSumDue;
    private JComboBox<String> cbxPaymentType;
    private JTextField txtPayAmount;
    private JTextField txtPayNote;
    private JButton btnPay;
    private JTable tblBills;

    public ManageBookingFrm(User user, String initialStatusFilter, int initialTabIndex) {
        super("Front Desk & Booking Operations");
        this.user = user;
        UIHelper.initFrame(this, 1100, 700);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Front Desk & Booking Operations",
                "Check-in guests, record room services, cancel reservations, and process check-out bills", user),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Top filter bar
        JPanel filterCard = UIHelper.createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterCard.add(UIHelper.createFieldLabel("Search:"));
        txtSearch = new JTextField(20);
        UIHelper.setPlaceholder(txtSearch, "Booking ID, guest name, or ID card...");
        txtSearch.addActionListener(e -> loadBookings());
        filterCard.add(txtSearch);

        filterCard.add(UIHelper.createFieldLabel("Status:"));
        cbxStatus = new JComboBox<String>(new String[] { "All", "Pending Check-in", "Checked-in", "Paid" });
        if (initialStatusFilter != null) {
            cbxStatus.setSelectedItem(initialStatusFilter);
        }
        cbxStatus.addActionListener(e -> applyStatusFilter());
        filterCard.add(cbxStatus);

        btnSearch = UIHelper.createPrimaryButton("Search");
        btnSearch.addActionListener(e -> loadBookings());
        btnRefresh = UIHelper.createSecondaryButton("Refresh");
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadBookings();
        });
        filterCard.add(btnSearch);
        filterCard.add(btnRefresh);
        body.add(filterCard, BorderLayout.NORTH);

        // Top table: Bookings list
        JPanel bookingsCard = UIHelper.createCardPanel(new BorderLayout(0, 8));
        bookingsCard.add(UIHelper.createSectionLabel("Bookings"), BorderLayout.NORTH);
        tblBookings = new JTable();
        UIHelper.styleTable(tblBookings);
        tblBookings.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblBookings.getSelectedRow();
                if (row >= 0 && row < displayedBookings.size()) {
                    selectBooking(displayedBookings.get(row));
                }
            }
        });
        bookingsCard.add(UIHelper.wrapTable(tblBookings), BorderLayout.CENTER);

        // Bottom detail panel with 3 tabs
        JPanel detailCard = UIHelper.createCardPanel(new BorderLayout(0, 8));
        lblSelectedHeader = UIHelper.createSectionLabel("Select a booking above to manage check-in, services, or billing");
        detailCard.add(lblSelectedHeader, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(ThemeManager.FONT_BODY_BOLD);
        tabs.addTab("1. Rooms & Check-in / Cancel", buildRoomsTab());
        tabs.addTab("2. Used Services", buildServicesTab());
        tabs.addTab("3. Check-out & Payment (Bill)", buildPaymentTab());
        if (initialTabIndex >= 0 && initialTabIndex < tabs.getTabCount()) {
            tabs.setSelectedIndex(initialTabIndex);
        }
        detailCard.add(tabs, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, bookingsCard, detailCard);
        split.setResizeWeight(0.42);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnBack = UIHelper.createSecondaryButton("\u2190 Back to Dashboard");
        btnBack.addActionListener(e -> goBack());
        footer.add(btnBack);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        loadCatalogServices();
        loadBookings();
    }

    private JPanel buildRoomsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(ThemeManager.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));

        tblBookedRooms = new JTable();
        UIHelper.styleTable(tblBookedRooms);
        tblBookedRooms.getSelectionModel().addListSelectionListener(e -> updateRoomButtons());
        panel.add(UIHelper.wrapTable(tblBookedRooms), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        btnCancelBooking = UIHelper.createDangerButton("Cancel Booking");
        btnCheckinRoom = UIHelper.createPrimaryButton("Check-in Selected Room");
        btnCheckinAll = UIHelper.createSuccessButton("Check-in All Rooms");

        btnCancelBooking.setEnabled(false);
        btnCheckinRoom.setEnabled(false);
        btnCheckinAll.setEnabled(false);

        btnCancelBooking.addActionListener(e -> cancelSelectedBooking());
        btnCheckinRoom.addActionListener(e -> checkinSelectedRoom());
        btnCheckinAll.addActionListener(e -> checkinAllRooms());

        actions.add(btnCancelBooking);
        actions.add(btnCheckinRoom);
        actions.add(btnCheckinAll);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildServicesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(ThemeManager.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));

        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topControls.setOpaque(false);
        topControls.add(UIHelper.createFieldLabel("Room:"));
        cbxBookedRoomForSvc = new JComboBox<String>();
        cbxBookedRoomForSvc.setPreferredSize(new Dimension(160, 30));
        cbxBookedRoomForSvc.addActionListener(e -> refreshUsedServicesTable());
        topControls.add(cbxBookedRoomForSvc);

        topControls.add(UIHelper.createFieldLabel("Service:"));
        cbxService = new JComboBox<String>();
        cbxService.setPreferredSize(new Dimension(190, 30));
        topControls.add(cbxService);

        topControls.add(UIHelper.createFieldLabel("Qty:"));
        spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spnQty.setPreferredSize(new Dimension(60, 30));
        topControls.add(spnQty);

        topControls.add(UIHelper.createFieldLabel("Sale-off:"));
        txtSvcSaleoff = new JTextField("0", 6);
        topControls.add(txtSvcSaleoff);

        btnAddUsedSvc = UIHelper.createSuccessButton("+ Add Service");
        btnAddUsedSvc.setEnabled(false);
        btnAddUsedSvc.addActionListener(e -> addUsedService());
        topControls.add(btnAddUsedSvc);

        panel.add(topControls, BorderLayout.NORTH);

        tblUsedServices = new JTable();
        UIHelper.styleTable(tblUsedServices);
        tblUsedServices.getSelectionModel().addListSelectionListener(
                e -> btnRemoveUsedSvc.setEnabled(tblUsedServices.getSelectedRow() >= 0));
        panel.add(UIHelper.wrapTable(tblUsedServices), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setOpaque(false);
        btnRemoveUsedSvc = UIHelper.createDangerButton("Remove Selected Service");
        btnRemoveUsedSvc.setEnabled(false);
        btnRemoveUsedSvc.addActionListener(e -> removeUsedService());
        bottom.add(btnRemoveUsedSvc);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildPaymentTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 10));
        panel.setBackground(ThemeManager.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));

        // Left: Summary + Payment Form
        JPanel left = new JPanel(new BorderLayout(0, 10));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(410, 0));

        JPanel summaryGrid = new JPanel(new GridLayout(3, 2, 10, 6));
        summaryGrid.setBackground(ThemeManager.ROW_ALT);
        summaryGrid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        lblSumRooms = new JLabel("Rooms: 0");
        lblSumServices = new JLabel("Services: 0");
        lblSumDiscount = new JLabel("Discount: 0");
        lblSumGrand = new JLabel("Grand Total: 0");
        lblSumGrand.setFont(ThemeManager.FONT_BODY_BOLD);
        lblSumPaid = new JLabel("Paid: 0");
        lblSumPaid.setForeground(ThemeManager.SUCCESS);
        lblSumDue = new JLabel("Remaining Due: 0");
        lblSumDue.setFont(ThemeManager.FONT_BODY_BOLD);
        lblSumDue.setForeground(ThemeManager.PRIMARY);

        summaryGrid.add(lblSumRooms);
        summaryGrid.add(lblSumServices);
        summaryGrid.add(lblSumDiscount);
        summaryGrid.add(lblSumGrand);
        summaryGrid.add(lblSumPaid);
        summaryGrid.add(lblSumDue);
        left.add(summaryGrid, BorderLayout.NORTH);

        JPanel payForm = new JPanel(new GridBagLayout());
        payForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cbxPaymentType = new JComboBox<String>(new String[] { "Cash", "Credit Card", "Bank Transfer", "E-Wallet" });
        txtPayAmount = new JTextField(14);
        txtPayNote = new JTextField(14);
        UIHelper.setPlaceholder(txtPayNote, "e.g. Paid in full at check-out");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        payForm.add(UIHelper.createFieldLabel("Payment Method:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        payForm.add(cbxPaymentType, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        payForm.add(UIHelper.createFieldLabel("Amount:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        payForm.add(txtPayAmount, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        payForm.add(UIHelper.createFieldLabel("Note:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        payForm.add(txtPayNote, gbc);

        btnPay = UIHelper.createSuccessButton("\u2713 Record Payment & Issue Bill");
        btnPay.setEnabled(false);
        btnPay.addActionListener(e -> recordPayment());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        payForm.add(btnPay, gbc);

        left.add(payForm, BorderLayout.CENTER);
        panel.add(left, BorderLayout.WEST);

        // Right: Payment bills history
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        right.add(UIHelper.createFieldLabel("Payment History (Bills)"), BorderLayout.NORTH);
        tblBills = new JTable();
        UIHelper.styleTable(tblBills);
        right.add(UIHelper.wrapTable(tblBills), BorderLayout.CENTER);
        panel.add(right, BorderLayout.CENTER);

        return panel;
    }

    private void loadCatalogServices() {
        BackgroundTask.run(this, () -> new ServiceService().getAllServices(), list -> {
            this.catalogServices = list;
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<String>();
            for (Service s : list) {
                model.addElement(s.getName() + " (" + UIHelper.formatMoney(s.getPrice()) + "/" + s.getUnity() + ")");
            }
            cbxService.setModel(model);
        });
    }

    private void loadBookings() {
        String key = txtSearch.getText();
        int prevSelectedId = selectedBooking != null ? selectedBooking.getId() : -1;

        BackgroundTask.run(this, () -> {
            ArrayList<Booking> bookings = new BookingService().searchBookings(key);
            BillService billSvc = new BillService();
            Map<Integer, BigDecimal> paidMap = new HashMap<Integer, BigDecimal>();
            for (Booking b : bookings) {
                paidMap.put(b.getId(), billSvc.getTotalPaid(b.getId()));
            }
            Object[] bundle = { bookings, paidMap };
            return bundle;
        }, bundle -> {
            @SuppressWarnings("unchecked")
            ArrayList<Booking> bookings = (ArrayList<Booking>) bundle[0];
            @SuppressWarnings("unchecked")
            Map<Integer, BigDecimal> paidMap = (Map<Integer, BigDecimal>) bundle[1];
            this.allBookings = bookings;
            this.paidByBookingId = paidMap;
            applyStatusFilter();

            if (prevSelectedId > 0) {
                for (int i = 0; i < displayedBookings.size(); i++) {
                    if (displayedBookings.get(i).getId() == prevSelectedId) {
                        tblBookings.setRowSelectionInterval(i, i);
                        selectBooking(displayedBookings.get(i));
                        return;
                    }
                }
            }
            if (!displayedBookings.isEmpty()) {
                tblBookings.setRowSelectionInterval(0, 0);
                selectBooking(displayedBookings.get(0));
            } else {
                clearSelectionDetails();
            }
        }, btnSearch, btnRefresh);
    }

    private String computeBookingStatus(Booking b) {
        BigDecimal paid = paidByBookingId.getOrDefault(b.getId(), BigDecimal.ZERO);
        BigDecimal total = b.getTotal();
        if (paid.compareTo(BigDecimal.ZERO) > 0 && paid.compareTo(total) >= 0) {
            return "Paid";
        }
        boolean anyCheckedIn = false;
        for (BookedRoom br : b.getBookedRoom()) {
            if (br.isChecked()) {
                anyCheckedIn = true;
                break;
            }
        }
        return anyCheckedIn ? "Checked-in" : "Pending Check-in";
    }

    private void applyStatusFilter() {
        String filter = (String) cbxStatus.getSelectedItem();
        displayedBookings = new ArrayList<Booking>();
        for (Booking b : allBookings) {
            String status = computeBookingStatus(b);
            if ("All".equals(filter) || status.equals(filter)) {
                displayedBookings.add(b);
            }
        }
        String[] cols = { "Booking #", "Guest", "Rooms", "Status", "Total", "Paid", "Booked Date" };
        Object[][] data = new Object[displayedBookings.size()][7];
        for (int i = 0; i < displayedBookings.size(); i++) {
            Booking b = displayedBookings.get(i);
            StringBuilder roomNames = new StringBuilder();
            for (int j = 0; j < b.getBookedRoom().size(); j++) {
                if (j > 0) {
                    roomNames.append(", ");
                }
                roomNames.append(b.getBookedRoom().get(j).getRoom().getName());
            }
            data[i][0] = "#" + b.getId();
            data[i][1] = b.getClient() != null ? b.getClient().getName() : "";
            data[i][2] = roomNames.toString();
            data[i][3] = computeBookingStatus(b);
            data[i][4] = UIHelper.formatMoney(b.getTotal());
            data[i][5] = UIHelper.formatMoney(paidByBookingId.getOrDefault(b.getId(), BigDecimal.ZERO));
            data[i][6] = b.getBookedDate() != null ? b.getBookedDate().format(DATE_FMT) : "";
        }
        tblBookings.setModel(UIHelper.readOnlyTableModel(data, cols));
        UIHelper.alignColumn(tblBookings, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBookings, 3, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBookings, 4, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblBookings, 5, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblBookings, 6, SwingConstants.CENTER);
    }

    private void selectBooking(Booking b) {
        this.selectedBooking = b;
        String status = computeBookingStatus(b);
        lblSelectedHeader.setText("Booking #" + b.getId() + " \u2022 Guest: "
                + (b.getClient() != null ? b.getClient().getName() : "")
                + " \u2022 Status: " + status);

        // Populate booked rooms table
        ArrayList<BookedRoom> rooms = b.getBookedRoom();
        String[] cols = { "Room", "Type", "Check-in", "Check-out", "Nights", "Price", "Status", "Room + Services" };
        Object[][] data = new Object[rooms.size()][8];
        DefaultComboBoxModel<String> roomCombo = new DefaultComboBoxModel<String>();
        for (int i = 0; i < rooms.size(); i++) {
            BookedRoom br = rooms.get(i);
            data[i][0] = br.getRoom().getName();
            data[i][1] = br.getRoom().getType();
            data[i][2] = br.getCheckin() != null ? br.getCheckin().format(DATE_FMT) : "";
            data[i][3] = br.getCheckout() != null ? br.getCheckout().format(DATE_FMT) : "";
            data[i][4] = br.getTotalDay();
            data[i][5] = UIHelper.formatMoney(br.getPrice());
            data[i][6] = br.isChecked() ? "Checked-in" : "Pending";
            data[i][7] = UIHelper.formatMoney(br.getTotal());
            roomCombo.addElement("Room " + br.getRoom().getName() + (br.isChecked() ? " (Checked-in)" : " (Pending)"));
        }
        tblBookedRooms.setModel(UIHelper.readOnlyTableModel(data, cols));
        UIHelper.alignColumn(tblBookedRooms, 2, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBookedRooms, 3, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBookedRooms, 4, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBookedRooms, 5, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblBookedRooms, 6, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBookedRooms, 7, SwingConstants.RIGHT);

        cbxBookedRoomForSvc.setModel(roomCombo);
        updateRoomButtons();
        refreshUsedServicesTable();
        loadBillsForSelectedBooking();
    }

    private void clearSelectionDetails() {
        selectedBooking = null;
        lblSelectedHeader.setText("No booking selected");
        tblBookedRooms.setModel(UIHelper.readOnlyTableModel(new Object[0][0], new String[] { "Room", "Status" }));
        tblUsedServices.setModel(UIHelper.readOnlyTableModel(new Object[0][0], new String[] { "Service", "Qty", "Total" }));
        tblBills.setModel(UIHelper.readOnlyTableModel(new Object[0][0], new String[] { "Bill #", "Date", "Amount" }));
        btnCancelBooking.setEnabled(false);
        btnCheckinRoom.setEnabled(false);
        btnCheckinAll.setEnabled(false);
        btnAddUsedSvc.setEnabled(false);
        btnRemoveUsedSvc.setEnabled(false);
        btnPay.setEnabled(false);
    }

    private void updateRoomButtons() {
        if (selectedBooking == null) {
            btnCancelBooking.setEnabled(false);
            btnCheckinRoom.setEnabled(false);
            btnCheckinAll.setEnabled(false);
            return;
        }
        boolean anyCheckedIn = false;
        boolean anyPending = false;
        for (BookedRoom br : selectedBooking.getBookedRoom()) {
            if (br.isChecked()) {
                anyCheckedIn = true;
            } else {
                anyPending = true;
            }
        }
        BigDecimal paid = paidByBookingId.getOrDefault(selectedBooking.getId(), BigDecimal.ZERO);
        btnCancelBooking.setEnabled(!anyCheckedIn && paid.compareTo(BigDecimal.ZERO) == 0);
        btnCheckinAll.setEnabled(anyPending);

        int row = tblBookedRooms.getSelectedRow();
        btnCheckinRoom.setEnabled(row >= 0 && row < selectedBooking.getBookedRoom().size()
                && !selectedBooking.getBookedRoom().get(row).isChecked());
    }

    private void refreshUsedServicesTable() {
        if (selectedBooking == null || selectedBooking.getBookedRoom().isEmpty()) {
            currentUsedServices = new ArrayList<UsedService>();
            btnAddUsedSvc.setEnabled(false);
            return;
        }
        int idx = cbxBookedRoomForSvc.getSelectedIndex();
        if (idx < 0 || idx >= selectedBooking.getBookedRoom().size()) {
            idx = 0;
        }
        BookedRoom br = selectedBooking.getBookedRoom().get(idx);
        currentUsedServices = br.getListUsedService();
        btnAddUsedSvc.setEnabled(br.isChecked() && !catalogServices.isEmpty());

        String[] cols = { "ID", "Service", "Unit", "Unit Price", "Qty", "Sale-off", "Subtotal" };
        Object[][] data = new Object[currentUsedServices.size()][7];
        for (int i = 0; i < currentUsedServices.size(); i++) {
            UsedService us = currentUsedServices.get(i);
            data[i][0] = us.getId();
            data[i][1] = us.getService() != null ? us.getService().getName() : "";
            data[i][2] = us.getService() != null ? us.getService().getUnity() : "";
            data[i][3] = UIHelper.formatMoney(us.getPrice());
            data[i][4] = us.getQuantity();
            data[i][5] = UIHelper.formatMoney(us.getSaleoff());
            data[i][6] = UIHelper.formatMoney(us.getTotal());
        }
        tblUsedServices.setModel(UIHelper.readOnlyTableModel(data, cols));
        UIHelper.alignColumn(tblUsedServices, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblUsedServices, 3, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblUsedServices, 4, SwingConstants.CENTER);
        UIHelper.alignColumn(tblUsedServices, 5, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblUsedServices, 6, SwingConstants.RIGHT);
        btnRemoveUsedSvc.setEnabled(false);
    }

    private void loadBillsForSelectedBooking() {
        if (selectedBooking == null) {
            return;
        }
        int bookingId = selectedBooking.getId();
        BackgroundTask.run(this, () -> new BillService().getBillsByBooking(bookingId), bills -> {
            this.currentBills = bills;
            String[] cols = { "Bill #", "Payment Date", "Method", "Amount", "Staff", "Note" };
            Object[][] data = new Object[bills.size()][6];
            BigDecimal totalPaid = BigDecimal.ZERO;
            for (int i = 0; i < bills.size(); i++) {
                Bill bl = bills.get(i);
                totalPaid = totalPaid.add(bl.getAmount());
                data[i][0] = "#" + bl.getId();
                data[i][1] = bl.getPaymentDate() != null ? bl.getPaymentDate().format(DATETIME_FMT) : "";
                data[i][2] = bl.getPaymentType();
                data[i][3] = UIHelper.formatMoney(bl.getAmount());
                data[i][4] = bl.getCreator() != null ? bl.getCreator().getName() : "";
                data[i][5] = bl.getNote();
            }
            tblBills.setModel(UIHelper.readOnlyTableModel(data, cols));
            UIHelper.alignColumn(tblBills, 0, SwingConstants.CENTER);
            UIHelper.alignColumn(tblBills, 3, SwingConstants.RIGHT);

            BigDecimal roomsCost = BigDecimal.ZERO;
            BigDecimal svcCost = BigDecimal.ZERO;
            for (BookedRoom br : selectedBooking.getBookedRoom()) {
                BigDecimal roomPart = br.getPrice().multiply(BigDecimal.valueOf(br.getTotalDay()))
                        .subtract(br.getSaleoff());
                roomsCost = roomsCost.add(roomPart);
                for (UsedService us : br.getListUsedService()) {
                    svcCost = svcCost.add(us.getTotal());
                }
            }
            BigDecimal grandTotal = selectedBooking.getTotal();
            BigDecimal due = grandTotal.subtract(totalPaid);
            if (due.compareTo(BigDecimal.ZERO) < 0) {
                due = BigDecimal.ZERO;
            }

            lblSumRooms.setText("Rooms: " + UIHelper.formatMoney(roomsCost));
            lblSumServices.setText("Services: " + UIHelper.formatMoney(svcCost));
            lblSumDiscount.setText("Booking Discount: " + UIHelper.formatMoney(selectedBooking.getSaleoff()));
            lblSumGrand.setText("Grand Total: " + UIHelper.formatMoney(grandTotal));
            lblSumPaid.setText("Already Paid: " + UIHelper.formatMoney(totalPaid));
            lblSumDue.setText("Remaining Due: " + UIHelper.formatMoney(due));
            txtPayAmount.setText(due.toPlainString());

            boolean anyCheckedIn = false;
            for (BookedRoom br : selectedBooking.getBookedRoom()) {
                if (br.isChecked()) {
                    anyCheckedIn = true;
                    break;
                }
            }
            btnPay.setEnabled(anyCheckedIn && due.compareTo(BigDecimal.ZERO) > 0);
        });
    }

    private void checkinSelectedRoom() {
        int row = tblBookedRooms.getSelectedRow();
        if (selectedBooking == null || row < 0 || row >= selectedBooking.getBookedRoom().size()) {
            return;
        }
        BookedRoom br = selectedBooking.getBookedRoom().get(row);
        BackgroundTask.run(this, () -> {
            new BookingService().checkInBookedRoom(br.getId());
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this, "Room " + br.getRoom().getName() + " checked in!");
            loadBookings();
        }, btnCheckinRoom, btnCheckinAll);
    }

    private void checkinAllRooms() {
        if (selectedBooking == null) {
            return;
        }
        int bookingId = selectedBooking.getId();
        BackgroundTask.run(this, () -> {
            new BookingService().checkInBooking(bookingId);
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this, "All rooms in Booking #" + bookingId + " are now checked in!");
            loadBookings();
        }, btnCheckinAll, btnCheckinRoom);
    }

    private void cancelSelectedBooking() {
        if (selectedBooking == null) {
            return;
        }
        int bookingId = selectedBooking.getId();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel Booking #" + bookingId + " for " + selectedBooking.getClient().getName()
                        + "?\nAll reserved rooms will be released immediately.",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        BackgroundTask.run(this, () -> {
            new BookingService().cancelBooking(bookingId);
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this, "Booking #" + bookingId + " has been cancelled.");
            selectedBooking = null;
            loadBookings();
        }, btnCancelBooking);
    }

    private void addUsedService() {
        if (selectedBooking == null || catalogServices.isEmpty()) {
            return;
        }
        int roomIdx = cbxBookedRoomForSvc.getSelectedIndex();
        int svcIdx = cbxService.getSelectedIndex();
        if (roomIdx < 0 || svcIdx < 0) {
            return;
        }
        BookedRoom br = selectedBooking.getBookedRoom().get(roomIdx);
        Service svc = catalogServices.get(svcIdx);
        int qty = (Integer) spnQty.getValue();
        BigDecimal saleoff;
        try {
            String s = txtSvcSaleoff.getText().trim();
            saleoff = s.isEmpty() ? BigDecimal.ZERO : new BigDecimal(s);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid sale-off amount!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        BackgroundTask.run(this, () -> {
            new ServiceService().addUsedService(br.getId(), svc, qty, saleoff);
            return null;
        }, ignored -> {
            txtSvcSaleoff.setText("0");
            spnQty.setValue(1);
            loadBookings();
        }, btnAddUsedSvc);
    }

    private void removeUsedService() {
        int row = tblUsedServices.getSelectedRow();
        if (row < 0 || row >= currentUsedServices.size()) {
            return;
        }
        UsedService us = currentUsedServices.get(row);
        BackgroundTask.run(this, () -> {
            new ServiceService().deleteUsedService(us.getId());
            return null;
        }, ignored -> loadBookings(), btnRemoveUsedSvc);
    }

    private void recordPayment() {
        if (selectedBooking == null) {
            return;
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(txtPayAmount.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid payment amount!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String method = (String) cbxPaymentType.getSelectedItem();
        String note = txtPayNote.getText().trim();
        Booking target = selectedBooking;

        BackgroundTask.run(this,
                () -> new BillService().createBill(target, user, amount, method, note),
                bill -> {
                    JOptionPane.showMessageDialog(this,
                            "Payment recorded successfully!\n\n"
                                    + "Bill ID: #" + bill.getId() + "\n"
                                    + "Booking: #" + target.getId() + " (" + target.getClient().getName() + ")\n"
                                    + "Amount Paid: " + UIHelper.formatMoney(bill.getAmount()) + "\n"
                                    + "Method: " + bill.getPaymentType(),
                            "Payment Receipt", JOptionPane.INFORMATION_MESSAGE);
                    txtPayNote.setText("");
                    loadBookings();
                }, btnPay);
    }

    private void goBack() {
        if (user != null && "manager".equalsIgnoreCase(user.getPosition())) {
            new ManagerHomeFrm(user).setVisible(true);
        } else {
            new SellerHomeFrm(user).setVisible(true);
        }
        dispose();
    }
}
