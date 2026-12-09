package view.stat.room;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.User;
import view.user.ManagerHomeFrm;

public class SelectStatFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private User user;
    private JComboBox<String> cbxObject;
    private JComboBox<String> cbxType;
    private JButton btnStat;
    private JButton btnBack;

    public SelectStatFrm(User user) {
        super("Select statistic type");
        this.user = user;

        JPanel pnMain = new JPanel();
        pnMain.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Select statistic configuration");
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20.0f));
        pnMain.add(lblTitle);
        pnMain.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] objects = { "Hotel", "Room", "Service", "Client", "Income" };
        cbxObject = new JComboBox<String>(objects);
        cbxObject.addActionListener(this);

        cbxType = new JComboBox<String>();
        updateTypeOptions("Hotel");

        JPanel pnForm = new JPanel(new GridLayout(2, 2, 10, 12));
        pnForm.add(new JLabel("Statistic object:"));
        pnForm.add(cbxObject);
        pnForm.add(new JLabel("Statistic type:"));
        pnForm.add(cbxType);
        pnMain.add(pnForm);
        pnMain.add(Box.createRigidArea(new Dimension(0, 20)));

        btnStat = new JButton("View statistic");
        btnBack = new JButton("Back");
        btnStat.addActionListener(this);
        btnBack.addActionListener(this);

        JPanel pnButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        pnButtons.add(btnStat);
        pnButtons.add(btnBack);
        pnMain.add(pnButtons);

        this.setContentPane(pnMain);
        this.setSize(480, 250);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void updateTypeOptions(String selectedObject) {
        String[] types;
        if ("Room".equals(selectedObject)) {
            types = new String[] { "By revenue", "By occupied days", "By fill rate" };
        } else if ("Service".equals(selectedObject)) {
            types = new String[] { "By revenue", "By quantity" };
        } else if ("Client".equals(selectedObject)) {
            types = new String[] { "By revenue", "By number of stays" };
        } else if ("Income".equals(selectedObject)) {
            types = new String[] { "By month", "By quarter", "By year" };
        } else {
            types = new String[] { "By revenue", "By fill rate" };
        }
        cbxType.setModel(new DefaultComboBoxModel<String>(types));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(cbxObject)) {
            String selectedObject = (String) cbxObject.getSelectedItem();
            updateTypeOptions(selectedObject);
            return;
        }
        if (e.getSource().equals(btnBack)) {
            (new ManagerHomeFrm(user)).setVisible(true);
            this.dispose();
            return;
        }
        if (e.getSource().equals(btnStat)) {
            String selectedObject = (String) cbxObject.getSelectedItem();
            String selectedType = (String) cbxType.getSelectedItem();
            if ("Room".equals(selectedObject) && "By revenue".equals(selectedType)) {
                (new RoomStatFrm(user)).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "This statistic function is under construction!");
            }
        }
    }
}
