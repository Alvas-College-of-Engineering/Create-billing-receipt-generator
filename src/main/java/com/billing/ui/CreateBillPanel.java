package com.billing.ui;

import com.billing.database.DatabaseConnection;
import com.billing.model.Bill;
import com.billing.model.BillItem;
import com.billing.model.Customer;
import com.billing.service.PDFGenerator;
import com.billing.util.ClickLabel;
import com.billing.util.UIUtils;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

/**
 * CreateBillPanel - Complete billing UI with ClickLabel buttons (FlatLaf-safe),
 * larger fields, clear labels, and user-friendly layout.
 */
public class CreateBillPanel extends JPanel {

    // ── Receipt / Customer ──────────────────────────────────────────────────────
    private JLabel     lblReceiptNo;
    private JTextField txtCustName, txtCustMobile, txtCustEmail;

    // ── Item entry ─────────────────────────────────────────────────────────────
    private JTextField txtItemName, txtQty, txtPrice, txtTax, txtDiscount;

    // ── Table ──────────────────────────────────────────────────────────────────
    private JTable            itemTable;
    private DefaultTableModel tableModel;

    // ── Summary totals ─────────────────────────────────────────────────────────
    private JLabel lblSubtotal, lblTaxAmt, lblDiscAmt, lblGrandTotal;

    // ── State ──────────────────────────────────────────────────────────────────
    private Bill currentBill;

