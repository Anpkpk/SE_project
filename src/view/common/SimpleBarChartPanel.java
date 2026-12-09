package view.common;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Clean, lightweight bar chart component rendered with Graphics2D for statistics screens.
 */
public class SimpleBarChartPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DecimalFormat NUM_FMT = new DecimalFormat("#,##0.##");

    public static class BarItem {
        public final String label;
        public final double value;

        public BarItem(String label, double value) {
            this.label = label;
            this.value = value;
        }
    }

    private String title = "";
    private String unitSuffix = "";
    private Color barColor = ThemeManager.PRIMARY;
    private List<BarItem> items = new ArrayList<BarItem>();

    public SimpleBarChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 210));
    }

    public void setData(String title, String unitSuffix, Color barColor, List<BarItem> items) {
        this.title = title != null ? title : "";
        this.unitSuffix = unitSuffix != null ? unitSuffix : "";
        this.barColor = barColor != null ? barColor : ThemeManager.PRIMARY;
        this.items = items != null ? items : new ArrayList<BarItem>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Title
        g2.setFont(ThemeManager.FONT_SECTION);
        g2.setColor(ThemeManager.TEXT_PRIMARY);
        g2.drawString(title, 16, 24);

        if (items.isEmpty()) {
            g2.setFont(ThemeManager.FONT_BODY);
            g2.setColor(ThemeManager.TEXT_MUTED);
            String msg = "No data to display for the selected period.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        double maxVal = 0;
        for (BarItem item : items) {
            if (item.value > maxVal) {
                maxVal = item.value;
            }
        }
        if (maxVal <= 0) {
            maxVal = 1;
        }

        int padLeft = 24;
        int padRight = 24;
        int padTop = 48;
        int padBottom = 38;
        int chartW = Math.max(100, w - padLeft - padRight);
        int chartH = Math.max(60, h - padTop - padBottom);

        // Horizontal subtle grid lines
        g2.setColor(ThemeManager.BORDER_LIGHT);
        for (int i = 0; i <= 4; i++) {
            int y = padTop + (int) (chartH * (i / 4.0));
            g2.drawLine(padLeft, y, padLeft + chartW, y);
        }

        int count = Math.min(items.size(), 12);
        int slotW = chartW / count;
        int barW = Math.min(48, Math.max(16, slotW - 18));

        for (int i = 0; i < count; i++) {
            BarItem item = items.get(i);
            int barH = (int) Math.round((item.value / maxVal) * (chartH - 12));
            int x = padLeft + i * slotW + (slotW - barW) / 2;
            int y = padTop + chartH - barH;

            g2.setColor(barColor);
            if (barH > 0) {
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
            } else {
                g2.fillRect(x, padTop + chartH - 2, barW, 2);
            }

            // Value above bar
            g2.setFont(ThemeManager.FONT_SMALL);
            g2.setColor(ThemeManager.TEXT_SECONDARY);
            String valStr = NUM_FMT.format(item.value) + unitSuffix;
            FontMetrics fmVal = g2.getFontMetrics();
            g2.drawString(valStr, x + (barW - fmVal.stringWidth(valStr)) / 2, Math.max(padTop - 4, y - 6));

            // Category label below bar
            String lbl = item.label != null ? item.label : "";
            if (lbl.length() > 11) {
                lbl = lbl.substring(0, 10) + "\u2026";
            }
            g2.setColor(ThemeManager.TEXT_MUTED);
            FontMetrics fmLbl = g2.getFontMetrics();
            g2.drawString(lbl, x + (barW - fmLbl.stringWidth(lbl)) / 2, padTop + chartH + 20);
        }

        g2.dispose();
    }
}
