package view.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
import view.user.ManagerHomeFrm;

public class ManageRoomFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private ArrayList<Room> allRooms = new ArrayList<Room>();
    private ArrayList<Room> displayedRooms = new ArrayList<Room>();

    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnBack;
    private JTable tblRooms;
    private JLabel lblKpiTotal;
    private JLabel lblKpiAvgPrice;
    private JLabel lblKpiMaxPrice;

    public ManageRoomFrm(User user) {
        super("Room Management");
        this.user = user;
        UIHelper.initFrame(this, 920, 600);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Room Management",
                "Add, edit, search, and remove hotel rooms", user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        // KPI row
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        lblKpiTotal = new JLabel("0");
        lblKpiAvgPrice = new JLabel("0");
        lblKpiMaxPrice = new JLabel("0");
        kpiRow.add(UIHelper.createKpiCard("Total Rooms", lblKpiTotal, ThemeManager.PRIMARY));
        kpiRow.add(UIHelper.createKpiCard("Average Nightly Rate", lblKpiAvgPrice, ThemeManager.ACCENT_GOLD));
        kpiRow.add(UIHelper.createKpiCard("Highest Room Rate", lblKpiMaxPrice, ThemeManager.SUCCESS));
        body.add(kpiRow, BorderLayout.NORTH);

        // Main card
        JPanel card = UIHelper.createCardPanel(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        txtSearch = new JTextField(20);
        UIHelper.setPlaceholder(txtSearch, "Filter by room name or type...");
        txtSearch.addActionListener(e -> applyFilter());
        btnSearch = UIHelper.createPrimaryButton("Filter");
        btnSearch.addActionListener(e -> applyFilter());
        btnRefresh = UIHelper.createSecondaryButton("Reset");
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadAllRooms();
        });
        searchLeft.add(txtSearch);
        searchLeft.add(btnSearch);
        searchLeft.add(btnRefresh);

        JPanel actionsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsRight.setOpaque(false);
        btnAdd = UIHelper.createSuccessButton("+ Add Room");
        btnEdit = UIHelper.createPrimaryButton("Edit Selected");
        btnDelete = UIHelper.createDangerButton("Delete Selected");
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);

        btnAdd.addActionListener(e -> {
            new EditRoomFrm(user, null).setVisible(true);
            dispose();
        });
        btnEdit.addActionListener(e -> openEditSelected());
        btnDelete.addActionListener(e -> deleteSelected());

        actionsRight.add(btnAdd);
        actionsRight.add(btnEdit);
        actionsRight.add(btnDelete);

        toolbar.add(searchLeft, BorderLayout.WEST);
        toolbar.add(actionsRight, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        tblRooms = new JTable();
        UIHelper.styleTable(tblRooms);
        tblRooms.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = tblRooms.getSelectedRow() >= 0;
            btnEdit.setEnabled(hasSelection);
            btnDelete.setEnabled(hasSelection);
        });
        UIHelper.onDoubleClick(tblRooms, row -> openEditSelected());
        card.add(UIHelper.wrapTable(tblRooms), BorderLayout.CENTER);

        JLabel lblHint = new JLabel("Tip: Double-click a room row or select and click 'Edit Selected' to modify.");
        lblHint.setFont(ThemeManager.FONT_SMALL);
        lblHint.setForeground(ThemeManager.TEXT_MUTED);
        card.add(lblHint, BorderLayout.SOUTH);

        body.add(card, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Dashboard");
        btnBack.addActionListener(e -> {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        });
        footer.add(btnBack);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        loadAllRooms();
    }

    private void loadAllRooms() {
        BackgroundTask.run(this, () -> new RoomService().getAllRooms(), rooms -> {
            this.allRooms = rooms;
            updateKpis(rooms);
            applyFilter();
        }, btnRefresh);
    }

    private void updateKpis(ArrayList<Room> rooms) {
        lblKpiTotal.setText(String.valueOf(rooms.size()));
        if (rooms.isEmpty()) {
            lblKpiAvgPrice.setText("0");
            lblKpiMaxPrice.setText("0");
            return;
        }
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal max = BigDecimal.ZERO;
        for (Room r : rooms) {
            BigDecimal p = r.getPrice() != null ? r.getPrice() : BigDecimal.ZERO;
            sum = sum.add(p);
            if (p.compareTo(max) > 0) {
                max = p;
            }
        }
        BigDecimal avg = sum.divide(BigDecimal.valueOf(rooms.size()), 0, RoundingMode.HALF_UP);
        lblKpiAvgPrice.setText(UIHelper.formatMoney(avg));
        lblKpiMaxPrice.setText(UIHelper.formatMoney(max));
    }

    private void applyFilter() {
        String key = txtSearch.getText().trim().toLowerCase();
        displayedRooms = new ArrayList<Room>();
        for (Room r : allRooms) {
            if (key.isEmpty()
                    || (r.getName() != null && r.getName().toLowerCase().contains(key))
                    || (r.getType() != null && r.getType().toLowerCase().contains(key))
                    || (r.getDes() != null && r.getDes().toLowerCase().contains(key))) {
                displayedRooms.add(r);
            }
        }
        String[] cols = { "ID", "Room Name", "Type", "Price / Night", "Description" };
        Object[][] data = new Object[displayedRooms.size()][5];
        for (int i = 0; i < displayedRooms.size(); i++) {
            Room r = displayedRooms.get(i);
            data[i][0] = r.getId();
            data[i][1] = r.getName();
            data[i][2] = r.getType();
            data[i][3] = UIHelper.formatMoney(r.getPrice());
            data[i][4] = r.getDes();
        }
        tblRooms.setModel(UIHelper.readOnlyTableModel(data, cols));
        UIHelper.alignColumn(tblRooms, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRooms, 2, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRooms, 3, SwingConstants.RIGHT);
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    private void openEditSelected() {
        int row = tblRooms.getSelectedRow();
        if (row >= 0 && row < displayedRooms.size()) {
            new EditRoomFrm(user, displayedRooms.get(row)).setVisible(true);
            dispose();
        }
    }

    private void deleteSelected() {
        int row = tblRooms.getSelectedRow();
        if (row < 0 || row >= displayedRooms.size()) {
            return;
        }
        Room room = displayedRooms.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete room \"" + room.getName() + "\" (" + room.getType() + ")?\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        BackgroundTask.run(this, () -> {
            new RoomService().deleteRoom(room.getId());
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this, "Room \"" + room.getName() + "\" deleted successfully!");
            loadAllRooms();
        }, btnDelete, btnEdit, btnAdd);
    }
}
