package view.user;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import dao.DAO;
import dao.UserDAO;
import model.User;

public class LoginFrm extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrm() {
        super("Login");

        txtUsername = new JTextField(15);
        txtPassword = new JPasswordField(15);
        txtPassword.setEchoChar('*');
        btnLogin = new JButton("Login");
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel pnMain = new JPanel();
        pnMain.setLayout(new BoxLayout(pnMain, BoxLayout.PAGE_AXIS));
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel lblHome = new JLabel("Login");
        lblHome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblHome.setFont(lblHome.getFont().deriveFont(20.0f));
        pnMain.add(lblHome);
        pnMain.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel pnUsername = new JPanel(new FlowLayout());
        pnUsername.add(new JLabel("Username:"));
        pnUsername.add(txtUsername);
        pnMain.add(pnUsername);

        JPanel pnPass = new JPanel(new FlowLayout());
        pnPass.add(new JLabel("Password:"));
        pnPass.add(txtPassword);
        pnMain.add(pnPass);

        pnMain.add(Box.createRigidArea(new Dimension(0, 5)));
        pnMain.add(btnLogin);
        pnMain.add(Box.createRigidArea(new Dimension(0, 10)));

        btnLogin.addActionListener(this);

        this.setSize(400, 220);
        this.setLocationRelativeTo(null);
        this.setContentPane(pnMain);
        this.getRootPane().setDefaultButton(btnLogin);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if ((e.getSource() instanceof JButton)
                && (((JButton) e.getSource()).equals(btnLogin))) {
            User user = new User();
            user.setUsername(txtUsername.getText().trim());
            user.setPassword(new String(txtPassword.getPassword()));

            UserDAO ud = new UserDAO();
            if (DAO.con == null) {
                JOptionPane.showMessageDialog(this,
                        "Cannot connect to database! Please check config/db.properties and MySQL server.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (ud.checkLogin(user)) {
                if (user.getPosition().equalsIgnoreCase("manager")) {
                    (new ManagerHomeFrm(user)).setVisible(true);
                    this.dispose();
                } else if (user.getPosition().equalsIgnoreCase("seller")) {
                    (new SellerHomeFrm(user)).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "The function of the role " + user.getPosition() + " is under construction!");
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Incorrect username and/or password!");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrm myFrame = new LoginFrm();
                myFrame.setVisible(true);
            }
        });
    }
}
