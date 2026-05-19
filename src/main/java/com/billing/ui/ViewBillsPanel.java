package com.billing.ui;

import com.billing.database.DatabaseConnection;
import com.billing.util.UIUtils;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * ViewBillsPanel - Shows all saved bills in a JTable with search/filter support.
 */
public class ViewBillsPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable billsTable;
    private JTextField txtSearch;

    public ViewBillsPanel() {
        initUI();
        loadData("");
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // ----- Search bar -----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        TitledBorder tb = BorderFactory.createTitledBorder("Search & Filter");
        tb.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
        searchPanel.setBorder(tb);

        searchPanel.add(new JLabel("Receipt No / Customer Name:"));
        txtSearch = new JTextField(22);
        searchPanel.add(txtSearch);

        JButton btnSearch  = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");
        UIUtils.styleButton(btnSearch,  new Color(41, 128, 185), Color.WHITE);
        UIUtils.styleButton(btnRefresh, new Color(127, 140, 141), Color.WHITE);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.NORTH);

        // ----- Table -----
        tableModel = new DefaultTableModel(
                new String[]{"Bill ID", "Receipt No", "Customer", "Mobile", "Date", "Subtotal", "Tax", "Discount", "Grand Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        billsTable = new JTable(tableModel);
        billsTable.setRowHeight(26);
        billsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        billsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        billsTable.setSelectionBackground(new Color(41, 128, 185, 60));

        // Auto-resize columns
        billsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        add(new JScrollPane(billsTable), BorderLayout.CENTER);

        // ----- Event bindings -----
        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadData(""); });
        txtSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
    }

    /** Queries MySQL and populates the table.  Optionally filtered by receipt_no or customer name. */
    public void loadData(String filter) {
        tableModel.setRowCount(0);
        String sql = "SELECT b.id, b.receipt_no, c.name, c.mobile, b.date, " +
                     "b.subtotal, b.tax_amount, b.discount_amount, b.grand_total " +
                     "FROM bills b JOIN customers c ON b.customer_id = c.id";
        if (!filter.isEmpty()) {
            sql += " WHERE b.receipt_no LIKE ? OR c.name LIKE ?";
        }
        sql += " ORDER BY b.date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (!filter.isEmpty()) {
                ps.setString(1, "%" + filter + "%");
                ps.setString(2, "%" + filter + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("receipt_no"),
                        rs.getString("name"),
                        rs.getString("mobile"),
                        rs.getTimestamp("date").toString().substring(0, 16),
                        String.format("\u20B9%.2f", rs.getDouble("subtotal")),
                        String.format("\u20B9%.2f", rs.getDouble("tax_amount")),
                        String.format("\u20B9%.2f", rs.getDouble("discount_amount")),
                        String.format("\u20B9%.2f", rs.getDouble("grand_total"))
                    });
                }
            }

            // Show row count in border title
            TitledBorder tb2 = BorderFactory.createTitledBorder("Bills History  (" + tableModel.getRowCount() + " records)");
            tb2.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
            ((JScrollPane) getComponent(1)).setBorder(tb2);

        } catch (Exception ex) {
            ex.printStackTrace();
            UIUtils.showError(this, "Failed to load bills: " + ex.getMessage());
        }
    }
}
