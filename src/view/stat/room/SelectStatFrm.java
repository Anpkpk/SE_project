package view.stat.room;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import model.User;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.ManagerHomeFrm;

public class SelectStatFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private String selectedObject = "Room";
    private String selectedType = "By revenue";

    private final Map<String, JButton> categoryButtons = new LinkedHashMap<String, JButton>();
    private final Map<String, Color> categoryAccents = new LinkedHashMap<String, Color>();
    private JPanel pnMetrics;
    private JLabel lblSelectionSummary;
    private JButton btnStat;
    private JButton btnBack;

    public SelectStatFrm(User user) {
        super("Statistics & Analytics");
        this.user = user;
        UIHelper.initFrame(this, 960, 620);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Statistics & Reports",
                "Select an analytics category and metric to open interactive charts & tables", user),
                BorderLayout.NORTH);

        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        // Step 1: Category cards
        JPanel categoryCard = UIHelper.createCardPanel(new BorderLayout(0, 14));
        JPanel catHeader = new JPanel(new BorderLayout());
        catHeader.setOpaque(false);
        catHeader.add(UIHelper.createSectionLabel("1. Choose Report Category"), BorderLayout.WEST);
        JLabel catHint = new JLabel("Click a category below (double-click to open immediately)");
        catHint.setFont(ThemeManager.FONT_SMALL);
        catHint.setForeground(ThemeManager.TEXT_MUTED);
        catHeader.add(catHint, BorderLayout.EAST);
        categoryCard.add(catHeader, BorderLayout.NORTH);

        JPanel catGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        catGrid.setOpaque(false);
        addCategoryCard(catGrid, "Room", "Room Performance",
                "Revenue, occupied nights & occupancy fill rate per room.", ThemeManager.PRIMARY);
        addCategoryCard(catGrid, "Service", "Service Analytics",
                "Top-earning extra services and usage quantities.", ThemeManager.SUCCESS);
        addCategoryCard(catGrid, "Client", "Client Insights",
                "Highest-spending guests and repeat stay frequency.", ThemeManager.ACCENT_GOLD);
        addCategoryCard(catGrid, "Income", "Revenue Trends",
                "Total revenue breakdown grouped by month, quarter or year.", ThemeManager.BG_HEADER);
        addCategoryCard(catGrid, "Hotel", "Hotel Overview",
                "Overall hotel revenue and occupancy performance summary.", new Color(0x7C, 0x3A, 0xED));
        categoryCard.add(catGrid, BorderLayout.CENTER);
        container.add(categoryCard);
        container.add(Box.createRigidArea(new Dimension(0, 16)));

        // Step 2: Metric cards
        JPanel metricCard = UIHelper.createCardPanel(new BorderLayout(0, 14));
        metricCard.add(UIHelper.createSectionLabel("2. Choose Metric / Grouping"), BorderLayout.NORTH);

        pnMetrics = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        pnMetrics.setOpaque(false);
        metricCard.add(pnMetrics, BorderLayout.CENTER);

        lblSelectionSummary = new JLabel();
        lblSelectionSummary.setFont(ThemeManager.FONT_SMALL);
        lblSelectionSummary.setForeground(ThemeManager.TEXT_MUTED);
        metricCard.add(lblSelectionSummary, BorderLayout.SOUTH);

        container.add(metricCard);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // Footer actions
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Dashboard");
        btnStat = UIHelper.createPrimaryButton("Open Report \u2192");
        btnStat.setPreferredSize(new Dimension(170, 40));

        btnBack.addActionListener(e -> {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        });
        btnStat.addActionListener(e -> openReport());

        actions.add(btnBack, BorderLayout.WEST);
        actions.add(btnStat, BorderLayout.EAST);
        container.add(actions);

        selectCategory("Room");

        root.add(UIHelper.wrapCentered(container, 960), BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnStat);
    }

    private void addCategoryCard(JPanel grid, String key, String title, String description, Color accent) {
        JButton btn = new JButton("<html><div style='padding:2px 0;'>"
                + "<div style='font-size:13px;font-weight:bold;color:#0F172A;'>" + title + "</div>"
                + "<div style='font-size:11px;color:#64748B;margin-top:5px;'>" + description + "</div>"
                + "</div></html>");
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setVerticalAlignment(SwingConstants.TOP);
        btn.setPreferredSize(new Dimension(260, 96));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> selectCategory(key));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    selectCategory(key);
                    openReport();
                }
            }
        });
        categoryButtons.put(key, btn);
        categoryAccents.put(key, accent);
        grid.add(btn);
    }

    private void selectCategory(String key) {
        this.selectedObject = key;
        for (Map.Entry<String, JButton> entry : categoryButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            Color accent = categoryAccents.get(entry.getKey());
            btn.setBackground(active ? new Color(0xEF, 0xF6, 0xFF) : Color.WHITE);
            Border outer = active
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(2, 5, 2, 2, accent),
                            BorderFactory.createEmptyBorder(11, 13, 11, 13))
                    : BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(1, 4, 1, 1, ThemeManager.BORDER_LIGHT),
                            BorderFactory.createEmptyBorder(12, 14, 12, 14));
            btn.setBorder(outer);
        }
        rebuildMetrics(key);
    }

    private void rebuildMetrics(String category) {
        String[] types;
        if ("Room".equals(category)) {
            types = new String[] { "By revenue", "By occupied days", "By fill rate" };
        } else if ("Service".equals(category)) {
            types = new String[] { "By revenue", "By quantity" };
        } else if ("Client".equals(category)) {
            types = new String[] { "By revenue", "By number of stays" };
        } else if ("Income".equals(category)) {
            types = new String[] { "By month", "By quarter", "By year" };
        } else {
            types = new String[] { "By revenue", "By fill rate" };
        }

        this.selectedType = types[0];
        pnMetrics.removeAll();
        for (String type : types) {
            JButton pill = new JButton(type);
            pill.setFocusPainted(false);
            pill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            pill.setFont(ThemeManager.FONT_BODY_BOLD);
            pill.setPreferredSize(new Dimension(170, 42));
            pill.addActionListener(e -> {
                this.selectedType = type;
                refreshMetricStyles();
            });
            pill.putClientProperty("metricValue", type);
            pnMetrics.add(pill);
        }
        refreshMetricStyles();
        pnMetrics.revalidate();
        pnMetrics.repaint();
    }

    private void refreshMetricStyles() {
        for (java.awt.Component c : pnMetrics.getComponents()) {
            if (c instanceof JButton) {
                JButton pill = (JButton) c;
                String val = (String) pill.getClientProperty("metricValue");
                boolean active = selectedType.equals(val);
                if (active) {
                    pill.setBackground(ThemeManager.PRIMARY);
                    pill.setForeground(Color.WHITE);
                    pill.setBorder(BorderFactory.createLineBorder(ThemeManager.PRIMARY, 2));
                } else {
                    pill.setBackground(Color.WHITE);
                    pill.setForeground(ThemeManager.TEXT_PRIMARY);
                    pill.setBorder(BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1));
                }
            }
        }
        lblSelectionSummary.setText("Selected report: " + selectedObject + "  \u2022  " + selectedType
                + "  (includes date pickers, KPI summary cards, interactive bar chart & detailed table)");
    }

    private void openReport() {
        if ("Room".equals(selectedObject)) {
            new RoomStatFrm(user, selectedType).setVisible(true);
        } else {
            new GeneralStatFrm(user, selectedObject, selectedType).setVisible(true);
        }
        dispose();
    }
}
