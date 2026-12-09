package view.booking;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.BookedRoom;
import model.Booking;
import model.Client;
import service.BookingService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.SellerHomeFrm;

public class ConfirmFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Booking booking;
    private JTextField txtSaleoff;
    private JTextField txtNote;
    private JLabel lblEstimatedTotal;
    private JButton btnConfirm;
    private JButton btnBack;
    private JButton btnCancel;

    public ConfirmFrm(Booking booking) {
        super("Book Room - Step 3: Confirm Booking");
        this.booking = booking;
        UIHelper.initFrame(this, 880, 580);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Book Room \u2022 Step 3 of 3",
                "Review guest details, selected rooms, and apply optional discount", booking.getCreator()),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Client summary card
        Client c = booking.getClient();
        JPanel clientCard = UIHelper.createCardPanel(new BorderLayout(0, 8));
        clientCard.add(UIHelper.createSectionLabel("Guest Information"), BorderLayout.NORTH);
        JPanel clientGrid = new JPanel(new GridLayout(2, 3, 14, 6));
        clientGrid.setOpaque(false);
        clientGrid.add(infoLabel("Guest Name", c != null ? c.getName() : ""));
        clientGrid.add(infoLabel("ID Card / CCCD", c != null ? c.getIdCard() : ""));
        clientGrid.add(infoLabel("Telephone", c != null ? c.getTel() : ""));
        clientGrid.add(infoLabel("Email", c != null ? c.getEmail() : ""));
        clientGrid.add(infoLabel("Address", c != null ? c.getAddress() : ""));
        clientGrid.add(infoLabel("Payment Terms", "Pay on check-out"));
        clientCard.add(clientGrid, BorderLayout.CENTER);
        body.add(clientCard, BorderLayout.NORTH);

        // Rooms card
        JPanel roomsCard = UIHelper.createCardPanel(new BorderLayout(0, 10));
        roomsCard.add(UIHelper.createSectionLabel("Selected Rooms (" + booking.getBookedRoom().size() + ")"),
                BorderLayout.NORTH);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        ArrayList<BookedRoom> bookedRooms = booking.getBookedRoom();
        String[] columnNames = { "No.", "Room", "Type", "Price", "Check-in", "Check-out", "Nights", "Subtotal" };
        Object[][] data = new Object[bookedRooms.size()][8];
        for (int i = 0; i < bookedRooms.size(); i++) {
            BookedRoom br = bookedRooms.get(i);
            data[i][0] = i + 1;
            data[i][1] = br.getRoom().getName();
            data[i][2] = br.getRoom().getType();
            data[i][3] = UIHelper.formatMoney(br.getPrice());
            data[i][4] = br.getCheckin() != null ? br.getCheckin().format(formatter) : "";
            data[i][5] = br.getCheckout() != null ? br.getCheckout().format(formatter) : "";
            data[i][6] = br.getTotalDay();
            data[i][7] = UIHelper.formatMoney(br.getTotal());
        }
        JTable tblRooms = new JTable(UIHelper.readOnlyTableModel(data, columnNames));
        UIHelper.styleTable(tblRooms);
        UIHelper.alignColumn(tblRooms, 0, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRooms, 3, SwingConstants.RIGHT);
        UIHelper.alignColumn(tblRooms, 4, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRooms, 5, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRooms, 6, SwingConstants.CENTER);
        UIHelper.alignColumn(tblRooms, 7, SwingConstants.RIGHT);
        roomsCard.add(UIHelper.wrapTable(tblRooms), BorderLayout.CENTER);

        // Pricing & note bar inside roomsCard
        JPanel pnExtra = new JPanel(new BorderLayout(12, 0));
        pnExtra.setOpaque(false);

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputs.setOpaque(false);
        inputs.add(UIHelper.createFieldLabel("Sale-off:"));
        txtSaleoff = new JTextField(booking.getSaleoff().toPlainString(), 9);
        inputs.add(txtSaleoff);
        inputs.add(UIHelper.createFieldLabel("Note:"));
        txtNote = new JTextField(booking.getNote() != null ? booking.getNote() : "", 24);
        UIHelper.setPlaceholder(txtNote, "Optional booking note...");
        inputs.add(txtNote);

        lblEstimatedTotal = new JLabel("Estimated Total: " + UIHelper.formatMoney(booking.getTotal()));
        lblEstimatedTotal.setFont(ThemeManager.FONT_TITLE.deriveFont(17f));
        lblEstimatedTotal.setForeground(ThemeManager.PRIMARY);

        txtSaleoff.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateEstimatedTotal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateEstimatedTotal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateEstimatedTotal();
            }
        });

        pnExtra.add(inputs, BorderLayout.WEST);
        pnExtra.add(lblEstimatedTotal, BorderLayout.EAST);
        roomsCard.add(pnExtra, BorderLayout.SOUTH);
        body.add(roomsCard, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        btnCancel = UIHelper.createDangerButton("Cancel");
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Client");
        btnConfirm = UIHelper.createSuccessButton("\u2713 Confirm Booking");

        btnBack.addActionListener(e -> {
            new SearchClientFrm(booking).setVisible(true);
            dispose();
        });
        btnCancel.addActionListener(e -> {
            new SellerHomeFrm(booking.getCreator()).setVisible(true);
            dispose();
        });
        btnConfirm.addActionListener(e -> confirmBooking());

        footer.add(btnCancel);
        footer.add(btnBack);
        footer.add(btnConfirm);
        body.add(footer, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnConfirm);
    }

    private JLabel infoLabel(String label, String value) {
        String safe = (value == null || value.trim().isEmpty()) ? "\u2014" : value;
        JLabel lbl = new JLabel("<html><span style='color:#64748B;'>" + label + ":</span> <b>" + safe + "</b></html>");
        lbl.setFont(ThemeManager.FONT_BODY);
        return lbl;
    }

    private void updateEstimatedTotal() {
        BigDecimal subtotal = booking.getSubtotal();
        String s = txtSaleoff.getText().trim();
        BigDecimal saleoff = BigDecimal.ZERO;
        if (!s.isEmpty()) {
            try {
                saleoff = new BigDecimal(s);
            } catch (NumberFormatException ex) {
                lblEstimatedTotal.setForeground(ThemeManager.DANGER);
                lblEstimatedTotal.setText("Invalid sale-off");
                return;
            }
        }
        if (saleoff.compareTo(BigDecimal.ZERO) < 0 || saleoff.compareTo(subtotal) > 0) {
            lblEstimatedTotal.setForeground(ThemeManager.DANGER);
            lblEstimatedTotal.setText("Sale-off must be 0 - " + UIHelper.formatMoney(subtotal));
            return;
        }
        BigDecimal estimated = subtotal.subtract(saleoff);
        lblEstimatedTotal.setForeground(ThemeManager.PRIMARY);
        lblEstimatedTotal.setText("Estimated Total: " + UIHelper.formatMoney(estimated));
    }

    private void confirmBooking() {
        BigDecimal saleoff = BigDecimal.ZERO;
        try {
            String s = txtSaleoff.getText().trim();
            if (!s.isEmpty()) {
                saleoff = new BigDecimal(s);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid sale-off number!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal finalSaleoff = saleoff;
        String note = txtNote.getText().trim();

        BackgroundTask.run(this, () -> {
            new BookingService().confirmBooking(booking, finalSaleoff, note);
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this,
                    "Booking #" + booking.getId() + " confirmed successfully!");
            new SellerHomeFrm(booking.getCreator()).setVisible(true);
            dispose();
        }, btnConfirm, btnBack, btnCancel);
    }
}
