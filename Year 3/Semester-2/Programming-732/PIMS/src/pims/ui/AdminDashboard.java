package pims.ui;

import pims.model.User;
import pims.ui.panels.MedicinePanel;
import pims.ui.panels.ReportsPanel;
import pims.ui.panels.SupplierPanel;
import pims.ui.panels.UserPanel;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Administrator workspace: medicines, suppliers, users and reports. */
public class AdminDashboard extends JFrame {

    private final User admin;
    private final MedicinePanel medicinePanel = new MedicinePanel();
    private final SupplierPanel supplierPanel = new SupplierPanel();
    private final UserPanel userPanel;
    private final ReportsPanel reportsPanel = new ReportsPanel();

    public AdminDashboard(User admin) {
        this.admin = admin;
        this.userPanel = new UserPanel(admin);

        setTitle("PIMS - Administrator | " + admin.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1240, 790);
        setMinimumSize(new Dimension(1080, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        add(buildBanner(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_LABEL);
        tabs.setBackground(UITheme.BG);
        tabs.setBorder(new EmptyBorder(8, 10, 10, 10));
        tabs.addTab("  Manage Medicines  ", medicinePanel);
        tabs.addTab("  Manage Suppliers  ", supplierPanel);
        tabs.addTab("  Manage Users  ", userPanel);
        tabs.addTab("  Reports  ", reportsPanel);

        tabs.addChangeListener(e -> {
            int index = tabs.getSelectedIndex();
            if (index == 0) {
                medicinePanel.reload("");
            } else if (index == 1) {
                supplierPanel.reload();
            } else if (index == 2) {
                userPanel.reload();
            }
        });

        add(tabs, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    private JPanel buildBanner() {
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel who = new JLabel(admin.getFullName() + "  |  Administrator");
        who.setForeground(Color.WHITE);
        who.setFont(UITheme.FONT_LABEL);

        JButton logout = UITheme.dangerButton("Log Out");
        logout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmExit();
            }
        });

        right.add(who);
        right.add(logout);
        return UITheme.banner("Administrator Dashboard",
                "HealthFirst Pharmacy - inventory, staff and business reporting", right);
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Log out of the administrator dashboard?",
                "Log Out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
