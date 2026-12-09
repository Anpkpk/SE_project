package view.room;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.User;
import view.user.ManagerHomeFrm;

public class ManageRoomFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDel;
    private JButton btnBack;
    private User user;

    public ManageRoomFrm(User user) {
        super("Room management");
        this.user = user;

        JPanel listPane = new JPanel();
        listPane.setLayout(new BoxLayout(listPane, BoxLayout.PAGE_AXIS));

        JPanel lblPane = new JPanel();
        lblPane.setLayout(new BoxLayout(lblPane, BoxLayout.LINE_AXIS));
        lblPane.add(Box.createHorizontalGlue());
        JLabel lblUser = new JLabel("Logged in as: " + user.getName() + "   ");
        lblUser.setAlignmentX(Component.RIGHT_ALIGNMENT);
        lblPane.add(lblUser);
        listPane.add(Box.createRigidArea(new Dimension(0, 8)));
        listPane.add(lblPane);
        listPane.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel lblHome = new JLabel("Room management");
        lblHome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHome.setFont(lblHome.getFont().deriveFont(28.0f));
        listPane.add(lblHome);
        listPane.add(Box.createRigidArea(new Dimension(0, 20)));

        btnAdd = new JButton("Add room");
        btnAdd.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAdd.addActionListener(this);
        listPane.add(btnAdd);
        listPane.add(Box.createRigidArea(new Dimension(0, 10)));

        btnEdit = new JButton("Edit room");
        btnEdit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnEdit.addActionListener(this);
        listPane.add(btnEdit);
        listPane.add(Box.createRigidArea(new Dimension(0, 10)));

        btnDel = new JButton("Delete room");
        btnDel.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnDel.addActionListener(this);
        listPane.add(btnDel);
        listPane.add(Box.createRigidArea(new Dimension(0, 15)));

        btnBack = new JButton("Back");
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBack.addActionListener(this);
        listPane.add(btnBack);

        this.setSize(600, 320);
        this.setLocationRelativeTo(null);
        this.add(listPane, BorderLayout.CENTER);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            JButton btnClicked = (JButton) e.getSource();
            if (btnClicked.equals(btnEdit)) {
                (new SearchRoomFrm(user)).setVisible(true);
                this.dispose();
            } else if (btnClicked.equals(btnBack)) {
                (new ManagerHomeFrm(user)).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "This function is under construction!");
            }
        }
    }
}
