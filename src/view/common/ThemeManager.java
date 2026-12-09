package view.common;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * Central Look & Feel and design tokens for the Hotel Management System.
 */
public final class ThemeManager {
    public static final Color BG_APP = new Color(0xF4, 0xF6, 0xF9);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(0x16, 0x24, 0x3D);
    public static final Color BG_HEADER_ALT = new Color(0x1E, 0x32, 0x54);
    public static final Color ACCENT_GOLD = new Color(0xC8, 0x9B, 0x3C);

    public static final Color PRIMARY = new Color(0x1D, 0x4E, 0xD8);
    public static final Color PRIMARY_SOFT = new Color(0xEF, 0xF6, 0xFF);
    public static final Color SUCCESS = new Color(0x05, 0x96, 0x69);
    public static final Color SUCCESS_SOFT = new Color(0xEC, 0xFD, 0xF5);
    public static final Color WARNING = new Color(0xD9, 0x77, 0x06);
    public static final Color WARNING_SOFT = new Color(0xFF, 0xFB, 0xEB);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_SOFT = new Color(0xFE, 0xF2, 0xF2);

    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDER_LIGHT = new Color(0xE2, 0xE8, 0xF0);
    public static final Color ROW_ALT = new Color(0xF8, 0xFA, 0xFC);
    public static final Color SELECTION_BG = new Color(0xDB, 0xEA, 0xFE);

    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 19);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 22);

    private static boolean installed = false;

    private ThemeManager() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        try {
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ComboBox.arc", 8);
            UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
            UIManager.put("TabbedPane.underlineColor", PRIMARY);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.focusColor", new Color(0x93, 0xC5, 0xFD));
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Table.rowHeight", 34);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", BORDER_LIGHT);
            UIManager.put("Table.selectionBackground", SELECTION_BG);
            UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
            UIManager.put("TableHeader.background", new Color(0xF1, 0xF5, 0xF9));
            UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
            UIManager.put("TableHeader.font", FONT_BODY_BOLD);
            UIManager.put("TableHeader.height", 36);
            UIManager.put("Panel.background", BG_APP);
            UIManager.put("OptionPane.messageFont", FONT_BODY);
            UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
            UIManager.put("defaultFont", FONT_BODY);

            FlatLightLaf.setup();
            installed = true;
        } catch (Exception ignored) {
            // Fallback to default Swing L&F if FlatLaf is unavailable
        }
    }
}
