package view.booking;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import model.Booking;
import model.Client;
import service.ClientService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;

public class SearchClientFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Booking booking;
    private ArrayList<Client> listClient = new ArrayList<Client>();
    private JTextField txtKey;
    private JButton btnSearch;
    private JButton btnSelect;
    private JButton btnAddClient;
    private JButton btnBack;
    private JTable tblClient;

    public SearchClientFrm(Booking booking) {
        super("Book Room - Step 2: Select Client");
        this.booking = booking;
        UIHelper.initFrame(this, 860, 540);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        int roomCount = booking.getBookedRoom().size();
        String sub = roomCount + (roomCount == 1 ? " room" : " rooms")
                + " in cart \u2022 Estimated subtotal: " + UIHelper.formatMoney(booking.getSubtotal());
        root.add(UIHelper.createHeaderBar("Book Room \u2022 Step 2 of 3", sub, booking.getCreator()),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel card = UIHelper.createCardPanel(new BorderLayout(0, 12));
        JPanel pnSearch = new JPanel(new BorderLayout(10, 0));
        pnSearch.setOpaque(false);

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        searchLeft.add(UIHelper.createFieldLabel("Client Name:"));
        txtKey = new JTextField(22);
        UIHelper.setPlaceholder(txtKey, "Enter client name keyword...");
        searchLeft.add(txtKey);
        btnSearch = UIHelper.createPrimaryButton("Search");
        btnSearch.addActionListener(e -> doSearch());
        searchLeft.add(btnSearch);

        btnAddClient = UIHelper.createSuccessButton("+ Add New Client");
        btnAddClient.addActionListener(e -> {
            new AddClientFrm(booking).setVisible(true);
            dispose();
        });

        pnSearch.add(searchLeft, BorderLayout.WEST);
        pnSearch.add(btnAddClient, BorderLayout.EAST);
        card.add(pnSearch, BorderLayout.NORTH);

        tblClient = new JTable();
        UIHelper.styleTable(tblClient);
        tblClient.getSelectionModel().addListSelectionListener(
                e -> btnSelect.setEnabled(tblClient.getSelectedRow() >= 0));
        UIHelper.onDoubleClick(tblClient, row -> selectClient());
        card.add(UIHelper.wrapTable(tblClient), BorderLayout.CENTER);

        JLabel hint = new JLabel("Tip: Double-click a client row or click 'Select Client' to continue.");
        hint.setFont(ThemeManager.FONT_SMALL);
        hint.setForeground(ThemeManager.TEXT_MUTED);
        card.add(hint, BorderLayout.SOUTH);
        body.add(card, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Rooms");
        btnBack.addActionListener(e -> {
            new SearchFreeRoomFrm(booking).setVisible(true);
            dispose();
        });
        btnSelect = UIHelper.createPrimaryButton("Select Client \u2192");
        btnSelect.setEnabled(false);
        btnSelect.addActionListener(e -> selectClient());
        bottom.add(btnBack);
        bottom.add(btnSelect);
        body.add(bottom, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSearch);
    }

    private void doSearch() {
        String key = txtKey.getText();
        BackgroundTask.run(this, () -> new ClientService().searchClient(key),
                clients -> showClients(key, clients), btnSearch);
    }

    private void selectClient() {
        int row = tblClient.getSelectedRow();
        if (row >= 0 && row < listClient.size()) {
            booking.setClient(listClient.get(row));
            new ConfirmFrm(booking).setVisible(true);
            dispose();
        }
    }

    private void showClients(String key, ArrayList<Client> clients) {
        listClient = clients;
        String[] columnNames = { "ID", "Name", "ID Card / CCCD", "Address", "Email", "Telephone", "Note" };
        Object[][] value = new Object[listClient.size()][7];
        for (int i = 0; i < listClient.size(); i++) {
            Client c = listClient.get(i);
            value[i][0] = c.getId();
            value[i][1] = c.getName();
            value[i][2] = c.getIdCard();
            value[i][3] = c.getAddress();
            value[i][4] = c.getEmail();
            value[i][5] = c.getTel();
            value[i][6] = c.getNote();
        }
        tblClient.setModel(UIHelper.readOnlyTableModel(value, columnNames));
        UIHelper.alignColumn(tblClient, 0, SwingConstants.CENTER);
        btnSelect.setEnabled(false);

        if (listClient.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No client found matching \"" + key.trim() + "\". You can click '+ Add New Client'.");
        }
    }
}
