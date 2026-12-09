package view.booking;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.BookedRoom;
import model.Booking;
import model.Room;
import model.User;
import service.RoomService;
import view.common.BackgroundTask;
import view.user.SellerHomeFrm;

public class SearchFreeRoomFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private User user;
    private ArrayList<Room> listRoom;
    private LocalDateTime checkinDate;
    private LocalDateTime checkoutDate;
    private JTextField txtCheckin;
    private JTextField txtCheckout;
    private JButton btnSearch;
    private JButton btnBack;
    private JTable tblRoom;
    private SearchFreeRoomFrm mainFrm;

    public SearchFreeRoomFrm(User user) {
        super("Search free room");
        this.user = user;
        this.mainFrm = this;
        this.listRoom = new ArrayList<Room>();

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Search free rooms");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel pnInput = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        pnInput.add(new JLabel("Check-in (dd/MM/yyyy):"));
        txtCheckin = new JTextField(10);
        pnInput.add(txtCheckin);
        pnInput.add(new JLabel("Check-out (dd/MM/yyyy):"));
        txtCheckout = new JTextField(10);
        pnInput.add(txtCheckout);
        btnSearch = new JButton("Search");
        btnSearch.addActionListener(this);
        pnInput.add(btnSearch);
        pnMain.add(pnInput);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        tblRoom = new JTable();
        JScrollPane scrollPane = new JScrollPane(tblRoom);
        scrollPane.setPreferredSize(new Dimension(620, 230));
        tblRoom.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblRoom.rowAtPoint(e.getPoint());
                int col = tblRoom.columnAtPoint(e.getPoint());
                if (row >= 0 && row < listRoom.size()
                        && col >= 0 && col < tblRoom.getColumnCount()) {
                    Room selectedRoom = listRoom.get(row);
                    Booking booking = new Booking();
                    booking.setCreator(user);
                    booking.setBookedDate(LocalDateTime.now());
                    booking.setSaleoff(BigDecimal.ZERO);
                    booking.setNote("");

                    BookedRoom br = new BookedRoom();
                    br.setRoom(selectedRoom);
                    br.setCheckin(checkinDate);
                    br.setCheckout(checkoutDate);
                    br.setPrice(selectedRoom.getPrice());
                    br.setSaleoff(BigDecimal.ZERO);
                    br.setChecked(false);
                    booking.getBookedRoom().add(br);

                    (new SearchClientFrm(booking)).setVisible(true);
                    mainFrm.dispose();
                }
            }
        });
        pnMain.add(scrollPane);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel pnBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBack = new JButton("Back");
        btnBack.addActionListener(this);
        pnBottom.add(btnBack);
        pnMain.add(pnBottom);

        this.setContentPane(pnMain);
        this.setSize(680, 400);
        this.setLocationRelativeTo(null);
        this.getRootPane().setDefaultButton(btnSearch);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnBack)) {
            (new SellerHomeFrm(user)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnSearch)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
            LocalDateTime checkin;
            LocalDateTime checkout;
            try {
                checkin = LocalDate.parse(txtCheckin.getText().trim(), formatter).atStartOfDay();
                checkout = LocalDate.parse(txtCheckout.getText().trim(), formatter).atStartOfDay();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid date format! Please enter dates in dd/MM/yyyy format (e.g. 30/04/2020).");
                return;
            }

            BackgroundTask.run(this, () -> new RoomService().searchFreeRoom(checkin, checkout),
                    rooms -> showRooms(checkin, checkout, rooms), btnSearch);
        }
    }

    private void showRooms(LocalDateTime checkin, LocalDateTime checkout, ArrayList<Room> rooms) {
        checkinDate = checkin;
        checkoutDate = checkout;
        listRoom = rooms;

        String[] columnNames = { "Id", "Name", "Type", "Price", "Description" };
        String[][] value = new String[listRoom.size()][5];
        for (int i = 0; i < listRoom.size(); i++) {
            Room rm = listRoom.get(i);
            value[i][0] = String.valueOf(rm.getId());
            value[i][1] = rm.getName();
            value[i][2] = rm.getType();
            value[i][3] = rm.getPrice().toPlainString();
            value[i][4] = rm.getDes();
        }
        DefaultTableModel model = new DefaultTableModel(value, columnNames) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRoom.setModel(model);

        if (listRoom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No free rooms available for the selected period!");
        }
    }
}
