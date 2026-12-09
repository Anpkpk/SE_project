package view.room;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import dao.RoomDAO;
import model.Room;
import model.User;
import view.user.ManagerHomeFrm;

public class EditRoomFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private Room room;
    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtType;
    private JTextField txtPrice;
    private JTextField txtDes;
    private JButton btnUpdate;
    private JButton btnReset;
    private JButton btnBack;
    private User user;

    public EditRoomFrm(User user, Room room) {
        super("Edit a room");
        this.user = user;
        this.room = room;

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblHome = new JLabel("Edit a room");
        lblHome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHome.setFont(lblHome.getFont().deriveFont(20.0f));
        pnMain.add(lblHome);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        txtId = new JTextField(15);
        txtId.setEditable(false);
        txtName = new JTextField(15);
        txtType = new JTextField(15);
        txtPrice = new JTextField(15);
        txtDes = new JTextField(15);

        JPanel content = new JPanel(new GridLayout(5, 2, 10, 8));
        content.add(new JLabel("Room ID:"));
        content.add(txtId);
        content.add(new JLabel("Room name:"));
        content.add(txtName);
        content.add(new JLabel("Type:"));
        content.add(txtType);
        content.add(new JLabel("Price:"));
        content.add(txtPrice);
        content.add(new JLabel("Description:"));
        content.add(txtDes);
        pnMain.add(content);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        btnUpdate = new JButton("Update");
        btnReset = new JButton("Reset");
        btnBack = new JButton("Back");
        btnUpdate.addActionListener(this);
        btnReset.addActionListener(this);
        btnBack.addActionListener(this);

        JPanel pnButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnButtons.add(btnUpdate);
        pnButtons.add(btnReset);
        pnButtons.add(btnBack);
        pnMain.add(pnButtons);

        initForm();

        this.setContentPane(pnMain);
        this.setSize(520, 320);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initForm() {
        if (room != null) {
            txtId.setText(String.valueOf(room.getId()));
            txtName.setText(room.getName());
            txtType.setText(room.getType());
            txtPrice.setText(room.getPrice() != null ? room.getPrice().toPlainString() : "0");
            txtDes.setText(room.getDes());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnReset)) {
            initForm();
            return;
        }
        if (btnClicked.equals(btnBack)) {
            (new SearchRoomFrm(user)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnUpdate)) {
            btnUpdateClick();
        }
    }

    private void btnUpdateClick() {
        String name = txtName.getText().trim();
        String type = txtType.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String des = txtDes.getText().trim();

        if (name.isEmpty() || type.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Room name, type, and price are required!");
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceStr);
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Price must be a non-negative number!");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price format! Please enter a valid number.");
            return;
        }

        room.setName(name);
        room.setType(type);
        room.setPrice(price);
        room.setDes(des);

        RoomDAO rd = new RoomDAO();
        if (rd.updateRoom(room)) {
            JOptionPane.showMessageDialog(this, "The room is successfully updated!");
            (new ManagerHomeFrm(user)).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update the room!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
