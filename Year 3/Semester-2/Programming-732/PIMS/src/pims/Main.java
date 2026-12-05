package pims;

import pims.ui.LoginFrame;
import pims.ui.UITheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Pharmacy Inventory Management System (PIMS)
 * HealthFirst Pharmacy - PROGRAMMING 732 Assignment
 *
 * Entry point. Sets the look and feel, then opens the login screen.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("OptionPane.messageFont", UITheme.FONT_BODY);
            UIManager.put("OptionPane.buttonFont", UITheme.FONT_BODY);
            UIManager.put("TabbedPane.font", UITheme.FONT_LABEL);
            UIManager.put("ToolTip.font", UITheme.FONT_BODY);
        } catch (Exception ex) {
            System.err.println("Falling back to the default look and feel: " + ex.getMessage());
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
