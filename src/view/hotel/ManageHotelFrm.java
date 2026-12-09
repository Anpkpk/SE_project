package view.hotel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Hotel;
import model.User;
import service.HotelService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.ManagerHomeFrm;

public class ManageHotelFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private ArrayList<Hotel> hotels = new ArrayList<Hotel>();
    private Hotel selectedHotel;

    private JTable tblHotels;
    private JTextField txtName;
    private JComboBox<Integer> cbxStar;
    private JTextField txtAddress;
    private JTextArea txtDes;
    private JButton btnSave;
    private JButton btnAddNew;
    private JButton btnBack;

    public ManageHotelFrm(User user) {
        super("Hotel Management");
        this.user = user;
        UIHelper.initFrame(this, 900, 560);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Hotel Management",
                "View and update hotel information, star rating & description", user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 16));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Left: Hotels table
        JPanel leftCard = UIHelper.createCardPanel(new BorderLayout(0, 10));
        leftCard.add(UIHelper.createSectionLabel("Registered Hotels"), BorderLayout.NORTH);
        tblHotels = new JTable();
        UIHelper.styleTable(tblHotels);
        tblHotels.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblHotels.getSelectedRow();
                if (row >= 0 && row < hotels.size()) {
                    populateForm(hotels.get(row));
                }
            }
        });
        leftCard.add(UIHelper.wrapTable(tblHotels), BorderLayout.CENTER);
        body.add(leftCard, BorderLayout.CENTER);

        // Right: Hotel form
        JPanel rightCard = UIHelper.createCardPanel(new BorderLayout(0, 12));
        rightCard.setPreferredSize(new Dimension(360, 0));
        rightCard.add(UIHelper.createSectionLabel("Hotel Details"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtName = new JTextField(18);
        UIHelper.setPlaceholder(txtName, "e.g. Metropole Hanoi");
        cbxStar = new JComboBox<Integer>(new Integer[] { 1, 2, 3, 4, 5 });
        cbxStar.setSelectedItem(5);
        txtAddress = new JTextField(18);
        UIHelper.setPlaceholder(txtAddress, "Street address, city");
        txtDes = new JTextArea(4, 18);
        txtDes.setLineWrap(true);
        txtDes.setWrapStyleWord(true);
        txtDes.setFont(ThemeManager.FONT_BODY);

        addRow(form, gbc, 0, "Hotel Name (*)", txtName);
        addRow(form, gbc, 1, "Star Rating", cbxStar);
        addRow(form, gbc, 2, "Address", txtAddress);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(UIHelper.createFieldLabel("Description"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(txtDes), gbc);

        rightCard.add(form, BorderLayout.CENTER);

        JPanel formActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        formActions.setOpaque(false);
        btnAddNew = UIHelper.createSecondaryButton("+ New Hotel");
        btnSave = UIHelper.createPrimaryButton("Save Changes");
        btnAddNew.addActionListener(e -> clearForNew());
        btnSave.addActionListener(e -> saveHotel());
        formActions.add(btnAddNew);
        formActions.add(btnSave);
        rightCard.add(formActions, BorderLayout.SOUTH);

        body.add(rightCard, BorderLayout.EAST);

        // Bottom bar
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Dashboard");
        btnBack.addActionListener(e -> {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        });
        bottom.add(btnBack);
        body.add(bottom, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        loadHotels();
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(UIHelper.createFieldLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void loadHotels() {
        BackgroundTask.run(this, () -> new HotelService().getAllHotels(), list -> {
            this.hotels = list;
            String[] cols = { "ID", "Name", "Stars", "Address" };
            Object[][] data = new Object[list.size()][4];
            for (int i = 0; i < list.size(); i++) {
                Hotel h = list.get(i);
                data[i][0] = h.getId();
                data[i][1] = h.getName();
                data[i][2] = starsText(h.getStarLevel());
                data[i][3] = h.getAddress();
            }
            tblHotels.setModel(UIHelper.readOnlyTableModel(data, cols));
            UIHelper.alignColumn(tblHotels, 0, SwingConstants.CENTER);
            UIHelper.alignColumn(tblHotels, 2, SwingConstants.CENTER);
            if (!list.isEmpty()) {
                tblHotels.setRowSelectionInterval(0, 0);
                populateForm(list.get(0));
            } else {
                clearForNew();
            }
        });
    }

    private String starsText(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.max(0, Math.min(5, stars)); i++) {
            sb.append("\u2605");
        }
        return sb.toString();
    }

    private void populateForm(Hotel hotel) {
        this.selectedHotel = hotel;
        txtName.setText(hotel.getName() != null ? hotel.getName() : "");
        cbxStar.setSelectedItem(Math.max(1, Math.min(5, hotel.getStarLevel())));
        txtAddress.setText(hotel.getAddress() != null ? hotel.getAddress() : "");
        txtDes.setText(hotel.getDes() != null ? hotel.getDes() : "");
        btnSave.setText("Save Changes");
    }

    private void clearForNew() {
        this.selectedHotel = null;
        tblHotels.clearSelection();
        txtName.setText("");
        cbxStar.setSelectedItem(5);
        txtAddress.setText("");
        txtDes.setText("");
        btnSave.setText("Add Hotel");
        txtName.requestFocusInWindow();
    }

    private void saveHotel() {
        Hotel h = new Hotel();
        if (selectedHotel != null) {
            h.setId(selectedHotel.getId());
        }
        h.setName(txtName.getText().trim());
        h.setStarLevel((Integer) cbxStar.getSelectedItem());
        h.setAddress(txtAddress.getText().trim());
        h.setDes(txtDes.getText().trim());

        boolean isUpdate = selectedHotel != null;
        BackgroundTask.run(this, () -> {
            HotelService svc = new HotelService();
            if (isUpdate) {
                svc.updateHotel(h);
            } else {
                svc.addHotel(h);
            }
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this,
                    isUpdate ? "Hotel updated successfully!" : "Hotel added successfully!");
            loadHotels();
        }, btnSave, btnAddNew);
    }
}
