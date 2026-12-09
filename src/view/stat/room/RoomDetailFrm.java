package view.stat.room;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import dao.BookingDAO;
import model.BookedRoom;
import model.Booking;
import model.RoomStat;
import model.User;
import view.user.ManagerHomeFrm;

public class RoomDetailFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private User user;
    private JTable tblBill;
    private JButton btnOK;
    private JButton btnBack;

    public RoomDetailFrm(User user, RoomStat roomStat, Date startDate, Date endDate) {
        super("Room detail statistic");
        this.user = user;

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Room detail statistic: Room " + roomStat.getName());
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel lblRange = new JLabel("Period: " + sdf.format(startDate) + " - " + sdf.format(endDate));
        lblRange.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnMain.add(lblRange);
        pnMain.add(Box.createRigidArea(new Dimension(0, 12)));

        BookingDAO bd = new BookingDAO();
        ArrayList<Booking> listBooking = bd.getBookingOfRoom(roomStat.getId(), startDate, endDate);

        String[] columnNames = { "No.", "Client", "Start", "End", "Price", "Days", "Income" };
        String[][] data = new String[listBooking.size() + 1][7];
        int totalDays = 0;
        float totalIncome = 0f;

        for (int i = 0; i < listBooking.size(); i++) {
            Booking b = listBooking.get(i);
            BookedRoom br = b.getBookedRoom().get(0);
            int days = br.getTotalDay();
            float income = b.getTotal();
            totalDays += days;
            totalIncome += income;

            data[i][0] = String.valueOf(i + 1);
            data[i][1] = b.getClient() != null ? b.getClient().getName() : "";
            data[i][2] = sdf.format(br.getCheckin());
            data[i][3] = sdf.format(br.getCheckout());
            data[i][4] = String.valueOf(br.getPrice());
            data[i][5] = String.valueOf(days);
            data[i][6] = String.valueOf(income);
        }

        // Summary row
        int summaryIdx = listBooking.size();
        data[summaryIdx][0] = "";
        data[summaryIdx][1] = "Total";
        data[summaryIdx][2] = "";
        data[summaryIdx][3] = "";
        data[summaryIdx][4] = "";
        data[summaryIdx][5] = String.valueOf(totalDays);
        data[summaryIdx][6] = String.valueOf(totalIncome);

        tblBill = new JTable(new DefaultTableModel(data, columnNames) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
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
