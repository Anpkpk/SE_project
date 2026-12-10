package view.user;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import model.User;
import service.UserService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;

public class LoginFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrm() {
        super("Hotel Management System - Sign In");
        ThemeManager.install();

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(ThemeManager.BG_APP);
        outer.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createLineBorder(ThemeManager.BORDER_LIGHT, 1));
        root.setPreferredSize(new Dimension(760, 450));

        // Left dark navy brand hero
        JPanel hero = new JPanel();
        hero.setBackground(ThemeManager.BG_HEADER);
        hero.setPreferredSize(new Dimension(280, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(38, 28, 38, 28));
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));

        JLabel lblStars = new JLabel("\u2605  \u2605  \u2605  \u2605  \u2605");
        lblStars.setFont(new Font(ThemeManager.FONT_FAMILY, Font.PLAIN, 15));
        lblStars.setForeground(ThemeManager.ACCENT_GOLD);
        lblStars.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(lblStars);
        hero.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel lblBrand = new JLabel("<html>GRAND<br/>METROPOLE</html>");
        lblBrand.setFont(new Font(ThemeManager.FONT_FAMILY, Font.BOLD, 26));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(lblBrand);
        hero.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel lblTagline = new JLabel("<html><body style='width:205px;color:#CBD5E1;'>"
                + "Hospitality operations, multi-room reservations, front-desk billing &amp; executive analytics."
                + "</body></html>");
        lblTagline.setFont(ThemeManager.FONT_SMALL);
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(lblTagline);

        hero.add(Box.createVerticalGlue());

        JLabel lblFooter = new JLabel("Grand Metropole \u2022 Hotel Suite");
        lblFooter.setFont(ThemeManager.FONT_SMALL);
        lblFooter.setForeground(new Color(0x94, 0xA3, 0xB8));
        lblFooter.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(lblFooter);

        // Right sign-in panel
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblHeading = new JLabel("Welcome back");
        lblHeading.setFont(ThemeManager.FONT_HERO);
        lblHeading.setForeground(ThemeManager.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(lblHeading, gbc);

        JLabel lblSub = new JLabel("Sign in with your staff account to continue");
        lblSub.setFont(ThemeManager.FONT_SMALL);
        lblSub.setForeground(ThemeManager.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        form.add(lblSub, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        form.add(UIHelper.createFieldLabel("Username"), gbc);

        txtUsername = new JTextField(18);
        txtUsername.setPreferredSize(new Dimension(260, 36));
        UIHelper.setPlaceholder(txtUsername, "e.g. manager, seller, recept");
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(txtUsername, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        form.add(UIHelper.createFieldLabel("Password"), gbc);

        txtPassword = new JPasswordField(18);
        txtPassword.setPreferredSize(new Dimension(260, 36));
        txtPassword.putClientProperty("FlatLaf.style", "showRevealButton: true");
        UIHelper.setPlaceholder(txtPassword, "Enter your password");
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 22, 0);
        form.add(txtPassword, gbc);

        btnLogin = UIHelper.createPrimaryButton("Sign In");
        btnLogin.setPreferredSize(new Dimension(260, 40));
        btnLogin.addActionListener(e -> doLogin());
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(btnLogin, gbc);

        right.add(form);

        root.add(hero, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        outer.add(root);

        setContentPane(outer);
        UIHelper.initFrame(this, 840, 540);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        BackgroundTask.run(this, () -> new UserService().login(username, password), this::openHome, btnLogin);
    }

    private void openHome(User user) {
        String pos = user.getPosition() != null ? user.getPosition().trim().toLowerCase() : "";
        if ("manager".equals(pos) || "administrator".equals(pos)) {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        } else {
            new SellerHomeFrm(user).setVisible(true);
            dispose();
        }
    }

    public static void main(String[] args) {
        ThemeManager.install();
        SwingUtilities.invokeLater(() -> {
            LoginFrm myFrame = new LoginFrm();
            myFrame.setVisible(true);
        });
    }
}
