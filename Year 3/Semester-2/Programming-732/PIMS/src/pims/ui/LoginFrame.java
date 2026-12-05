package pims.ui;

import pims.dao.UserDAO;
import pims.db.DBConnection;
import pims.model.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

/** Secure login screen. Sends Admins and Cashiers to different dashboards. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JButton loginButton = UITheme.primaryButton("Sign In");
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("PIMS - HealthFirst Pharmacy | Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 520);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildBrandingPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel buildBrandingPanel() {
        UITheme.GradientPanel panel = new UITheme.GradientPanel(UITheme.PRIMARY, UITheme.PRIMARY_DARK);
        panel.setPreferredSize(new Dimension(340, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(60, 34, 34, 34));

        JLabel logo = new JLabel("\u271A");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 56));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("HealthFirst");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Pharmacy Inventory");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        subtitle.setForeground(new Color(196, 214, 240));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html><body style='width:230px'>"
                + "Stock control, point of sale and management reporting in one place."
                + "</body></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(176, 197, 228));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel version = new JLabel("Version 1.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(150, 173, 208));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(logo);
        panel.add(Box.createVerticalStrut(16));
        panel.add(title);
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(18));
        panel.add(tagline);
        panel.add(Box.createVerticalGlue());
        panel.add(version);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.CARD);
        outer.setBorder(new EmptyBorder(70, 55, 40, 55));

        JPanel form = new JPanel();
        form.setBackground(UITheme.CARD);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Sign in to your account");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Enter the credentials issued by your administrator.");
        hint.setFont(UITheme.FONT_BODY);
        hint.setForeground(UITheme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = UITheme.label("USERNAME");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        UITheme.styleField(usernameField);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel passLabel = UITheme.label("PASSWORD");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        UITheme.styleField(passwordField);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        messageLabel.setFont(UITheme.FONT_BODY);
        messageLabel.setForeground(UITheme.DANGER);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        messageLabel.setHorizontalAlignment(SwingConstants.LEFT);

        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        });

        JLabel demo = new JLabel("<html><body style='width:300px'>"
                + "<b>Demo accounts</b><br>Admin &nbsp;&nbsp;admin / admin123"
                + "<br>Cashier &nbsp;cashier / cash123</body></html>");
        demo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        demo.setForeground(UITheme.MUTED);
        demo.setAlignmentX(Component.LEFT_ALIGNMENT);
        demo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                new EmptyBorder(12, 0, 0, 0)));

        form.add(heading);
        form.add(Box.createVerticalStrut(6));
        form.add(hint);
        form.add(Box.createVerticalStrut(26));
        form.add(userLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(10));
        form.add(messageLabel);
        form.add(Box.createVerticalStrut(10));
        form.add(loginButton);
        form.add(Box.createVerticalGlue());
        form.add(demo);

        outer.add(form, BorderLayout.CENTER);
        return outer;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both a username and a password.");
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        loginButton.setEnabled(false);
        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                showError("Invalid username or password. Please try again.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
                return;
            }

            messageLabel.setText(" ");
            dispose();
            if (user.isAdmin()) {
                new AdminDashboard(user).setVisible(true);
            } else {
                new CashierDashboard(user).setVisible(true);
            }
        } catch (SQLException ex) {
            showError("Cannot reach the database.");
            JOptionPane.showMessageDialog(this,
                    "The system could not connect to MySQL.\n\n"
                            + "Check that:\n"
                            + "  1. The MySQL service is running.\n"
                            + "  2. The pims_db database has been created from database.sql.\n"
                            + "  3. db.properties has the correct username and password.\n\n"
                            + "Connection string: " + DBConnection.describe() + "\n"
                            + "Technical detail: " + ex.getMessage(),
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            loginButton.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void showError(String message) {
        messageLabel.setForeground(UITheme.DANGER);
        messageLabel.setText(message);
    }
}
