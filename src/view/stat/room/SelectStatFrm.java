package view.stat.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.User;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.ManagerHomeFrm;

public class SelectStatFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private JComboBox<String> cbxObject;
    private JComboBox<String> cbxType;
    private JButton btnStat;
    private JButton btnBack;

    public SelectStatFrm(User user) {
        super("Statistics & Analytics");
        this.user = user;
        UIHelper.initFrame(this, 560, 360);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Statistics & Reports",
                "Choose a report category and metric to analyze hotel performance", user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JPanel card = UIHelper.createCardPanel(new BorderLayout(0, 12));
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        String[] objects = { "Room", "Service", "Client", "Income", "Hotel" };
        cbxObject = new JComboBox<String>(objects);
        cbxObject.addActionListener(e -> updateTypeOptions((String) cbxObject.getSelectedItem()));

        cbxType = new JComboBox<String>();
        updateTypeOptions("Room");

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(UIHelper.createFieldLabel("Report Category:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cbxObject, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(UIHelper.createFieldLabel("Metric / Grouping:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cbxType, gbc);

        card.add(form, BorderLayout.CENTER);
        JLabel hint = new JLabel("All categories include interactive date pickers, KPI summaries, and visual charts.");
        hint.setFont(ThemeManager.FONT_SMALL);
        hint.setForeground(ThemeManager.TEXT_MUTED);
        card.add(hint, BorderLayout.SOUTH);
        body.add(card, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Dashboard");
        btnStat = UIHelper.createPrimaryButton("Open Report \u2192");

        btnBack.addActionListener(e -> {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        });
        btnStat.addActionListener(e -> openReport());

        actions.add(btnBack);
        actions.add(btnStat);
        body.add(actions, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnStat);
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

    private void openReport() {
        String selectedObject = (String) cbxObject.getSelectedItem();
        String selectedType = (String) cbxType.getSelectedItem();
        if ("Room".equals(selectedObject)) {
            new RoomStatFrm(user, selectedType).setVisible(true);
        } else {
            new GeneralStatFrm(user, selectedObject, selectedType).setVisible(true);
        }
        dispose();
    }
}
