package view.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Room;
import model.User;
import service.RoomService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;

public class SearchRoomFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private ArrayList<Room> listRoom = new ArrayList<Room>();
    private JTextField txtKey;
    private JButton btnSearch;
    private JButton btnEdit;
    private JButton btnBack;
    private JTable tblResult;

    public SearchRoomFrm(User user) {
        super("Search Room");
        this.user = user;
        UIHelper.initFrame(this, 760, 480);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Search Room", "Find a room by name and double-click or click Edit", user),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel card = UIHelper.createCardPanel(new BorderLayout(0, 12));
        JPanel pnSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnSearch.setOpaque(false);
        pnSearch.add(UIHelper.createFieldLabel("Room name:"));
        txtKey = new JTextField(22);
        UIHelper.setPlaceholder(txtKey, "e.g. 101");
        pnSearch.add(txtKey);
        btnSearch = UIHelper.createPrimaryButton("Search");
        btnSearch.addActionListener(e -> doSearch());
        pnSearch.add(btnSearch);
        card.add(pnSearch, BorderLayout.NORTH);

        tblResult = new JTable();
        UIHelper.styleTable(tblResult);
        tblResult.getSelectionModel().addListSelectionListener(e -> btnEdit.setEnabled(tblResult.getSelectedRow() >= 0));
        UIHelper.onDoubleClick(tblResult, row -> openSelected());
        card.add(UIHelper.wrapTable(tblResult), BorderLayout.CENTER);

        JLabel hint = new JLabel("Double-click a room or click 'Edit Selected' to proceed.");
        hint.setFont(ThemeManager.FONT_SMALL);
        hint.setForeground(ThemeManager.TEXT_MUTED);
        card.add(hint, BorderLayout.SOUTH);
        body.add(card, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        btnEdit = UIHelper.createPrimaryButton("Edit Selected");
        btnEdit.setEnabled(false);
        btnEdit.addActionListener(e -> openSelected());
        btnBack = UIHelper.createSecondaryButton("\u2190 Back");
        btnBack.addActionListener(e -> {
            new ManageRoomFrm(user).setVisible(true);
            dispose();
        });
        bottom.add(btnEdit);
        bottom.add(btnBack);
        body.add(bottom, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSearch);
    }

    private void doSearch() {
        String key = txtKey.getText();
        BackgroundTask.run(this, () -> new RoomService().searchRoom(key),
                rooms -> showRooms(key, rooms), btnSearch);
    }

    private void openSelected() {
        int row = tblResult.getSelectedRow();
        if (row >= 0 && row < listRoom.size()) {
            new EditRoomFrm(user, listRoom.get(row)).setVisible(true);
            dispose();
        }
    }

    private void showRooms(String key, ArrayList<Room> rooms) {
        listRoom = rooms;
        String[] columnNames = { "ID", "Name", "Type", "Price", "Description" };
        Object[][] value = new Object[listRoom.size()][5];
        for (int i = 0; i < listRoom.size(); i++) {
            Room rm = listRoom.get(i);
            value[i][0] = rm.getId();
            value[i][1] = rm.getName();
            value[i][2] = rm.getType();
            value[i][3] = UIHelper.formatMoney(rm.getPrice());
            value[i][4] = rm.getDes();
        }
        tblResult.setModel(UIHelper.readOnlyTableModel(value, columnNames));
        UIHelper.alignColumn(tblResult, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblResult, 3, SwingConstants.RIGHT);
        btnEdit.setEnabled(false);

        if (listRoom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No rooms found matching \"" + key.trim() + "\"!");
        }
    }
}
