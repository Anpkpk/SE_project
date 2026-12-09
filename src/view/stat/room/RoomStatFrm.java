package view.stat.room;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import model.RoomStat;
import model.User;
import service.StatService;
import view.common.BackgroundTask;

public class RoomStatFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private User user;
    private ArrayList<RoomStat> listRoomStat;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private JTextField txtSD;
    private JTextField txtED;
    private JButton btnStat;
    private JButton btnBack;
    private JTable tblStat;
    private RoomStatFrm mainFrm;

    public RoomStatFrm(User user) {
        super("Room statistic by revenue");
        this.user = user;
        this.mainFrm = this;
        this.listRoomStat = new ArrayList<RoomStat>();

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Room statistic by revenue");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel pnInput = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        pnInput.add(new JLabel("Start date (dd/MM/yyyy):"));
        txtSD = new JTextField(10);
        pnInput.add(txtSD);
        pnInput.add(new JLabel("End date (dd/MM/yyyy):"));
        txtED = new JTextField(10);
        pnInput.add(txtED);
        btnStat = new JButton("View");
        btnStat.addActionListener(this);
        pnInput.add(btnStat);
        pnMain.add(pnInput);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        tblStat = new JTable();
        JScrollPane scrollPane = new JScrollPane(tblStat);
        scrollPane.setPreferredSize(new Dimension(640, 240));
        tblStat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblStat.rowAtPoint(e.getPoint());
                int col = tblStat.columnAtPoint(e.getPoint());
                if (row >= 0 && row < listRoomStat.size()
                        && col >= 0 && col < tblStat.getColumnCount()) {
                    RoomStat selectedRoom = listRoomStat.get(row);
                    (new RoomDetailFrm(user, selectedRoom, startDate, endDate)).setVisible(true);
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
        this.setSize(700, 420);
        this.setLocationRelativeTo(null);
        this.getRootPane().setDefaultButton(btnStat);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnBack)) {
            (new SelectStatFrm(user)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnStat)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
            LocalDateTime start;
            LocalDateTime end;
            try {
                start = LocalDate.parse(txtSD.getText().trim(), formatter).atStartOfDay();
                end = LocalDate.parse(txtED.getText().trim(), formatter).atStartOfDay();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid date format! Please enter dates in dd/MM/yyyy format (e.g. 01/05/2020).");
                return;
            }

            BackgroundTask.run(this, () -> new StatService().getRoomStat(start, end),
                    stats -> showStats(start, end, stats), btnStat);
        }
    }

    private void showStats(LocalDateTime start, LocalDateTime end, ArrayList<RoomStat> stats) {
        startDate = start;
        endDate = end;
        listRoomStat = stats;

        String[] columnNames = { "No.", "Name", "Type", "Description", "Total day", "Income" };
        String[][] value = new String[listRoomStat.size()][6];
        for (int i = 0; i < listRoomStat.size(); i++) {
            RoomStat rs = listRoomStat.get(i);
            value[i][0] = String.valueOf(i + 1);
            value[i][1] = rs.getName();
            value[i][2] = rs.getType();
            value[i][3] = rs.getDes();
            value[i][4] = String.valueOf(rs.getTotalDay());
            value[i][5] = rs.getTotalIncome().toPlainString();
        }
        DefaultTableModel model = new DefaultTableModel(value, columnNames) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblStat.setModel(model);
    }
}
