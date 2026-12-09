package view.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Room;
import model.User;
import service.RoomService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;

/**
 * Supports both Adding a new room (when room == null) and Editing an existing room.
 */
public class EditRoomFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private final Room room;
    private final boolean isAddMode;

    private JTextField txtId;
    private JTextField txtName;
    private JComboBox<String> cbxType;
    private JTextField txtPrice;
    private JTextField txtDes;
    private JButton btnSave;
    private JButton btnReset;
    private JButton btnBack;

    public EditRoomFrm(User user, Room room) {
        super(room == null ? "Add New Room" : "Edit Room");
        this.user = user;
        this.room = room;
        this.isAddMode = (room == null);

        UIHelper.initFrame(this, 560, 440);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar(
                isAddMode ? "Add New Room" : "Edit Room " + room.getName(),
                isAddMode ? "Register a new room in the hotel inventory" : "Modify room details and nightly rate",
                user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JPanel card = UIHelper.createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtId = new JTextField(18);
        txtId.setEditable(false);
        txtName = new JTextField(18);
        UIHelper.setPlaceholder(txtName, "e.g. 301");
        cbxType = new JComboBox<String>(new String[] { "single", "double", "twin", "vip", "suite" });
        cbxType.setEditable(true);
        txtPrice = new JTextField(18);
        UIHelper.setPlaceholder(txtPrice, "e.g. 1000");
        txtDes = new JTextField(18);
        UIHelper.setPlaceholder(txtDes, "e.g. garden view, balcony");

        int row = 0;
        if (!isAddMode) {
            addRow(card, gbc, row++, "Room ID", txtId);
        }
        addRow(card, gbc, row++, "Room Name (*)", txtName);
        addRow(card, gbc, row++, "Room Type (*)", cbxType);
        addRow(card, gbc, row++, "Price / Night (*)", txtPrice);
        addRow(card, gbc, row++, "Description", txtDes);

        body.add(card, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back");
        btnReset = UIHelper.createSecondaryButton("Reset");
        btnSave = isAddMode ? UIHelper.createSuccessButton("Add Room") : UIHelper.createPrimaryButton("Save Changes");

        btnBack.addActionListener(e -> {
            new ManageRoomFrm(user).setVisible(true);
            dispose();
        });
        btnReset.addActionListener(e -> initForm());
        btnSave.addActionListener(e -> saveRoom());

        actions.add(btnBack);
        actions.add(btnReset);
        actions.add(btnSave);
        body.add(actions, BorderLayout.SOUTH);

        initForm();

        root.add(body, BorderLayout.CENTER);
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

    private void initForm() {
        if (!isAddMode) {
            txtId.setText(String.valueOf(room.getId()));
            txtName.setText(room.getName());
            cbxType.setSelectedItem(room.getType());
            txtPrice.setText(room.getPrice() != null ? room.getPrice().toPlainString() : "0");
            txtDes.setText(room.getDes() != null ? room.getDes() : "");
        } else {
            txtName.setText("");
            cbxType.setSelectedIndex(0);
            txtPrice.setText("");
            txtDes.setText("");
        }
    }

    private void saveRoom() {
        String priceStr = txtPrice.getText().trim();
        BigDecimal price = null;
        if (!priceStr.isEmpty()) {
            try {
                price = new BigDecimal(priceStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid price format! Please enter a valid number.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Object typeVal = cbxType.getEditor().getItem();
        String typeStr = typeVal != null ? typeVal.toString().trim() : "";

        Room target = new Room();
        if (!isAddMode) {
            target.setId(room.getId());
        }
        target.setName(txtName.getText().trim());
        target.setType(typeStr);
        target.setPrice(price);
        target.setDes(txtDes.getText().trim());

        BackgroundTask.run(this, () -> {
            RoomService svc = new RoomService();
            if (isAddMode) {
                svc.addRoom(target);
            } else {
                svc.updateRoom(target);
            }
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this,
                    isAddMode ? "Room added successfully!" : "The room is successfully updated!");
            new ManageRoomFrm(user).setVisible(true);
            dispose();
        }, btnSave, btnReset, btnBack);
    }
}
