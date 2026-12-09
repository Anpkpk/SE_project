package view.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Lightweight Swing DatePicker with dd/MM/yyyy text entry and a popup monthly calendar.
 */
public class DatePickerField extends JPanel {
    private static final long serialVersionUID = 1L;

    public static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final JTextField txtDate;
    private final JButton btnCalendar;
    private JPopupMenu popup;
    private YearMonth displayedMonth;
    private LocalDate selectedDate;

    public DatePickerField() {
        this(LocalDate.now());
    }

    public DatePickerField(LocalDate initialDate) {
        super(new BorderLayout(4, 0));
        setOpaque(false);

        this.selectedDate = initialDate;
        this.displayedMonth = initialDate != null ? YearMonth.from(initialDate) : YearMonth.now();

        txtDate = new JTextField(10);
        txtDate.setFont(ThemeManager.FONT_BODY);
        UIHelper.setPlaceholder(txtDate, "dd/MM/yyyy");
        if (initialDate != null) {
            txtDate.setText(initialDate.format(DISPLAY_FMT));
        }

        btnCalendar = new JButton("\uD83D\uDCC5");
        btnCalendar.setToolTipText("Pick a date");
        btnCalendar.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 13));
        btnCalendar.setMargin(new Insets(4, 8, 4, 8));
        btnCalendar.setFocusPainted(false);
        btnCalendar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCalendar.addActionListener(e -> showCalendarPopup());

        add(txtDate, BorderLayout.CENTER);
        add(btnCalendar, BorderLayout.EAST);
    }

    public void setDate(LocalDate date) {
        this.selectedDate = date;
        if (date != null) {
            this.displayedMonth = YearMonth.from(date);
            txtDate.setText(date.format(DISPLAY_FMT));
        } else {
            txtDate.setText("");
        }
    }

    public LocalDate getLocalDate() throws DateTimeParseException {
        String text = txtDate.getText().trim();
        LocalDate parsed = LocalDate.parse(text, DISPLAY_FMT);
        this.selectedDate = parsed;
        this.displayedMonth = YearMonth.from(parsed);
        return parsed;
    }

    public LocalDateTime getLocalDateTime() throws DateTimeParseException {
        return getLocalDate().atStartOfDay();
    }

    public String getText() {
        return txtDate.getText().trim();
    }

    public JTextField getTextField() {
        return txtDate;
    }

    private void showCalendarPopup() {
        try {
            if (!txtDate.getText().trim().isEmpty()) {
                selectedDate = LocalDate.parse(txtDate.getText().trim(), DISPLAY_FMT);
                displayedMonth = YearMonth.from(selectedDate);
            }
        } catch (DateTimeParseException ignored) {
            if (displayedMonth == null) {
                displayedMonth = YearMonth.now();
            }
        }

        if (popup == null) {
            popup = new JPopupMenu();
            popup.setBorder(BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1));
        }
        rebuildPopupContent();
        popup.show(this, 0, getHeight() + 2);
    }

    private void rebuildPopupContent() {
        popup.removeAll();
        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setPreferredSize(new Dimension(266, 260));

        // Navigation bar
        JPanel nav = new JPanel(new BorderLayout(4, 0));
        nav.setOpaque(false);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        leftBtns.setOpaque(false);
        JButton btnPrevYear = createNavBtn("\u00AB", () -> {
            displayedMonth = displayedMonth.minusYears(1);
            rebuildPopupContent();
        });
        JButton btnPrevMonth = createNavBtn("\u2039", () -> {
            displayedMonth = displayedMonth.minusMonths(1);
            rebuildPopupContent();
        });
        leftBtns.add(btnPrevYear);
        leftBtns.add(btnPrevMonth);

        String monthTitle = displayedMonth.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                + " " + displayedMonth.getYear();
        JLabel lblMonth = new JLabel(monthTitle, SwingConstants.CENTER);
        lblMonth.setFont(ThemeManager.FONT_BODY_BOLD);
        lblMonth.setForeground(ThemeManager.TEXT_PRIMARY);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        rightBtns.setOpaque(false);
        JButton btnNextMonth = createNavBtn("\u203A", () -> {
            displayedMonth = displayedMonth.plusMonths(1);
            rebuildPopupContent();
        });
        JButton btnNextYear = createNavBtn("\u00BB", () -> {
            displayedMonth = displayedMonth.plusYears(1);
            rebuildPopupContent();
        });
        rightBtns.add(btnNextMonth);
        rightBtns.add(btnNextYear);

        nav.add(leftBtns, BorderLayout.WEST);
        nav.add(lblMonth, BorderLayout.CENTER);
        nav.add(rightBtns, BorderLayout.EAST);
        root.add(nav, BorderLayout.NORTH);

        // Calendar grid
        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        grid.setOpaque(false);
        String[] daysOfWeek = { "Mo", "Tu", "We", "Th", "Fr", "Sa", "Su" };
        for (String d : daysOfWeek) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(ThemeManager.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
            lbl.setForeground(ThemeManager.TEXT_MUTED);
            grid.add(lbl);
        }

        LocalDate firstDay = displayedMonth.atDay(1);
        int startOffset = firstDay.getDayOfWeek().getValue() - 1; // Monday = 0
        for (int i = 0; i < startOffset; i++) {
            grid.add(new JLabel(""));
        }

        LocalDate today = LocalDate.now();
        int daysInMonth = displayedMonth.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = displayedMonth.atDay(day);
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFont(ThemeManager.FONT_SMALL);
            dayBtn.setMargin(new Insets(2, 2, 2, 2));
            dayBtn.setFocusPainted(false);
            dayBtn.setBorderPainted(false);
            dayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            if (date.equals(selectedDate)) {
                dayBtn.setBackground(ThemeManager.PRIMARY);
                dayBtn.setForeground(Color.WHITE);
            } else if (date.equals(today)) {
                dayBtn.setBackground(ThemeManager.PRIMARY_SOFT);
                dayBtn.setForeground(ThemeManager.PRIMARY);
            } else {
                dayBtn.setBackground(Color.WHITE);
                dayBtn.setForeground(ThemeManager.TEXT_PRIMARY);
            }

            dayBtn.addActionListener(e -> {
                setDate(date);
                popup.setVisible(false);
            });
            grid.add(dayBtn);
        }
        root.add(grid, BorderLayout.CENTER);

        // Footer with Today button
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton btnToday = new JButton("Today");
        btnToday.setFont(ThemeManager.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        btnToday.setForeground(ThemeManager.PRIMARY);
        btnToday.setBackground(ThemeManager.PRIMARY_SOFT);
        btnToday.setBorderPainted(false);
        btnToday.setFocusPainted(false);
        btnToday.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnToday.addActionListener(e -> {
            setDate(LocalDate.now());
            popup.setVisible(false);
        });
        footer.add(btnToday);
        root.add(footer, BorderLayout.SOUTH);

        popup.add(root);
        popup.pack();
        popup.revalidate();
        popup.repaint();
    }

    private JButton createNavBtn(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(ThemeManager.FONT_BODY_BOLD);
        btn.setMargin(new Insets(2, 7, 2, 7));
        btn.setFocusPainted(false);
        btn.setBackground(ThemeManager.ROW_ALT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }
}
