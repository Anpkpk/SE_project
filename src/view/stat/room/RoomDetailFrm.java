package view.stat.room;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.BookedRoom;
import model.Booking;
import model.RoomStat;
import model.User;
import service.BookingService;
import view.common.BackgroundTask;
import view.user.ManagerHomeFrm;

public class RoomDetailFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private User user;
    private JTable tblBill;
    private JButton btnOK;
    private JButton btnBack;

    public RoomDetailFrm(User user, RoomStat roomStat, LocalDateTime startDate, LocalDateTime endDate) {
        super("Room detail statistic");
        this.user = user;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Room detail statistic: Room " + roomStat.getName());
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel lblRange = new JLabel("Period: " + startDate.format(formatter) + " - " + endDate.format(formatter));
        lblRange.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnMain.add(lblRange);
        pnMain.add(Box.createRigidArea(new Dimension(0, 12)));

        tblBill = new JTable();
        JScrollPane scrollPane = new JScrollPane(tblBill);
        scrollPane.setPreferredSize(new Dimension(640, 230));
        pnMain.add(scrollPane);
        pnMain.add(Box.createRigidArea(new Dimension(0, 12)));

        btnOK = new JButton("OK");
        btnBack = new JButton("Back");
        btnOK.addActionListener(this);
        btnBack.addActionListener(this);

        JPanel pnButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnButtons.add(btnOK);
        pnButtons.add(btnBack);
        pnMain.add(pnButtons);

        this.setContentPane(pnMain);
        this.setSize(700, 400);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        BackgroundTask.run(this,
                () -> new BookingService().getBookingOfRoom(roomStat.getId(), startDate, endDate),
                this::showBookings);
    }

    private void showBookings(ArrayList<Booking> listBooking) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String[] columnNames = { "No.", "Client", "Start", "End", "Price", "Days", "Income" };
        String[][] data = new String[listBooking.size() + 1][7];
        int totalDays = 0;
        BigDecimal totalIncome = BigDecimal.ZERO;

        for (int i = 0; i < listBooking.size(); i++) {
            Booking b = listBooking.get(i);
            BookedRoom br = b.getBookedRoom().get(0);
            int days = br.getTotalDay();
            BigDecimal income = b.getTotal();
            totalDays += days;
            totalIncome = totalIncome.add(income);

            data[i][0] = String.valueOf(i + 1);
            data[i][1] = b.getClient() != null ? b.getClient().getName() : "";
            data[i][2] = br.getCheckin() != null ? br.getCheckin().format(formatter) : "";
            data[i][3] = br.getCheckout() != null ? br.getCheckout().format(formatter) : "";
            data[i][4] = br.getPrice().toPlainString();
            data[i][5] = String.valueOf(days);
            data[i][6] = income.toPlainString();
        }

        // Summary row
        int summaryIdx = listBooking.size();
        data[summaryIdx][0] = "";
        data[summaryIdx][1] = "Total";
        data[summaryIdx][2] = "";
        data[summaryIdx][3] = "";
        data[summaryIdx][4] = "";
        data[summaryIdx][5] = String.valueOf(totalDays);
        data[summaryIdx][6] = totalIncome.toPlainString();

        tblBill.setModel(new DefaultTableModel(data, columnNames) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnOK)) {
            (new ManagerHomeFrm(user)).setVisible(true);
            this.dispose();
        } else if (btnClicked.equals(btnBack)) {
            (new RoomStatFrm(user)).setVisible(true);
            this.dispose();
        }
    }
}
