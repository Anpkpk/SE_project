package view.room;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import dao.RoomDAO;
import model.Room;
import model.User;

public class SearchRoomFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private ArrayList<Room> listRoom;
    private JTextField txtKey;
    private JButton btnSearch;
    private JButton btnBack;
    private JTable tblResult;
    private User user;
    private SearchRoomFrm mainFrm;

    public SearchRoomFrm(User user) {
        super("Search room to edit");
        this.user = user;
        this.mainFrm = this;
        this.listRoom = new ArrayList<Room>();

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblHome = new JLabel("Search a room to edit");
        lblHome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHome.setFont(lblHome.getFont().deriveFont(20.0f));
        pnMain.add(lblHome);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel pn1 = new JPanel();
        pn1.setLayout(new BoxLayout(pn1, BoxLayout.X_AXIS));
        pn1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pn1.add(new JLabel("Room name: "));
        txtKey = new JTextField();
        pn1.add(txtKey);
        pn1.add(Box.createRigidArea(new Dimension(8, 0)));
        btnSearch = new JButton("Search");
        btnSearch.addActionListener(this);
        pn1.add(btnSearch);
        pnMain.add(pn1);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel pn2 = new JPanel();
        pn2.setLayout(new BoxLayout(pn2, BoxLayout.Y_AXIS));
        tblResult = new JTable();
        JScrollPane scrollPane = new JScrollPane(tblResult);
        tblResult.setFillsViewportHeight(false);
        scrollPane.setPreferredSize(new Dimension(560, 220));
        tblResult.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = tblResult.columnAtPoint(e.getPoint());
                int row = tblResult.rowAtPoint(e.getPoint());
                if (row >= 0 && row < listRoom.size()
                        && column >= 0 && column < tblResult.getColumnCount()) {
                    (new EditRoomFrm(user, listRoom.get(row))).setVisible(true);
                    mainFrm.dispose();
                }
            }
        });
        pn2.add(scrollPane);
        pnMain.add(pn2);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel pnBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBack = new JButton("Back");
        btnBack.addActionListener(this);
        pnBottom.add(btnBack);
        pnMain.add(pnBottom);

        this.add(pnMain);
        this.setSize(620, 380);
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
            (new ManageRoomFrm(user)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnSearch)) {
            String key = txtKey.getText();
            if (key == null || key.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a room name keyword!");
                return;
            }
            RoomDAO rd = new RoomDAO();
            listRoom = rd.searchRoom(key.trim());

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
            DefaultTableModel tableModel = new DefaultTableModel(value, columnNames) {
                private static final long serialVersionUID = 1L;

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tblResult.setModel(tableModel);

            if (listRoom.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No rooms found matching \"" + key.trim() + "\"!");
            }
        }
    }
}
