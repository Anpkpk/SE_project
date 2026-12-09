package view.user;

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
import view.room.ManageRoomFrm;
import view.stat.room.SelectStatFrm;

public class ManagerHomeFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private JButton btnHotel;
    private JButton btnRoom;
    private JButton btnStat;
    private JButton btnLogout;
    private User user;

    public ManagerHomeFrm(User user) {
        super("Manager home");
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

        JLabel lblHome = new JLabel("Manager's home");
        lblHome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHome.setFont(lblHome.getFont().deriveFont(28.0f));
        listPane.add(lblHome);
        listPane.add(Box.createRigidArea(new Dimension(0, 20)));

        btnHotel = new JButton("Hotel management");
        btnHotel.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHotel.addActionListener(this);
        listPane.add(btnHotel);
        listPane.add(Box.createRigidArea(new Dimension(0, 10)));

        btnRoom = new JButton("Room management");
        btnRoom.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRoom.addActionListener(this);
        listPane.add(btnRoom);
        listPane.add(Box.createRigidArea(new Dimension(0, 10)));

        btnStat = new JButton("View statistic");
        btnStat.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnStat.addActionListener(this);
        listPane.add(btnStat);
        listPane.add(Box.createRigidArea(new Dimension(0, 15)));

        btnLogout = new JButton("Logout");
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.addActionListener(this);
        listPane.add(btnLogout);

        this.setSize(600, 320);
        this.setLocationRelativeTo(null);
        this.add(listPane, BorderLayout.CENTER);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            JButton btnClicked = (JButton) e.getSource();
            if (btnClicked.equals(btnRoom)) {
                (new ManageRoomFrm(user)).setVisible(true);
                this.dispose();
            } else if (btnClicked.equals(btnStat)) {
                (new SelectStatFrm(user)).setVisible(true);
                this.dispose();
            } else if (btnClicked.equals(btnLogout)) {
                (new LoginFrm()).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "This function is under construction!");
            }
        }
    }
}
