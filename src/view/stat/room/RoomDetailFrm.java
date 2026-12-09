package view.stat.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import model.BookedRoom;
import model.Booking;
import model.RoomStat;
import model.User;
import service.BookingService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.ManagerHomeFrm;

public class RoomDetailFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private JTable tblBill;
    private JLabel lblSummary;

    public RoomDetailFrm(User user, RoomStat roomStat, LocalDateTime startDate, LocalDateTime endDate) {
        super("Room Detail Statistics");
        this.user = user;
        UIHelper.initFrame(this, 860, 520);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar(
                "Room " + roomStat.getName() + " (" + roomStat.getType() + ") \u2022 Booking Details",
                "Period: " + startDate.format(formatter) + " \u2013 " + endDate.format(formatter),
                user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel card = UIHelper.createCardPanel(new BorderLayout(0, 10));
        tblBill = new JTable();
        UIHelper.styleTable(tblBill);
        card.add(UIHelper.wrapTable(tblBill), BorderLayout.CENTER);

        lblSummary = new JLabel("Loading booking records...");
        lblSummary.setFont(ThemeManager.FONT_BODY_BOLD);
        lblSummary.setForeground(ThemeManager.PRIMARY);
        card.add(lblSummary, BorderLayout.SOUTH);
        body.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnBack = UIHelper.createSecondaryButton("\u2190 Back to Room Statistics");
        JButton btnOK = UIHelper.createPrimaryButton("Manager Dashboard");
        btnBack.addActionListener(e -> {
            new RoomStatFrm(user).setVisible(true);
            dispose();
        });
        btnOK.addActionListener(e -> {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        });
        footer.add(btnBack);
        footer.add(btnOK);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        BackgroundTask.run(this,
                () -> new BookingService().getBookingOfRoom(roomStat.getId(), startDate, endDate),
                this::showBookings);
    }

    private void showBookings(ArrayList<Booking> listBooking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String[] columnNames = { "No.", "Guest", "Check-in", "Check-out", "Rate", "Nights", "Revenue" };
        Object[][] data = new Object[listBooking.size() + 1][7];
        int totalDays = 0;
        BigDecimal totalIncome = BigDecimal.ZERO;

        for (int i = 0; i < listBooking.size(); i++) {
            Booking b = listBooking.get(i);
            BookedRoom br = b.getBookedRoom().get(0);
            int days = br.getTotalDay();
            BigDecimal income = b.getTotal();
            totalDays += days;
            totalIncome = totalIncome.add(income);

            data[i][0] = i + 1;
            data[i][1] = b.getClient() != null ? b.getClient().getName() : "";
            data[i][2] = br.getCheckin() != null ? br.getCheckin().format(formatter) : "";
            data[i][3] = br.getCheckout() != null ? br.getCheckout().format(formatter) : "";
            data[i][4] = UIHelper.formatMoney(br.getPrice());
            data[i][5] = days;
            data[i][6] = UIHelper.formatMoney(income);
        }

        int summaryIdx = listBooking.size();
        data[summaryIdx][0] = "";
        data[summaryIdx][1] = "TOTAL";
        data[summaryIdx][2] = "";
        data[summaryIdx][3] = "";
        data[summaryIdx][4] = "";
        data[summaryIdx][5] = totalDays;
        data[summaryIdx][6] = UIHelper.formatMoney(totalIncome);

        tblBill.setModel(UIHelper.readOnlyTableModel(data, columnNames));
        UIHelper.alignColumn(tblBill, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBill, 2, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBill, 3, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBill, 4, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblBill, 5, SwingConstants.CENTER);
        UIHelper.alignColumn(tblBill, 6, SwingConstants.RIGHT);

        lblSummary.setText(listBooking.size() + " checked-in stay(s) \u2022 " + totalDays
                + " total nights \u2022 Total Revenue: " + UIHelper.formatMoney(totalIncome));
    }
}
