package view.booking;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import dao.ClientDAO;
import model.Booking;
import model.Client;

public class AddClientFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private Booking booking;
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
        super("Add new client");
        this.booking = booking;

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Add new client");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        txtName = new JTextField(20);
        txtIdCard = new JTextField(20);
        txtAddress = new JTextField(20);
        txtTel = new JTextField(20);
        txtEmail = new JTextField(20);
        txtNote = new JTextField(20);

        JPanel pnForm = new JPanel(new GridLayout(6, 2, 10, 8));
        pnForm.add(new JLabel("Full name (*):"));
        pnForm.add(txtName);
        pnForm.add(new JLabel("ID Card (*):"));
        pnForm.add(txtIdCard);
        pnForm.add(new JLabel("Address:"));
        pnForm.add(txtAddress);
        pnForm.add(new JLabel("Telephone:"));
        pnForm.add(txtTel);
        pnForm.add(new JLabel("Email:"));
        pnForm.add(txtEmail);
        pnForm.add(new JLabel("Note:"));
        pnForm.add(txtNote);
        pnMain.add(pnForm);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        btnSave = new JButton("Save");
        btnReset = new JButton("Reset");
        btnBack = new JButton("Back");
        btnSave.addActionListener(this);
        btnReset.addActionListener(this);
        btnBack.addActionListener(this);

        JPanel pnButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnButtons.add(btnSave);
        pnButtons.add(btnReset);
        pnButtons.add(btnBack);
        pnMain.add(pnButtons);

        this.setContentPane(pnMain);
        this.setSize(520, 350);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnReset)) {
            txtName.setText("");
            txtIdCard.setText("");
            txtAddress.setText("");
            txtTel.setText("");
            txtEmail.setText("");
            txtNote.setText("");
            return;
        }
        if (btnClicked.equals(btnBack)) {
            (new SearchClientFrm(booking)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnSave)) {
            String name = txtName.getText().trim();
            String idCard = txtIdCard.getText().trim();
            if (name.isEmpty() || idCard.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Full name and ID Card are required!");
                return;
            }

            Client client = new Client();
            client.setName(name);
            client.setIdCard(idCard);
            client.setAddress(txtAddress.getText().trim());
            client.setTel(txtTel.getText().trim());
            client.setEmail(txtEmail.getText().trim());
            client.setNote(txtNote.getText().trim());

            ClientDAO cd = new ClientDAO();
            if (cd.addClient(client)) {
                booking.setClient(client);
                JOptionPane.showMessageDialog(this, "Client added successfully!");
                (new ConfirmFrm(booking)).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add client!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
