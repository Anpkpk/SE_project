package view.booking;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import dao.BookingDAO;
import model.BookedRoom;
import model.Booking;
import model.Client;
import view.user.SellerHomeFrm;

public class ConfirmFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private Booking booking;
    private JTextField txtSaleoff;
    private JTextField txtNote;
    private JLabel lblEstimatedTotal;
    private JButton btnConfirm;
    private JButton btnBack;
    private JButton btnCancel;

    public ConfirmFrm(Booking booking) {
        super("Confirm booking");
        this.booking = booking;

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Confirm booking");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 12)));

        // Client info section
        Client c = booking.getClient();
        JPanel pnClient = new JPanel(new GridLayout(3, 2, 10, 4));
        pnClient.setBorder(BorderFactory.createTitledBorder("Client information"));
        pnClient.add(new JLabel("Name: " + (c != null ? c.getName() : "")));
        pnClient.add(new JLabel("ID Card: " + (c != null ? c.getIdCard() : "")));
        pnClient.add(new JLabel("Address: " + (c != null ? c.getAddress() : "")));
        pnClient.add(new JLabel("Email: " + (c != null ? c.getEmail() : "")));
        pnClient.add(new JLabel("Tel: " + (c != null ? c.getTel() : "")));
        pnClient.add(new JLabel("Payment: Pay on checkout"));
        pnMain.add(pnClient);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        // Booked rooms table
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        ArrayList<BookedRoom> bookedRooms = booking.getBookedRoom();
        String[] columnNames = { "No.", "Name", "Type", "Price", "Description", "Check-in", "Check-out", "Days", "Subtotal" };
        String[][] data = new String[bookedRooms.size()][9];
        for (int i = 0; i < bookedRooms.size(); i++) {
            BookedRoom br = bookedRooms.get(i);
            data[i][0] = String.valueOf(i + 1);
            data[i][1] = br.getRoom().getName();
            data[i][2] = br.getRoom().getType();
            data[i][3] = br.getPrice().toPlainString();
            data[i][4] = br.getRoom().getDes();
            data[i][5] = br.getCheckin() != null ? br.getCheckin().format(formatter) : "";
            data[i][6] = br.getCheckout() != null ? br.getCheckout().format(formatter) : "";
            data[i][7] = String.valueOf(br.getTotalDay());
            data[i][8] = br.getTotal().toPlainString();
        }
        JTable tblRooms = new JTable(new DefaultTableModel(data, columnNames) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        JScrollPane scrollPane = new JScrollPane(tblRooms);
        scrollPane.setPreferredSize(new Dimension(680, 130));
        pnMain.add(scrollPane);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        // Extra booking options
        JPanel pnExtra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnExtra.add(new JLabel("Sale-off:"));
        txtSaleoff = new JTextField(booking.getSaleoff().toPlainString(), 8);
        pnExtra.add(txtSaleoff);
        pnExtra.add(new JLabel("Note:"));
        txtNote = new JTextField(booking.getNote() != null ? booking.getNote() : "", 22);
        pnExtra.add(txtNote);
        lblEstimatedTotal = new JLabel("Estimated total: " + booking.getTotal().toPlainString());
        pnExtra.add(lblEstimatedTotal);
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
        pnMain.add(pnExtra);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        // Buttons
        btnConfirm = new JButton("Confirm");
        btnBack = new JButton("Back");
        btnCancel = new JButton("Cancel");
        btnConfirm.addActionListener(this);
        btnBack.addActionListener(this);
        btnCancel.addActionListener(this);

        JPanel pnButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnButtons.add(btnConfirm);
        pnButtons.add(btnBack);
        pnButtons.add(btnCancel);
        pnMain.add(pnButtons);

        this.setContentPane(pnMain);
        this.setSize(740, 430);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void updateEstimatedTotal() {
        BigDecimal subtotal = booking.getSubtotal();
        String s = txtSaleoff.getText().trim();
        BigDecimal saleoff = BigDecimal.ZERO;
        if (!s.isEmpty()) {
            try {
                saleoff = new BigDecimal(s);
            } catch (NumberFormatException ex) {
                lblEstimatedTotal.setText("Estimated total: Invalid sale-off");
                return;
            }
        }
        if (saleoff.compareTo(BigDecimal.ZERO) < 0 || saleoff.compareTo(subtotal) > 0) {
            lblEstimatedTotal.setText("Estimated total: Invalid sale-off (0 - " + subtotal.toPlainString() + ")");
            return;
        }
        BigDecimal estimated = subtotal.subtract(saleoff);
        lblEstimatedTotal.setText("Estimated total: " + estimated.toPlainString());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnBack)) {
            (new SearchClientFrm(booking)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnCancel)) {
            (new SellerHomeFrm(booking.getCreator())).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnConfirm)) {
            BigDecimal subtotal = booking.getSubtotal();
            BigDecimal saleoff = BigDecimal.ZERO;
            try {
                String s = txtSaleoff.getText().trim();
                if (!s.isEmpty()) {
                    saleoff = new BigDecimal(s);
                }
                if (saleoff.compareTo(BigDecimal.ZERO) < 0) {
                    JOptionPane.showMessageDialog(this, "Sale-off cannot be negative!");
                    return;
                }
                if (saleoff.compareTo(subtotal) > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Sale-off cannot exceed total (" + subtotal.toPlainString() + ")!");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid sale-off number!");
                return;
            }
            booking.setSaleoff(saleoff);
            booking.setNote(txtNote.getText().trim());

            BookingDAO bd = new BookingDAO();
            if (bd.addBooking(booking)) {
                JOptionPane.showMessageDialog(this, "Booking successfully!");
                (new SellerHomeFrm(booking.getCreator())).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Booking failed! The selected room may no longer be available.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
