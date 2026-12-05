package pims.ui;

import pims.model.CartItem;
import pims.model.Sale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

/** Shows the customer bill for a completed sale, and can save or print it. */
public class BillDialog extends JDialog {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm:ss");
    private static final int WIDTH_CHARS = 46;

    private final Sale sale;
    private final JTextArea billArea = new JTextArea();

    public BillDialog(Frame owner, Sale sale) {
        super(owner, "Bill - Sale #" + sale.getSaleId(), true);
        this.sale = sale;

        setSize(480, 620);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        billArea.setFont(UITheme.FONT_MONO);
        billArea.setEditable(false);
        billArea.setText(buildBillText());
        billArea.setCaretPosition(0);
        billArea.setBorder(new EmptyBorder(14, 16, 14, 16));

        JScrollPane scroll = new JScrollPane(billArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG);
        wrapper.setBorder(new EmptyBorder(12, 12, 6, 12));
        wrapper.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setBackground(UITheme.BG);

        JButton save = UITheme.primaryButton("Save as Text File");
        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveBill();
            }
        });

        JButton print = UITheme.accentButton("Print");
        print.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                printBill();
            }
        });

        JButton close = UITheme.neutralButton("Close");
        close.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttons.add(save);
        buttons.add(print);
        buttons.add(close);

        add(UITheme.banner("Sale Completed", "Bill #" + sale.getSaleId()
                + " for " + String.format("R %.2f", sale.getTotalAmount()), null), BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(420, 480));
    }

    private String buildBillText() {
        StringBuilder sb = new StringBuilder();
        sb.append(centre("HEALTHFIRST PHARMACY")).append('\n');
        sb.append(centre("12 Clinic Road, Durban")).append('\n');
        sb.append(centre("Tel: 031 555 0142")).append('\n');
        sb.append(centre("VAT No: 4410288017")).append('\n');
        sb.append(line('=')).append('\n');
        sb.append(centre("TAX INVOICE")).append('\n');
        sb.append(line('=')).append('\n');
        sb.append(String.format("Bill No   : %d%n", sale.getSaleId()));
        sb.append(String.format("Date      : %s%n",
                sale.getSaleDate() == null ? "-" : sale.getSaleDate().format(STAMP)));
        sb.append(String.format("Served by : %s%n", sale.getCashierName()));
        sb.append(line('-')).append('\n');
        sb.append(String.format("%-20s %5s %8s %10s%n", "ITEM", "QTY", "PRICE", "AMOUNT"));
        sb.append(line('-')).append('\n');

        int units = 0;
        for (CartItem item : sale.getItems()) {
            units += item.getQuantity();
            sb.append(String.format("%-20s %5d %8.2f %10.2f%n",
                    shorten(item.getName(), 20),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal()));
        }

        BigDecimal total = sale.getTotalAmount();
        BigDecimal vat = total.multiply(new BigDecimal("0.15"))
                .divide(new BigDecimal("1.15"), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal excl = total.subtract(vat);

        sb.append(line('-')).append('\n');
        sb.append(String.format("%-26s %18d%n", "Total items", units));
        sb.append(String.format("%-26s %18.2f%n", "Subtotal (excl. VAT)", excl));
        sb.append(String.format("%-26s %18.2f%n", "VAT @ 15%", vat));
        sb.append(line('=')).append('\n');
        sb.append(String.format("%-26s %18.2f%n", "TOTAL DUE (ZAR)", total));
        sb.append(line('=')).append('\n');
        sb.append('\n');
        sb.append(centre("Thank you for your visit")).append('\n');
        sb.append(centre("Goods are not returnable")).append('\n');
        sb.append(centre("without this invoice")).append('\n');
        return sb.toString();
    }

    private String shorten(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max - 1) + ".";
    }

    private String centre(String text) {
        int padding = Math.max(0, (WIDTH_CHARS - text.length()) / 2);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < padding; i++) {
            sb.append(' ');
        }
        return sb.append(text).toString();
    }

    private String line(char c) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < WIDTH_CHARS; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private void saveBill() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Bill");
        chooser.setSelectedFile(new File("bill_" + sale.getSaleId() + ".txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Text file (*.txt)", "txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getAbsolutePath() + ".txt");
        }
        try (PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8.name())) {
            writer.print(billArea.getText());
            JOptionPane.showMessageDialog(this, "Bill saved to:\n" + file.getAbsolutePath(),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The bill could not be saved.\n" + ex.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printBill() {
        try {
            boolean printed = billArea.print();
            if (!printed) {
                JOptionPane.showMessageDialog(this, "Printing was cancelled.",
                        "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Printing failed.\n" + ex.getMessage(),
                    "Print error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
