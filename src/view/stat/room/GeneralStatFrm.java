package view.stat.room;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import model.StatRow;
import model.User;
import service.StatService;
import view.common.BackgroundTask;
import view.common.DatePickerField;
import view.common.SimpleBarChartPanel;
import view.common.ThemeManager;
import view.common.UIHelper;

/**
 * Unified statistics report viewer for Service, Client, Income (by month/quarter/year), and Hotel reports.
 */
public class GeneralStatFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private final String category;
    private final String metricType;

    private DatePickerField dpStart;
    private DatePickerField dpEnd;
    private JButton btnView;
    private JTable tblStat;
    private SimpleBarChartPanel chartPanel;
    private JLabel lblKpi1;
    private JLabel lblKpi2;
    private JLabel lblKpi3;

    public GeneralStatFrm(User user, String category, String metricType) {
        super(category + " Statistics - " + metricType);
        this.user = user;
        this.category = category;
        this.metricType = metricType;
        UIHelper.initFrame(this, 1000, 660);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar(category + " Statistics (" + metricType + ")",
                "Select a date range to view detailed breakdown and chart", user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel topStack = new JPanel(new BorderLayout(0, 12));
        topStack.setOpaque(false);

        JPanel filterCard = UIHelper.createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterCard.add(UIHelper.createFieldLabel("From:"));
        dpStart = new DatePickerField(LocalDate.now().withDayOfYear(1));
        filterCard.add(dpStart);

        filterCard.add(UIHelper.createFieldLabel("To:"));
        dpEnd = new DatePickerField(LocalDate.now().plusDays(1));
        filterCard.add(dpEnd);

        btnView = UIHelper.createPrimaryButton("Generate Report");
        btnView.addActionListener(e -> runReport());
        filterCard.add(btnView);
        topStack.add(filterCard, BorderLayout.NORTH);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);
        lblKpi1 = new JLabel("0");
        lblKpi2 = new JLabel("0");
        lblKpi3 = new JLabel("\u2014");
        kpiRow.add(UIHelper.createKpiCard("Total Revenue", lblKpi1, ThemeManager.PRIMARY));
        kpiRow.add(UIHelper.createKpiCard(secondaryKpiTitle(), lblKpi2, ThemeManager.SUCCESS));
        kpiRow.add(UIHelper.createKpiCard("Top Entry", lblKpi3, ThemeManager.ACCENT_GOLD));
        topStack.add(kpiRow, BorderLayout.SOUTH);
        body.add(topStack, BorderLayout.NORTH);

        JPanel chartCard = UIHelper.createCardPanel(new BorderLayout());
        chartPanel = new SimpleBarChartPanel();
        chartCard.add(chartPanel, BorderLayout.CENTER);

        JPanel tableCard = UIHelper.createCardPanel(new BorderLayout());
        tblStat = new JTable();
        UIHelper.styleTable(tblStat);
        tableCard.add(UIHelper.wrapTable(tblStat), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartCard, tableCard);
        split.setResizeWeight(0.42);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton btnBack = UIHelper.createSecondaryButton("\u2190 Back");
        btnBack.addActionListener(e -> {
            new SelectStatFrm(user).setVisible(true);
            dispose();
        });
        footer.add(btnBack);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnView);
    }

    private String secondaryKpiTitle() {
        if ("Service".equalsIgnoreCase(category)) {
            return "Total Units Sold";
        }
        if ("Client".equalsIgnoreCase(category)) {
            return "Total Stays";
        }
        if ("Income".equalsIgnoreCase(category)) {
            return "Total Occupied Nights";
        }
        return "Average Fill Rate";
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

        BackgroundTask.run(this, () -> {
            StatService svc = new StatService();
            if ("Service".equalsIgnoreCase(category)) {
                return svc.getServiceStat(start, end, "By quantity".equalsIgnoreCase(metricType));
            }
            if ("Client".equalsIgnoreCase(category)) {
                return svc.getClientStat(start, end, "By number of stays".equalsIgnoreCase(metricType));
            }
            if ("Income".equalsIgnoreCase(category)) {
                String gran = "By quarter".equalsIgnoreCase(metricType) ? "quarter"
                        : ("By year".equalsIgnoreCase(metricType) ? "year" : "month");
                return svc.getIncomeByPeriod(start, end, gran);
            }
            return svc.getHotelStat(start, end, "By fill rate".equalsIgnoreCase(metricType));
        }, this::renderRows, btnView);
    }

    private void renderRows(ArrayList<StatRow> rows) {
        String[] cols;
        if ("Service".equalsIgnoreCase(category)) {
            cols = new String[] { "No.", "Service", "Unit", "Quantity Used", "Revenue" };
        } else if ("Client".equalsIgnoreCase(category)) {
            cols = new String[] { "No.", "Client Name", "Telephone", "Stays", "Total Spent" };
        } else if ("Income".equalsIgnoreCase(category)) {
            cols = new String[] { "No.", "Period", "Bookings", "Occupied Nights", "Revenue" };
        } else {
            cols = new String[] { "No.", "Hotel", "Rating & Rooms", "Occupied Nights", "Fill Rate (%)", "Revenue" };
        }

        boolean isHotel = "Hotel".equalsIgnoreCase(category);
        Object[][] data = new Object[rows.size()][cols.length];
        BigDecimal totalRev = BigDecimal.ZERO;
        int totalCount = 0;
        double sumRate = 0;
        List<SimpleBarChartPanel.BarItem> chartItems = new ArrayList<SimpleBarChartPanel.BarItem>();

        for (int i = 0; i < rows.size(); i++) {
            StatRow r = rows.get(i);
            totalRev = totalRev.add(r.getRevenue());
            totalCount += r.getCountMetric();
            sumRate += r.getRateMetric();

            data[i][0] = i + 1;
            data[i][1] = r.getLabel();
            data[i][2] = r.getSubLabel();
            data[i][3] = r.getCountMetric();
            if (isHotel) {
                data[i][4] = String.format("%.1f%%", r.getRateMetric());
                data[i][5] = UIHelper.formatMoney(r.getRevenue());
            } else {
                data[i][4] = UIHelper.formatMoney(r.getRevenue());
            }

            double val;
            if ("By quantity".equalsIgnoreCase(metricType) || "By number of stays".equalsIgnoreCase(metricType)) {
                val = r.getCountMetric();
            } else if ("By fill rate".equalsIgnoreCase(metricType)) {
                val = Math.round(r.getRateMetric() * 10.0) / 10.0;
            } else {
                val = r.getRevenue().doubleValue();
            }
            chartItems.add(new SimpleBarChartPanel.BarItem(r.getLabel(), val));
        }

        tblStat.setModel(UIHelper.readOnlyTableModel(data, cols));
        UIHelper.alignColumn(tblStat, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblStat, 3, SwingConstants.CENTER);
        if (isHotel) {
            UIHelper.alignColumn(tblStat, 4, SwingConstants.RIGHT);
            UIHelper.alignColumn(tblStat, 5, SwingConstants.RIGHT);
        } else {
            UIHelper.alignColumn(tblStat, 4, SwingConstants.RIGHT);
        }

        lblKpi1.setText(UIHelper.formatMoney(totalRev));
        if (isHotel) {
            double avg = rows.isEmpty() ? 0 : sumRate / rows.size();
            lblKpi2.setText(String.format("%.1f%%", avg));
        } else {
            lblKpi2.setText(String.valueOf(totalCount));
        }
        lblKpi3.setText(rows.isEmpty() ? "\u2014" : rows.get(0).getLabel());

        String suffix = "By fill rate".equalsIgnoreCase(metricType) ? "%" : "";
        Color barColor = "By fill rate".equalsIgnoreCase(metricType) ? ThemeManager.ACCENT_GOLD
                : (("By quantity".equalsIgnoreCase(metricType) || "By number of stays".equalsIgnoreCase(metricType))
                        ? ThemeManager.SUCCESS : ThemeManager.PRIMARY);
        chartPanel.setData(category + " \u2022 " + metricType, suffix, barColor, chartItems);
    }
}
