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
import view.booking.SearchFreeRoomFrm;

public class SellerHomeFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private JButton btnBooking;
    private JButton btnCancel;
    private JButton btnLogout;
    private User user;

    public SellerHomeFrm(User user) {
        super("Seller home");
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

        JLabel lblHome = new JLabel("Seller's home");
        lblHome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHome.setFont(lblHome.getFont().deriveFont(28.0f));
        listPane.add(lblHome);
        listPane.add(Box.createRigidArea(new Dimension(0, 20)));

        btnBooking = new JButton("Book room");
        btnBooking.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBooking.addActionListener(this);
        listPane.add(btnBooking);
        listPane.add(Box.createRigidArea(new Dimension(0, 10)));

        btnCancel = new JButton("Cancel booking");
        btnCancel.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCancel.addActionListener(this);
        listPane.add(btnCancel);
        listPane.add(Box.createRigidArea(new Dimension(0, 15)));

        btnLogout = new JButton("Logout");
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.addActionListener(this);
        listPane.add(btnLogout);

        this.setSize(600, 300);
        this.setLocationRelativeTo(null);
        this.add(listPane, BorderLayout.CENTER);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() instanceof JButton) {
            JButton btnClicked = (JButton) e.getSource();
            if (btnClicked.equals(btnBooking)) {
                (new SearchFreeRoomFrm(user)).setVisible(true);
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
