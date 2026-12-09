package view.service;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Service;
import model.User;
import service.ServiceService;
import view.common.BackgroundTask;
import view.common.ThemeManager;
import view.common.UIHelper;
import view.user.ManagerHomeFrm;

public class ManageServiceFrm extends JFrame {
    private static final long serialVersionUID = 1L;

    private final User user;
    private ArrayList<Service> services = new ArrayList<Service>();
    private Service selectedService;

    private JTable tblServices;
    private JTextField txtName;
    private JTextField txtUnity;
    private JTextField txtPrice;
    private JTextField txtDes;
    private JButton btnSave;
    private JButton btnNew;
    private JButton btnDelete;
    private JButton btnBack;

    public ManageServiceFrm(User user) {
        super("Service Catalog Management");
        this.user = user;
        UIHelper.initFrame(this, 900, 540);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeManager.BG_APP);
        root.add(UIHelper.createHeaderBar("Hotel Services Catalog",
                "Manage extra services available for guests (Breakfast, Laundry, Spa, etc.)", user),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Left: Table
        JPanel leftCard = UIHelper.createCardPanel(new BorderLayout(0, 10));
        leftCard.add(UIHelper.createSectionLabel("Available Services"), BorderLayout.NORTH);
        tblServices = new JTable();
        UIHelper.styleTable(tblServices);
        tblServices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblServices.getSelectedRow();
                if (row >= 0 && row < services.size()) {
                    populateForm(services.get(row));
                }
            }
        });
        leftCard.add(UIHelper.wrapTable(tblServices), BorderLayout.CENTER);
        body.add(leftCard, BorderLayout.CENTER);

        // Right: Form
        JPanel rightCard = UIHelper.createCardPanel(new BorderLayout(0, 12));
        rightCard.setPreferredSize(new Dimension(340, 0));
        rightCard.add(UIHelper.createSectionLabel("Service Details"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtName = new JTextField(16);
        UIHelper.setPlaceholder(txtName, "e.g. Buffet Breakfast");
        txtUnity = new JTextField(16);
        UIHelper.setPlaceholder(txtUnity, "e.g. portion, kg, hour");
        txtPrice = new JTextField(16);
        UIHelper.setPlaceholder(txtPrice, "e.g. 15");
        txtDes = new JTextField(16);
        UIHelper.setPlaceholder(txtDes, "Short description");

        addRow(form, gbc, 0, "Name (*)", txtName);
        addRow(form, gbc, 1, "Unit", txtUnity);
        addRow(form, gbc, 2, "Price (*)", txtPrice);
        addRow(form, gbc, 3, "Description", txtDes);

        rightCard.add(form, BorderLayout.CENTER);

        JPanel formBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        formBtns.setOpaque(false);
        btnNew = UIHelper.createSecondaryButton("+ New");
        btnDelete = UIHelper.createDangerButton("Delete");
        btnDelete.setEnabled(false);
        btnSave = UIHelper.createPrimaryButton("Add Service");

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> saveService());
        btnDelete.addActionListener(e -> deleteSelected());

        formBtns.add(btnNew);
        formBtns.add(btnDelete);
        formBtns.add(btnSave);
        rightCard.add(formBtns, BorderLayout.SOUTH);

        body.add(rightCard, BorderLayout.EAST);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        btnBack = UIHelper.createSecondaryButton("\u2190 Back to Dashboard");
        btnBack.addActionListener(e -> {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        });
        bottom.add(btnBack);
        body.add(bottom, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
        loadServices();
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(UIHelper.createFieldLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void loadServices() {
        BackgroundTask.run(this, () -> new ServiceService().getAllServices(), list -> {
            this.services = list;
            String[] cols = { "ID", "Name", "Unit", "Price", "Description" };
            Object[][] data = new Object[list.size()][5];
            for (int i = 0; i < list.size(); i++) {
                Service s = list.get(i);
                data[i][0] = s.getId();
                data[i][1] = s.getName();
                data[i][2] = s.getUnity();
                data[i][3] = UIHelper.formatMoney(s.getPrice());
                data[i][4] = s.getDes();
            }
            tblServices.setModel(UIHelper.readOnlyTableModel(data, cols));
            UIHelper.alignColumn(tblServices, 0, SwingConstants.CENTER);
            UIHelper.alignColumn(tblServices, 3, SwingConstants.RIGHT);
            clearForm();
        });
    }

    private void populateForm(Service s) {
        this.selectedService = s;
        txtName.setText(s.getName());
        txtUnity.setText(s.getUnity() != null ? s.getUnity() : "");
        txtPrice.setText(s.getPrice() != null ? s.getPrice().toPlainString() : "0");
        txtDes.setText(s.getDes() != null ? s.getDes() : "");
        btnSave.setText("Save Changes");
        btnDelete.setEnabled(true);
    }

    private void clearForm() {
        this.selectedService = null;
        tblServices.clearSelection();
        txtName.setText("");
        txtUnity.setText("");
        txtPrice.setText("");
        txtDes.setText("");
        btnSave.setText("Add Service");
        btnDelete.setEnabled(false);
    }

    private void saveService() {
        BigDecimal price;
        try {
            price = new BigDecimal(txtPrice.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price number!", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Service s = new Service();
        if (selectedService != null) {
            s.setId(selectedService.getId());
        }
        s.setName(txtName.getText().trim());
        s.setUnity(txtUnity.getText().trim());
        s.setPrice(price);
        s.setDes(txtDes.getText().trim());

        boolean isUpdate = selectedService != null;
        BackgroundTask.run(this, () -> {
            ServiceService svc = new ServiceService();
            if (isUpdate) {
                svc.updateService(s);
            } else {
                svc.addService(s);
            }
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this,
                    isUpdate ? "Service updated successfully!" : "Service added successfully!");
            loadServices();
        }, btnSave, btnDelete, btnNew);
    }

    private void deleteSelected() {
        if (selectedService == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete service \"" + selectedService.getName() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        int id = selectedService.getId();
        BackgroundTask.run(this, () -> {
            new ServiceService().deleteService(id);
            return null;
        }, ignored -> {
            JOptionPane.showMessageDialog(this, "Service deleted successfully!");
            loadServices();
        }, btnDelete, btnSave);
    }
}
