package pims.ui.panels;

import pims.dao.ReportDAO;
import pims.dao.ReportResult;
import pims.ui.UIDates;
import pims.ui.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;

/** The four management reports: Sales, Item-Wise, Low Stock and Expiry. */
public class ReportsPanel extends JPanel {

    private static final String SALES = "Sales Report (by transaction)";
    private static final String ITEM_WISE = "Item-Wise Sales Report";
    private static final String LOW_STOCK = "Low Stock Report";
    private static final String EXPIRY = "Expiry Report";

    private final ReportDAO reportDAO = new ReportDAO();

    private final JComboBox<String> reportBox =
            new JComboBox<>(new String[]{SALES, ITEM_WISE, LOW_STOCK, EXPIRY});
    private final JSpinner fromSpinner = UIDates.dateSpinner(LocalDate.now().minusDays(30));
    private final JSpinner toSpinner = UIDates.dateSpinner(LocalDate.now());
    private final JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 365, 1));
    private final JLabel fromLabel = UITheme.label("FROM");
    private final JLabel toLabel = UITheme.label("TO");
    private final JLabel daysLabel = UITheme.label("EXPIRING WITHIN (DAYS)");

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel summaryLabel = new JLabel("Choose a report and click Generate.");
    private final JLabel titleLabel = new JLabel("No report generated yet");

    public ReportsPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(buildControls(), BorderLayout.NORTH);
        add(buildResultArea(), BorderLayout.CENTER);

        reportBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleControls();
            }
        });
        toggleControls();
    }

    private JPanel buildControls() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Report Options"));

        UITheme.styleField(reportBox);
        reportBox.setPreferredSize(new Dimension(230, 32));
        UITheme.styleField(daysSpinner);
        daysSpinner.setPreferredSize(new Dimension(70, 32));
        fromSpinner.setPreferredSize(new Dimension(120, 32));
        toSpinner.setPreferredSize(new Dimension(120, 32));

        JButton generate = UITheme.primaryButton("Generate");
        generate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generate();
            }
        });

        JButton export = UITheme.accentButton("Export to CSV");
        export.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportCsv();
            }
        });

        panel.add(UITheme.label("REPORT"));
        panel.add(reportBox);
        panel.add(fromLabel);
        panel.add(fromSpinner);
        panel.add(toLabel);
        panel.add(toSpinner);
        panel.add(daysLabel);
        panel.add(daysSpinner);
        panel.add(generate);
        panel.add(export);
        return panel;
    }

    private JPanel buildResultArea() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.sectionBorder("Results"));

        titleLabel.setFont(UITheme.FONT_SECTION);
        titleLabel.setForeground(UITheme.PRIMARY);
        titleLabel.setBorder(new EmptyBorder(0, 2, 4, 2));

        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        summaryLabel.setFont(UITheme.FONT_LABEL);
        summaryLabel.setForeground(UITheme.TEXT);
        summaryLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, UITheme.PRIMARY),
                new EmptyBorder(8, 2, 2, 2)));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(summaryLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void toggleControls() {
        String selected = (String) reportBox.getSelectedItem();
        boolean dateRange = SALES.equals(selected) || ITEM_WISE.equals(selected);
        boolean expiry = EXPIRY.equals(selected);

        fromLabel.setVisible(dateRange);
        fromSpinner.setVisible(dateRange);
        toLabel.setVisible(dateRange);
        toSpinner.setVisible(dateRange);
        daysLabel.setVisible(expiry);
        daysSpinner.setVisible(expiry);
        revalidate();
        repaint();
    }

    private void generate() {
        String selected = (String) reportBox.getSelectedItem();
        try {
            ReportResult result;
            if (SALES.equals(selected)) {
                LocalDate from = UIDates.getDate(fromSpinner);
                LocalDate to = UIDates.getDate(toSpinner);
                if (from.isAfter(to)) {
                    JOptionPane.showMessageDialog(this, "The From date must come before the To date.",
                            "Check the dates", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                result = reportDAO.salesReport(from, to);
            } else if (ITEM_WISE.equals(selected)) {
                LocalDate from = UIDates.getDate(fromSpinner);
                LocalDate to = UIDates.getDate(toSpinner);
                if (from.isAfter(to)) {
                    JOptionPane.showMessageDialog(this, "The From date must come before the To date.",
                            "Check the dates", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                result = reportDAO.itemWiseReport(from, to);
            } else if (LOW_STOCK.equals(selected)) {
                result = reportDAO.lowStockReport();
            } else {
                result = reportDAO.expiryReport((Integer) daysSpinner.getValue());
            }

            model.setDataVector(toVector(result), toVector(result.getColumns()));
            UITheme.styleTable(table);
            titleLabel.setText(selected + "   -   generated " + LocalDate.now());
            summaryLabel.setText(result.getSummary());

            if (result.size() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No records matched this report.\n"
                                + "For sales reports, widen the date range or process a sale first.",
                        "No data", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "The report could not be generated.\n\nDetail: "
                    + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private java.util.Vector<java.util.Vector<Object>> toVector(ReportResult result) {
        java.util.Vector<java.util.Vector<Object>> rows = new java.util.Vector<>();
        for (Object[] row : result.getRows()) {
            java.util.Vector<Object> cells = new java.util.Vector<>();
            for (Object value : row) {
                cells.add(value);
            }
            rows.add(cells);
        }
        return rows;
    }

    private java.util.Vector<Object> toVector(String[] columns) {
        java.util.Vector<Object> vector = new java.util.Vector<>();
        for (String column : columns) {
            vector.add(column);
        }
        return vector;
    }

    private void exportCsv() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Generate a report before exporting.",
                    "Nothing to export", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report");
        chooser.setSelectedFile(new File("report_" + LocalDate.now() + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV file (*.csv)", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            StringBuilder header = new StringBuilder();
            for (int c = 0; c < model.getColumnCount(); c++) {
                if (c > 0) {
                    header.append(',');
                }
                header.append(escape(model.getColumnName(c)));
            }
            writer.println(header);

            for (int r = 0; r < model.getRowCount(); r++) {
                StringBuilder line = new StringBuilder();
                for (int c = 0; c < model.getColumnCount(); c++) {
                    if (c > 0) {
                        line.append(',');
                    }
                    Object value = model.getValueAt(r, c);
                    line.append(escape(value == null ? "" : value.toString()));
                }
                writer.println(line);
            }
            JOptionPane.showMessageDialog(this, "Report exported to:\n" + file.getAbsolutePath(),
                    "Export complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The report could not be exported.\n" + ex.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escape(String value) {
        String cleaned = value.replace("\"", "\"\"");
        return "\"" + cleaned + "\"";
    }
}
