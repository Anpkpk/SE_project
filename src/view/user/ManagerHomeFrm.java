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
import view.common.ThemeManager;
import view.common.UIHelper;
import view.hotel.ManageHotelFrm;
import view.room.ManageRoomFrm;
import view.service.ManageServiceFrm;
import view.stat.room.SelectStatFrm;

public class ManagerHomeFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;

    public ManagerHomeFrm(User user) {
        super("Manager Dashboard - Hotel Management System");
        this.user = user;
        UIHelper.initFrame(this, 780, 480);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Manager Dashboard",
                "Manage hotel profile, rooms, service catalog, and business analytics", user), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 22));
        body.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setPreferredSize(new java.awt.Dimension(920, 320));

        JButton btnHotel = UIHelper.createDashboardTile(
                "Hotel Management",
                "Edit hotel name, star rating, address, and description.",
                ThemeManager.ACCENT_GOLD);
        btnHotel.addActionListener(e -> {
            new ManageHotelFrm(user).setVisible(true);
            dispose();
        });

        JButton btnRoom = UIHelper.createDashboardTile(
                "Room Management",
                "Add new rooms, update nightly rates, filter, or delete rooms.",
                ThemeManager.PRIMARY);
        btnRoom.addActionListener(e -> {
            new ManageRoomFrm(user).setVisible(true);
            dispose();
        });

        JButton btnService = UIHelper.createDashboardTile(
                "Service Catalog",
                "Configure extra guest services such as Breakfast, Laundry & Spa.",
                ThemeManager.SUCCESS);
        btnService.addActionListener(e -> {
            new ManageServiceFrm(user).setVisible(true);
            dispose();
        });

        JButton btnStat = UIHelper.createDashboardTile(
                "Statistics & Reports",
                "View Room, Service, Client, Income & Hotel analytics with charts.",
                ThemeManager.BG_HEADER);
        btnStat.addActionListener(e -> {
            new SelectStatFrm(user).setVisible(true);
            dispose();
        });

        grid.add(btnHotel);
        grid.add(btnRoom);
        grid.add(btnService);
        grid.add(btnStat);
        body.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JButton btnFrontDesk = UIHelper.createSecondaryButton("Open Front Desk & Bookings \u2192");
        btnFrontDesk.addActionListener(e -> {
            new ManageBookingFrm(user, "All", 0).setVisible(true);
            dispose();
        });
        footer.add(btnFrontDesk, BorderLayout.WEST);

        JPanel rightFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightFooter.setOpaque(false);
        JButton btnLogout = UIHelper.createDangerButton("Sign Out");
        btnLogout.addActionListener(e -> {
            new LoginFrm().setVisible(true);
            dispose();
        });
        rightFooter.add(btnLogout);
        footer.add(rightFooter, BorderLayout.EAST);

        body.add(footer, BorderLayout.SOUTH);
        root.add(UIHelper.wrapCentered(body, 960), BorderLayout.CENTER);
        setContentPane(root);
    }
}