    public CreateBillPanel() {
        resetBill();
        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);
        add(buildUI(), BorderLayout.CENTER);
    }

    private void resetBill() {
        currentBill = new Bill();
        currentBill.setReceiptNo("REC-" + (System.currentTimeMillis() % 10_000_000L));
    }

    // ═══════════════════════════ UI CONSTRUCTION ════════════════════════════════

    private JPanel buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(245, 247, 250));

        root.add(buildCustomerSection(), BorderLayout.NORTH);
        root.add(buildItemSection(),     BorderLayout.CENTER);
        root.add(buildSummarySection(),  BorderLayout.SOUTH);
        return root;
    }

    // ── Section 1: Customer Details ─────────────────────────────────────────────
    private JPanel buildCustomerSection() {
        JPanel card = card("📋  Customer Details");
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Receipt badge
        lblReceiptNo = new JLabel("  Receipt #:  " + currentBill.getReceiptNo());
        lblReceiptNo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblReceiptNo.setForeground(Color.WHITE);
        lblReceiptNo.setOpaque(true);
        lblReceiptNo.setBackground(new Color(41, 128, 185));
        lblReceiptNo.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblReceiptNo.setAlignmentX(0f);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        badgeRow.setOpaque(false);
        badgeRow.add(lblReceiptNo);

        // Fields grid
        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));
        grid.add(field("Customer Name *",   txtCustName   = bigTF()));
        grid.add(field("Mobile (10 digits) *", txtCustMobile = bigTF()));
        grid.add(field("Email",              txtCustEmail  = bigTF()));

        card.add(badgeRow);
        card.add(grid);
        return card;
    }

    // ── Section 2: Add Items ───────────────────────────────────────────────────
    private JPanel buildItemSection() {
        JPanel outer = new JPanel(new BorderLayout(0, 0));
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        // Entry bar
        JPanel entryCard = card("➕  Add Item / Service");
        entryCard.setLayout(new BoxLayout(entryCard, BoxLayout.Y_AXIS));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        row1.setOpaque(false);

        row1.add(field("Item Name", txtItemName = bigTF(20)));
        row1.add(field("Qty",       txtQty      = smallTF("1")));
        row1.add(field("Price (₹)", txtPrice    = smallTF("0.00")));
        row1.add(field("GST Tax %", txtTax      = smallTF("18.0")));
        row1.add(field("Discount %", txtDiscount = smallTF("0.0")));

        // ── ClickLabel buttons — GUARANTEED to show text ──
        ClickLabel btnAdd = new ClickLabel("  ✚  Add Item  ", new Color(39, 174, 96))
                .onClick(this::addItem);

        ClickLabel btnRemove = new ClickLabel("  ✖  Remove Selected  ", new Color(192, 57, 43))
                .onClick(this::removeSelected);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        btnRow.setOpaque(false);
        btnRow.add(btnAdd);
        btnRow.add(btnRemove);

        entryCard.add(row1);
        entryCard.add(btnRow);

        // ── Items table ──
        tableModel = new DefaultTableModel(
            new String[]{"#", "Item Name", "Qty", "Price (₹)", "Tax %", "Disc %", "Total (₹)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        itemTable = new JTable(tableModel);
        itemTable.setRowHeight(32);
        itemTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemTable.setShowHorizontalLines(true);
        itemTable.setGridColor(new Color(220, 227, 235));
        itemTable.setSelectionBackground(new Color(41, 128, 185, 90));
        itemTable.setSelectionForeground(Color.BLACK);

        // Header styling
        itemTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        itemTable.getTableHeader().setBackground(new Color(41, 128, 185));
        itemTable.getTableHeader().setForeground(Color.WHITE);
        itemTable.getTableHeader().setPreferredSize(new Dimension(0, 36));
        itemTable.getTableHeader().setReorderingAllowed(false);

        // Center-align numeric columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i : new int[]{0, 2, 3, 4, 5, 6})
            itemTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);

        int[] widths = {35, 220, 55, 90, 65, 65, 95};
        for (int i = 0; i < widths.length; i++)
            itemTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(itemTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 218, 226)));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setOpaque(false);
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 14, 0, 14));
        tableCard.add(entryCard,  BorderLayout.NORTH);
        tableCard.add(scroll,     BorderLayout.CENTER);

        return tableCard;
    }

    // ── Section 3: Summary + Action Buttons ────────────────────────────────────
    private JPanel buildSummarySection() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));

        // Totals card
        JPanel totals = card("💰  Bill Summary");
        totals.setLayout(new GridLayout(4, 2, 8, 8));
        totals.setPreferredSize(new Dimension(350, 118));

        lblSubtotal   = totalLabel("₹ 0.00");
        lblTaxAmt     = totalLabel("₹ 0.00");
        lblDiscAmt    = totalLabel("₹ 0.00");
        lblGrandTotal = totalLabel("₹ 0.00");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblGrandTotal.setForeground(new Color(39, 174, 96));

        totals.add(sectionLabel("Subtotal:"));    totals.add(lblSubtotal);
        totals.add(sectionLabel("GST Tax:"));     totals.add(lblTaxAmt);
        totals.add(sectionLabel("Discount:"));    totals.add(lblDiscAmt);
        totals.add(sectionLabel("Grand Total:")); totals.add(lblGrandTotal);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        actions.setOpaque(false);

        ClickLabel btnClear = new ClickLabel("  🗑  Clear Form  ", new Color(149, 165, 166))
                .onClick(this::clearForm);
        ClickLabel btnSave  = new ClickLabel("  💾  Save & Generate PDF  ", new Color(41, 128, 185))
                .onClick(this::saveBill);

        actions.add(btnClear);
        actions.add(btnSave);

        panel.add(totals,  BorderLayout.WEST);
        panel.add(actions, BorderLayout.CENTER);
        return panel;
    }

    // ═══════════════════════════ HELPER BUILDERS ════════════════════════════════

    /** Creates a white rounded card panel with a section title strip */
    private JPanel card(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(6, 14, 6, 14),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(213, 219, 229), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
            )
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(new Color(52, 73, 94));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        card.add(titleLabel);
        return card;
    }

    /** Label-over-field pair wrapped in a JPanel */
    private JPanel field(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(new Color(100, 110, 130));
        p.add(lbl,   BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private JTextField bigTF() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(170, 36));
        return f;
    }

    private JTextField bigTF(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(cols * 9, 36));
        return f;
    }

    private JTextField smallTF(String defVal) {
        JTextField f = new JTextField(defVal, 6);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(80, 36));
        return f;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(80, 90, 110));
        return l;
    }

    private JLabel totalLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI Mono", Font.PLAIN, 13));
        return l;
    }

    // ═══════════════════════════ BUSINESS LOGIC ═════════════════════════════════

    private void addItem() {
        try {
            String name = txtItemName.getText().trim();
            if (name.isEmpty()) { UIUtils.showError(this, "Item name is required."); return; }

            int    qty   = Integer.parseInt(txtQty.getText().trim());
            double price = Double.parseDouble(txtPrice.getText().trim());
            double tax   = Double.parseDouble(txtTax.getText().trim());
            double disc  = Double.parseDouble(txtDiscount.getText().trim());

            if (qty <= 0)            { UIUtils.showError(this, "Quantity must be greater than 0."); return; }
            if (price < 0)           { UIUtils.showError(this, "Price cannot be negative."); return; }
            if (tax  < 0 || tax  > 100) { UIUtils.showError(this, "Tax must be between 0 and 100."); return; }
            if (disc < 0 || disc > 100) { UIUtils.showError(this, "Discount must be between 0 and 100."); return; }

            BillItem item = new BillItem(name, qty, price, tax, disc);
            currentBill.addItem(item);

            tableModel.addRow(new Object[]{
                tableModel.getRowCount() + 1,
                item.getProductName(),
                item.getQuantity(),
                String.format("%.2f", item.getPrice()),
                String.format("%.1f%%", item.getTaxPercent()),
                String.format("%.1f%%", item.getDiscountPercent()),
                String.format("%.2f", item.getTotal())
            });

            refreshTotals();
            clearItemFields();
            txtItemName.requestFocus();

        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Enter valid numbers for Qty, Price, Tax %, and Discount %.");
        }
    }

    private void removeSelected() {
        int row = itemTable.getSelectedRow();
        if (row < 0) { UIUtils.showError(this, "Click on a row in the table first, then click Remove."); return; }
        currentBill.getItems().remove(row);
        currentBill.calculateTotals();
        tableModel.removeRow(row);
        for (int i = 0; i < tableModel.getRowCount(); i++) tableModel.setValueAt(i + 1, i, 0);
        refreshTotals();
    }

    private void refreshTotals() {
        lblSubtotal.setText(  String.format("\u20B9 %.2f", currentBill.getSubtotal()));
        lblTaxAmt.setText(    String.format("\u20B9 %.2f", currentBill.getTaxAmount()));
        lblDiscAmt.setText(   String.format("\u20B9 %.2f", currentBill.getDiscountAmount()));
        lblGrandTotal.setText(String.format("\u20B9 %.2f", currentBill.getGrandTotal()));
    }

    private void saveBill() {
        if (currentBill.getItems().isEmpty()) {
            UIUtils.showError(this, "Please add at least one item before saving."); return;
        }
        String name   = txtCustName.getText().trim();
        String mobile = txtCustMobile.getText().trim();
        String email  = txtCustEmail.getText().trim();

        if (name.isEmpty())             { UIUtils.showError(this, "Customer name is required."); return; }
        if (mobile.isEmpty())           { UIUtils.showError(this, "Mobile number is required."); return; }
        if (!mobile.matches("\\d{10}")) { UIUtils.showError(this, "Mobile must be exactly 10 digits.\nExample: 9876543210"); return; }

        currentBill.setCustomer(new Customer(0, name, mobile, email));

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            int custId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO customers (name,mobile,email) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name); ps.setString(2, mobile); ps.setString(3, email);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next(); custId = rs.getInt(1);
                }
            }
            int billId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO bills (receipt_no,customer_id,subtotal,tax_amount,discount_amount,grand_total) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, currentBill.getReceiptNo()); ps.setInt(2, custId);
                ps.setDouble(3, currentBill.getSubtotal());  ps.setDouble(4, currentBill.getTaxAmount());
                ps.setDouble(5, currentBill.getDiscountAmount()); ps.setDouble(6, currentBill.getGrandTotal());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next(); billId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO bill_items (bill_id,product_name,quantity,price,tax_percent,discount_percent,total) VALUES (?,?,?,?,?,?,?)")) {
                for (BillItem item : currentBill.getItems()) {
                    ps.setInt(1, billId);    ps.setString(2, item.getProductName());
                    ps.setInt(3, item.getQuantity()); ps.setDouble(4, item.getPrice());
                    ps.setDouble(5, item.getTaxPercent()); ps.setDouble(6, item.getDiscountPercent());
                    ps.setDouble(7, item.getTotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();

            String pdf = System.getProperty("user.home") + "\\Desktop\\Receipt_" + currentBill.getReceiptNo() + ".pdf";
            PDFGenerator.generateReceipt(currentBill, pdf);
            UIUtils.showInfo(this, "✅ Bill saved successfully!\n\nPDF receipt saved to your Desktop:\n" + pdf);
            clearForm();

        } catch (Exception ex) {
            ex.printStackTrace();
            UIUtils.showError(this, "Failed to save bill:\n" + ex.getMessage());
        }
    }

    private void clearForm() {
        txtCustName.setText(""); txtCustMobile.setText(""); txtCustEmail.setText("");
        tableModel.setRowCount(0);
        resetBill();
        lblReceiptNo.setText("  Receipt #:  " + currentBill.getReceiptNo());
        refreshTotals();
    }

    private void clearItemFields() {
        txtItemName.setText(""); txtQty.setText("1");
        txtPrice.setText("0.00"); txtTax.setText("18.0"); txtDiscount.setText("0.0");
    }
}
