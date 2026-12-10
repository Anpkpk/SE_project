package view.user;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import model.User;
import view.booking.ManageBookingFrm;
import view.booking.SearchFreeRoomFrm;
import view.common.ThemeManager;
import view.common.UIHelper;

public class SellerHomeFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;

    public SellerHomeFrm(User user) {
        super("Front Desk & Sales Dashboard - Hotel Management System");
        this.user = user;
        UIHelper.initFrame(this, 780, 460);

        String roleTitle = (user != null && "receptionist".equalsIgnoreCase(user.getPosition()))
                ? "Receptionist Dashboard"
                : "Seller & Front Desk Dashboard";

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar(roleTitle,
                "Book rooms, check-in guests, record room services, cancel reservations & collect payments", user),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 22));
        body.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setPreferredSize(new java.awt.Dimension(920, 320));

        JButton btnBook = UIHelper.createDashboardTile(
                "Book Room (Multi-Room)",
                "Search free rooms by date, build a multi-room cart & assign a guest.",
                ThemeManager.PRIMARY);
        btnBook.addActionListener(e -> {
            new SearchFreeRoomFrm(user).setVisible(true);
            dispose();
        });

        JButton btnCheckin = UIHelper.createDashboardTile(
                "Check-in & Services",
                "Check in arriving guests and record extra services used during stay.",
                ThemeManager.SUCCESS);
        btnCheckin.addActionListener(e -> {
            new ManageBookingFrm(user, "All", 0).setVisible(true);
            dispose();
        });

        JButton btnCheckout = UIHelper.createDashboardTile(
                "Check-out & Payment",
                "Review itemized room + service charges and issue payment bills.",
                ThemeManager.ACCENT_GOLD);
        btnCheckout.addActionListener(e -> {
            new ManageBookingFrm(user, "Checked-in", 2).setVisible(true);
            dispose();
        });

        JButton btnCancel = UIHelper.createDashboardTile(
                "Cancel Booking",
                "Find pending reservations and cancel before check-in.",
                ThemeManager.DANGER);
        btnCancel.addActionListener(e -> {
            new ManageBookingFrm(user, "Pending Check-in", 0).setVisible(true);
            dispose();
        });

        grid.add(btnBook);
        grid.add(btnCheckin);
        grid.add(btnCheckout);
        grid.add(btnCancel);
        body.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton btnLogout = UIHelper.createDangerButton("Sign Out");
        btnLogout.addActionListener(e -> {
            new LoginFrm().setVisible(true);
            dispose();
        });
        footer.add(btnLogout);
        body.add(footer, BorderLayout.SOUTH);

        root.add(UIHelper.wrapCentered(body, 960), BorderLayout.CENTER);
        setContentPane(root);
    }
}
