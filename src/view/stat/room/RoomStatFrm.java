package view.stat.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import model.RoomStat;
import model.User;
import service.StatService;
import view.common.BackgroundTask;
import view.common.DatePickerField;
import view.common.SimpleBarChartPanel;
import view.common.ThemeManager;
import view.common.UIHelper;

public class RoomStatFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private ArrayList<RoomStat> listRoomStat = new ArrayList<RoomStat>();
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private DatePickerField dpStart;
    private DatePickerField dpEnd;
    private JComboBox<String> cbxSort;
    private JButton btnStat;
    private JButton btnViewDetail;
    private JButton btnBack;
    private JTable tblStat;
    private SimpleBarChartPanel chartPanel;
    private JLabel lblKpiRevenue;
    private JLabel lblKpiDays;
    private JLabel lblKpiAvgFill;

    public RoomStatFrm(User user) {
        this(user, "By revenue");
    }

    public RoomStatFrm(User user, String initialSortType) {
        super("Room Statistics");
        this.user = user;
        UIHelper.initFrame(this, 1020, 680);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Room Performance Statistics",
                "Analyze room revenue, occupied nights, and occupancy fill rate", user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        // Top section: filter + KPIs
        JPanel topStack = new JPanel(new BorderLayout(0, 12));
        topStack.setOpaque(false);

        JPanel filterCard = UIHelper.createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterCard.add(UIHelper.createFieldLabel("From:"));
        dpStart = new DatePickerField(LocalDate.now().withDayOfMonth(1));
        filterCard.add(dpStart);

        filterCard.add(UIHelper.createFieldLabel("To:"));
        dpEnd = new DatePickerField(LocalDate.now().plusDays(1));
        filterCard.add(dpEnd);

        filterCard.add(UIHelper.createFieldLabel("Metric:"));
        cbxSort = new JComboBox<String>(new String[] { "By revenue", "By occupied days", "By fill rate" });
        if (initialSortType != null) {
            cbxSort.setSelectedItem(initialSortType);
        }
        filterCard.add(cbxSort);

        btnStat = UIHelper.createPrimaryButton("Generate Report");
        btnStat.addActionListener(e -> runReport());
        filterCard.add(btnStat);
        topStack.add(filterCard, BorderLayout.NORTH);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);
        lblKpiRevenue = new JLabel("0");
        lblKpiDays = new JLabel("0");
        lblKpiAvgFill = new JLabel("0%");
        kpiRow.add(UIHelper.createKpiCard("Total Room Revenue", lblKpiRevenue, ThemeManager.PRIMARY));
        kpiRow.add(UIHelper.createKpiCard("Total Occupied Nights", lblKpiDays, ThemeManager.SUCCESS));
        kpiRow.add(UIHelper.createKpiCard("Average Fill Rate", lblKpiAvgFill, ThemeManager.ACCENT_GOLD));
        topStack.add(kpiRow, BorderLayout.SOUTH);

        body.add(topStack, BorderLayout.NORTH);

        // Center: Chart + Table
        JPanel chartCard = UIHelper.createCardPanel(new BorderLayout());
        chartPanel = new SimpleBarChartPanel();
        chartCard.add(chartPanel, BorderLayout.CENTER);

        JPanel tableCard = UIHelper.createCardPanel(new BorderLayout(0, 8));
        tblStat = new JTable();
        UIHelper.styleTable(tblStat);
        tblStat.getSelectionModel().addListSelectionListener(
                e -> btnViewDetail.setEnabled(tblStat.getSelectedRow() >= 0));
        UIHelper.onDoubleClick(tblStat, row -> openDetail());
        tableCard.add(UIHelper.wrapTable(tblStat), BorderLayout.CENTER);

        JLabel hint = new JLabel("Double-click a room row or click 'View Room Details' to inspect individual bookings.");
        hint.setFont(ThemeManager.FONT_SMALL);
        hint.setForeground(ThemeManager.TEXT_MUTED);
        tableCard.add(hint, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartCard, tableCard);
        split.setResizeWeight(0.42);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        btnViewDetail = UIHelper.createPrimaryButton("View Room Details \u2192");
        btnViewDetail.setEnabled(false);
        btnViewDetail.addActionListener(e -> openDetail());
        btnBack = UIHelper.createSecondaryButton("\u2190 Back");
        btnBack.addActionListener(e -> {
            new SelectStatFrm(user).setVisible(true);
            dispose();
        });
        footer.add(btnViewDetail);
        footer.add(btnBack);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnStat);
    }

    private void runReport() {
        LocalDateTime start;
        LocalDateTime end;
        try {
            start = dpStart.getLocalDateTime();
            end = dpEnd.getLocalDateTime();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date format! Use the calendar picker or enter dd/MM/yyyy.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sortType = (String) cbxSort.getSelectedItem();
        BackgroundTask.run(this, () -> new StatService().getRoomStat(start, end, sortType),
                stats -> showStats(start, end, sortType, stats), btnStat);
    }

    private void showStats(LocalDateTime start, LocalDateTime end, String sortType, ArrayList<RoomStat> stats) {
        this.startDate = start;
        this.endDate = end;
        this.listRoomStat = stats;

        String[] columnNames = { "No.", "Room", "Type", "Description", "Occupied Nights", "Fill Rate (%)", "Revenue" };
        Object[][] value = new Object[listRoomStat.size()][7];
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalDays = 0;
        double sumFill = 0;
        List<SimpleBarChartPanel.BarItem> chartItems = new ArrayList<SimpleBarChartPanel.BarItem>();

        for (int i = 0; i < listRoomStat.size(); i++) {
            RoomStat rs = listRoomStat.get(i);
            totalRevenue = totalRevenue.add(rs.getTotalIncome());
            totalDays += rs.getTotalDay();
            sumFill += rs.getFillRate();

            value[i][0] = i + 1;
            value[i][1] = rs.getName();
            value[i][2] = rs.getType();
            value[i][3] = rs.getDes();
            value[i][4] = rs.getTotalDay();
            value[i][5] = String.format("%.1f%%", rs.getFillRate());
            value[i][6] = UIHelper.formatMoney(rs.getTotalIncome());

            double chartVal;
            if ("By occupied days".equalsIgnoreCase(sortType)) {
                chartVal = rs.getTotalDay();
            } else if ("By fill rate".equalsIgnoreCase(sortType)) {
                chartVal = Math.round(rs.getFillRate() * 10.0) / 10.0;
            } else {
                chartVal = rs.getTotalIncome().doubleValue();
            }
            chartItems.add(new SimpleBarChartPanel.BarItem("Rm " + rs.getName(), chartVal));
        }

        tblStat.setModel(UIHelper.readOnlyTableModel(value, columnNames));
        UIHelper.alignColumn(tblStat, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblStat, 2, SwingConstants.CENTER);
        UIHelper.alignColumn(tblStat, 4, SwingConstants.CENTER);
        UIHelper.alignColumn(tblStat, 5, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblStat, 6, SwingConstants.RIGHT);
        btnViewDetail.setEnabled(false);

        lblKpiRevenue.setText(UIHelper.formatMoney(totalRevenue));
        lblKpiDays.setText(String.valueOf(totalDays));
        double avgFill = listRoomStat.isEmpty() ? 0 : sumFill / listRoomStat.size();
        lblKpiAvgFill.setText(String.format("%.1f%%", avgFill));

        String suffix = "By fill rate".equalsIgnoreCase(sortType) ? "%" : "";
        java.awt.Color barColor = "By occupied days".equalsIgnoreCase(sortType) ? ThemeManager.SUCCESS
                : ("By fill rate".equalsIgnoreCase(sortType) ? ThemeManager.ACCENT_GOLD : ThemeManager.PRIMARY);
        chartPanel.setData("Room Statistics (" + sortType + ")", suffix, barColor, chartItems);
    }

    private void openDetail() {
        int row = tblStat.getSelectedRow();
        if (row >= 0 && row < listRoomStat.size() && startDate != null && endDate != null) {
            RoomStat selectedRoom = listRoomStat.get(row);
            new RoomDetailFrm(user, selectedRoom, startDate, endDate).setVisible(true);
            dispose();
        }
    }
}
