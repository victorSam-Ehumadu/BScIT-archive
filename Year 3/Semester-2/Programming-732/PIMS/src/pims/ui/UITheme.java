package pims.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * All colours, fonts and reusable widgets live here so every screen looks the
 * same. Changing one constant restyles the whole application.
 */
public final class UITheme {

    public static final Color PRIMARY = new Color(21, 62, 125);
    public static final Color PRIMARY_DARK = new Color(12, 38, 79);
    public static final Color ACCENT = new Color(0, 137, 123);
    public static final Color SUCCESS = new Color(34, 133, 71);
    public static final Color DANGER = new Color(190, 46, 46);
    public static final Color WARNING = new Color(201, 132, 20);
    public static final Color BG = new Color(241, 244, 249);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(219, 225, 233);
    public static final Color TEXT = new Color(28, 34, 43);
    public static final Color MUTED = new Color(110, 120, 133);
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color ROW_SELECT = new Color(213, 228, 248);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TABLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);
    public static final Font FONT_BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 26);

    private UITheme() {
    }

    /* ----------------------------------------------------------- buttons */

    /** A flat, rounded button that keeps its colour on every look and feel. */
    public static class FlatButton extends JButton {

        private final Color base;
        private Color current;

        public FlatButton(String text, Color base) {
            super(text);
            this.base = base;
            this.current = base;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(FONT_BUTTON);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        current = lighten(FlatButton.this.base);
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    current = FlatButton.this.base;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? current : new Color(178, 184, 192));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static Color lighten(Color c) {
        int r = Math.min(255, c.getRed() + 28);
        int g = Math.min(255, c.getGreen() + 28);
        int b = Math.min(255, c.getBlue() + 28);
        return new Color(r, g, b);
    }

    public static JButton primaryButton(String text) {
        return new FlatButton(text, PRIMARY);
    }

    public static JButton successButton(String text) {
        return new FlatButton(text, SUCCESS);
    }

    public static JButton dangerButton(String text) {
        return new FlatButton(text, DANGER);
    }

    public static JButton accentButton(String text) {
        return new FlatButton(text, ACCENT);
    }

    public static JButton neutralButton(String text) {
        return new FlatButton(text, new Color(96, 106, 120));
    }

    /* ------------------------------------------------------------ panels */

    /** Panel with a top to bottom gradient, used on the login screen. */
    public static class GradientPanel extends JPanel {

        private final Color top;
        private final Color bottom;

        public GradientPanel(Color top, Color bottom) {
            this.top = top;
            this.bottom = bottom;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(14, 14, 14, 14)));
        return panel;
    }

    public static Border sectionBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER), title,
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        FONT_SECTION, PRIMARY),
                new EmptyBorder(8, 10, 10, 10));
    }

    /** The dark banner across the top of every dashboard. */
    public static JPanel banner(String title, String subtitle, JComponent rightSide) {
        JPanel bar = new GradientPanel(PRIMARY, PRIMARY_DARK);
        bar.setLayout(new BorderLayout());
        bar.setBorder(new EmptyBorder(14, 22, 14, 22));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(FONT_SUBTITLE);
        subLabel.setForeground(new Color(206, 219, 240));

        text.add(titleLabel);
        text.add(subLabel);
        bar.add(text, BorderLayout.WEST);

        if (rightSide != null) {
            rightSide.setOpaque(false);
            bar.add(rightSide, BorderLayout.EAST);
        }
        return bar;
    }

    /* ------------------------------------------------------------ fields */

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(MUTED);
        return l;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    public static void styleField(JComponent field) {
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 9, 7, 9)));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 32));
    }

    /* ------------------------------------------------------------ tables */

    public static void styleTable(JTable table) {
        table.setRowHeight(29);
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT);
        table.setGridColor(new Color(232, 236, 242));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ROW_SELECT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Object.class, new ZebraRenderer());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, column);
                l.setOpaque(true);
                l.setBackground(PRIMARY);
                l.setForeground(Color.WHITE);
                l.setFont(FONT_LABEL);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                return l;
            }
        });
    }

    /** Alternating row colours, plus padding so cells are not cramped. */
    public static class ZebraRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            if (!selected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                c.setForeground(TEXT);
            }
            setBorder(new EmptyBorder(4, 10, 4, 10));
            return c;
        }
    }
}
