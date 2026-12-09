package view.booking;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import javax.swing.table.DefaultTableModel;
import dao.ClientDAO;
import model.Booking;
import model.Client;

public class SearchClientFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private Booking booking;
    private ArrayList<Client> listClient;
    private JTextField txtKey;
    private JButton btnSearch;
    private JButton btnAddClient;
    private JButton btnBack;
    private JTable tblClient;
    private SearchClientFrm mainFrm;

    public SearchClientFrm(Booking booking) {
        super("Search client");
        this.booking = booking;
        this.mainFrm = this;
        this.listClient = new ArrayList<Client>();

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Search client");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel pnSearch = new JPanel();
        pnSearch.setLayout(new BoxLayout(pnSearch, BoxLayout.X_AXIS));
        pnSearch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pnSearch.add(new JLabel("Client name: "));
        txtKey = new JTextField();
        pnSearch.add(txtKey);
        pnSearch.add(Box.createRigidArea(new Dimension(8, 0)));
        btnSearch = new JButton("Search");
        btnSearch.addActionListener(this);
        pnSearch.add(btnSearch);
        pnMain.add(pnSearch);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        tblClient = new JTable();
        JScrollPane scrollPane = new JScrollPane(tblClient);
        scrollPane.setPreferredSize(new Dimension(640, 220));
        tblClient.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblClient.rowAtPoint(e.getPoint());
                int col = tblClient.columnAtPoint(e.getPoint());
                if (row >= 0 && row < listClient.size()
                        && col >= 0 && col < tblClient.getColumnCount()) {
                    booking.setClient(listClient.get(row));
                    (new ConfirmFrm(booking)).setVisible(true);
                    mainFrm.dispose();
                }
            }
        });
        pnMain.add(scrollPane);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel pnBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnAddClient = new JButton("Add new client");
        btnAddClient.addActionListener(this);
        btnBack = new JButton("Back");
        btnBack.addActionListener(this);
        pnBottom.add(btnAddClient);
        pnBottom.add(btnBack);
        pnMain.add(pnBottom);

        this.setContentPane(pnMain);
        this.setSize(700, 400);
        this.setLocationRelativeTo(null);
        this.getRootPane().setDefaultButton(btnSearch);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!(e.getSource() instanceof JButton)) {
            return;
        }
        JButton btnClicked = (JButton) e.getSource();
        if (btnClicked.equals(btnBack)) {
            (new SearchFreeRoomFrm(booking.getCreator())).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnAddClient)) {
            (new AddClientFrm(booking)).setVisible(true);
            this.dispose();
            return;
        }
        if (btnClicked.equals(btnSearch)) {
            String key = txtKey.getText();
            if (key == null || key.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a client name keyword!");
                return;
            }
            ClientDAO cd = new ClientDAO();
            listClient = cd.searchClient(key.trim());

            String[] columnNames = { "Id", "Name", "ID Card", "Address", "Email", "Tel", "Note" };
            String[][] value = new String[listClient.size()][7];
            for (int i = 0; i < listClient.size(); i++) {
                Client c = listClient.get(i);
                value[i][0] = String.valueOf(c.getId());
                value[i][1] = c.getName();
                value[i][2] = c.getIdCard();
                value[i][3] = c.getAddress();
                value[i][4] = c.getEmail();
                value[i][5] = c.getTel();
                value[i][6] = c.getNote();
            }
            DefaultTableModel model = new DefaultTableModel(value, columnNames) {
                private static final long serialVersionUID = 1L;

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tblClient.setModel(model);

            if (listClient.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No client found matching \"" + key.trim() + "\". You can add a new client.");
            }
        }
    }
}
