package view.booking;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Booking;
import model.Client;
import service.ClientService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;

public class AddClientFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Booking booking;
    private JTextField txtName;
    private JTextField txtIdCard;
    private JTextField txtAddress;
    private JTextField txtTel;
    private JTextField txtEmail;
    private JTextField txtNote;
    private JButton btnSave;
    private JButton btnReset;
    private JButton btnBack;

    public AddClientFrm(Booking booking) {
        super("Add New Client");
        this.booking = booking;
        UIHelper.initFrame(this, 580, 480);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Add New Client",
                "Register a new guest profile with validated ID card, phone & email", booking.getCreator()),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel card = UIHelper.createCardPanel(new BorderLayout(0, 14));
        card.add(UIHelper.createSectionLabel("Guest Profile Details"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtName = new JTextField(20);
        UIHelper.setPlaceholder(txtName, "e.g. Nguyen Van An");
        UIHelper.styleInput(txtName);
        txtIdCard = new JTextField(20);
        UIHelper.setPlaceholder(txtIdCard, "6-20 alphanumeric chars (e.g. 001200012345)");
        UIHelper.styleInput(txtIdCard);
        txtAddress = new JTextField(20);
        UIHelper.setPlaceholder(txtAddress, "City / Street address");
        UIHelper.styleInput(txtAddress);
        txtTel = new JTextField(20);
        UIHelper.setPlaceholder(txtTel, "9-15 digits (e.g. 0901234567)");
        UIHelper.styleInput(txtTel);
        txtEmail = new JTextField(20);
        UIHelper.setPlaceholder(txtEmail, "e.g. guest@example.com");
        UIHelper.styleInput(txtEmail);
        txtNote = new JTextField(20);
        UIHelper.setPlaceholder(txtNote, "VIP preferences, special requests...");
        UIHelper.styleInput(txtNote);

        addRow(form, gbc, 0, "Full Name (*)", txtName);
        addRow(form, gbc, 1, "ID Card / CCCD (*)", txtIdCard);
        addRow(form, gbc, 2, "Address", txtAddress);
        addRow(form, gbc, 3, "Telephone", txtTel);
        addRow(form, gbc, 4, "Email", txtEmail);
        addRow(form, gbc, 5, "Note", txtNote);

        card.add(form, BorderLayout.CENTER);

        JLabel note = new JLabel("(*) Required fields. Phone and email are validated when provided.");
        note.setFont(ThemeManager.FONT_SMALL);
        note.setForeground(ThemeManager.TEXT_MUTED);
        card.add(note, BorderLayout.SOUTH);
        body.add(card, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back");
        btnReset = UIHelper.createSecondaryButton("Reset");
        btnSave = UIHelper.createSuccessButton("Save & Continue \u2192");

        btnBack.addActionListener(e -> {
            new SearchClientFrm(booking).setVisible(true);
            dispose();
        });
        btnReset.addActionListener(e -> resetForm());
        btnSave.addActionListener(e -> saveClient());

        actions.add(btnBack);
        actions.add(btnReset);
        actions.add(btnSave);
        body.add(actions, BorderLayout.SOUTH);

        root.add(UIHelper.wrapCentered(body, 700), BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(UIHelper.createFieldLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void resetForm() {
        txtName.setText("");
        txtIdCard.setText("");
        txtAddress.setText("");
        txtTel.setText("");
        txtEmail.setText("");
        txtNote.setText("");
        txtName.requestFocusInWindow();
    }

    private void saveClient() {
        Client client = new Client();
        client.setName(txtName.getText().trim());
        client.setIdCard(txtIdCard.getText().trim());
        client.setAddress(txtAddress.getText().trim());
        client.setTel(txtTel.getText().trim());
        client.setEmail(txtEmail.getText().trim());
        client.setNote(txtNote.getText().trim());

        BackgroundTask.run(this, () -> {
            new ClientService().addClient(client);
            return null;
        }, ignored -> {
            booking.setClient(client);
            JOptionPane.showMessageDialog(this, "Client registered successfully!");
            new ConfirmFrm(booking).setVisible(true);
            dispose();
        }, btnSave, btnReset, btnBack);
    }
}
