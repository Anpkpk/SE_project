package view.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import model.User;

/**
 * Reusable UI component builders for a cohesive, modern Hotel Management interface.
 */
public final class UIHelper {
    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0.##");

    private UIHelper() {
    }

    public static void initFrame(JFrame frame, int width, int height) {
        ThemeManager.install();
        frame.getContentPane().setBackground(ThemeManager.BG_APP);
        frame.setSize(width, height);
        frame.setMinimumSize(new Dimension(Math.min(width, 640), Math.min(height, 420)));
        frame.setResizable(true);
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    /**
     * Dark navy header bar with title, subtitle, and optional logged-in user badge.
     */
    public static JPanel createHeaderBar(String title, String subtitle, User user) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(ThemeManager.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ThemeManager.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);
        left.add(lblTitle);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(ThemeManager.FONT_SMALL);
            lblSub.setForeground(new Color(0xCB, 0xD5, 0xE1));
            left.add(Box.createRigidArea(new Dimension(0, 3)));
            left.add(lblSub);
        }
        header.add(left, BorderLayout.WEST);

        if (user != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);

            JLabel lblUser = new JLabel(user.getName());
            lblUser.setFont(ThemeManager.FONT_BODY_BOLD);
            lblUser.setForeground(Color.WHITE);
            right.add(lblUser);

            if (user.getPosition() != null && !user.getPosition().isEmpty()) {
                JLabel badge = createPillBadge(user.getPosition().toUpperCase(),
                        ThemeManager.ACCENT_GOLD, ThemeManager.BG_HEADER);
                right.add(badge);
            }
            header.add(right, BorderLayout.EAST);
        }

        return header;
    }

    public static JLabel createPillBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setOpaque(false);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(ThemeManager.FONT_SMALL.deriveFont(java.awt.Font.BOLD, 11f));
        label.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return label;
    }

    public static JPanel createCardPanel() {
        return createCardPanel(new BorderLayout(12, 12));
    }

    public static JPanel createCardPanel(java.awt.LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(ThemeManager.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return card;
    }

    public static JPanel createKpiCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(ThemeManager.BG_CARD);
        Border leftAccent = BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor);
        Border outer = BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1);
        card.setBorder(BorderFactory.createCompoundBorder(
                outer,
                BorderFactory.createCompoundBorder(leftAccent, BorderFactory.createEmptyBorder(12, 14, 12, 14))));

        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeManager.FONT_SMALL);
        lbl.setForeground(ThemeManager.TEXT_MUTED);
        card.add(lbl, BorderLayout.NORTH);

        valueLabel.setFont(ThemeManager.FONT_KPI);
        valueLabel.setForeground(ThemeManager.TEXT_PRIMARY);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public static JButton createPrimaryButton(String text) {
        return styleButton(new JButton(text), ThemeManager.PRIMARY, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return styleButton(new JButton(text), ThemeManager.SUCCESS, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return styleButton(new JButton(text), ThemeManager.DANGER, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(ThemeManager.FONT_BODY_BOLD);
        btn.setBackground(Color.WHITE);
        btn.setForeground(ThemeManager.TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(7, 16, 7, 16));
        return btn;
    }

    public static JButton createGoldButton(String text) {
        return styleButton(new JButton(text), ThemeManager.ACCENT_GOLD, ThemeManager.BG_HEADER);
    }

    private static JButton styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(ThemeManager.FONT_BODY_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(7, 16, 7, 16));
        return btn;
    }

    public static JButton createDashboardTile(String title, String description, Color accent) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout(8, 4));
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(250, 96));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1, true),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16))));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(ThemeManager.FONT_SECTION.deriveFont(15f));
        lblTitle.setForeground(ThemeManager.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html><body style='width:190px;color:#64748B;'>" + description + "</body></html>");
        lblDesc.setFont(ThemeManager.FONT_SMALL);

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.add(lblTitle);
        inner.add(Box.createRigidArea(new Dimension(0, 4)));
        inner.add(lblDesc);
        btn.add(inner, BorderLayout.CENTER);
        return btn;
    }

    public static void setPlaceholder(JTextField field, String placeholder) {
        field.putClientProperty("JTextField.placeholderText", placeholder);
    }

    public static JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeManager.FONT_SECTION);
        lbl.setForeground(ThemeManager.TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemeManager.FONT_BODY_BOLD);
        lbl.setForeground(ThemeManager.TEXT_SECONDARY);
        return lbl;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(ThemeManager.FONT_BODY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(ThemeManager.BORDER_LIGHT);
        table.setIntercellSpacing(new Dimension(8, 1));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(ThemeManager.FONT_BODY_BOLD);

        DefaultTableCellRenderer stripedRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ThemeManager.ROW_ALT);
                    c.setForeground(ThemeManager.TEXT_PRIMARY);
                }
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, stripedRenderer);
    }

    public static void alignColumn(JTable table, int colIndex, int alignment) {
        if (colIndex < 0 || colIndex >= table.getColumnModel().getColumnCount()) {
            return;
        }
        TableColumn col = table.getColumnModel().getColumn(colIndex);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ThemeManager.ROW_ALT);
                    c.setForeground(ThemeManager.TEXT_PRIMARY);
                }
                setHorizontalAlignment(alignment);
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        };
        col.setCellRenderer(renderer);
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static DefaultTableModel readOnlyTableModel(Object[][] data, String[] columns) {
        return new DefaultTableModel(data, columns) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void onDoubleClick(JTable table, IntConsumer rowHandler) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        rowHandler.accept(row);
                    }
                }
            }
        });
    }

    public static String formatMoney(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return MONEY_FMT.format(value);
    }

    /**
     * Give text inputs and combo boxes a comfortable height for modern forms.
     */
    public static void styleInput(JComponent field) {
        Dimension pref = field.getPreferredSize();
        field.setPreferredSize(new Dimension(Math.max(pref.width, 220), Math.max(pref.height, 36)));
    }

    /**
     * Center a content panel with a responsive max width so forms, dashboards,
     * and selectors stay well-proportioned when the window is maximized,
     * while shrinking cleanly when the user resizes the window smaller.
     */
    public static JScrollPane wrapCentered(JComponent content, int maxWidth) {
        JPanel viewportPanel = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void doLayout() {
                Insets in = getInsets();
                int availW = Math.max(0, getWidth() - in.left - in.right);
                int availH = Math.max(0, getHeight() - in.top - in.bottom);
                int targetW = Math.min(maxWidth, availW);
                content.setSize(targetW, Short.MAX_VALUE);
                Dimension pref = content.getPreferredSize();
                int targetH = pref.height;
                int x = in.left + Math.max(0, (availW - targetW) / 2);
                int y = in.top + Math.max(0, (availH - targetH) / 3);
                content.setBounds(x, y, targetW, targetH);
            }

            @Override
            public Dimension getPreferredSize() {
                Insets in = getInsets();
                Dimension pref = content.getPreferredSize();
                return new Dimension(Math.min(maxWidth, pref.width) + in.left + in.right,
                        pref.height + in.top + in.bottom);
            }
        };
        viewportPanel.setBackground(ThemeManager.BG_APP);
        viewportPanel.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        viewportPanel.add(content);

        JScrollPane scroll = new JScrollPane(viewportPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(ThemeManager.BG_APP);
        return scroll;
    }
}
