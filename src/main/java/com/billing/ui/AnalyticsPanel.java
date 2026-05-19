package com.billing.ui;

import com.billing.database.DatabaseConnection;
import com.billing.util.UIUtils;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * AnalyticsPanel - Displays a daily sales bar chart using JFreeChart.
 * Also shows top-level KPIs: total bills, total revenue, today's revenue.
 */
public class AnalyticsPanel extends JPanel {

    private JLabel lblTotalBills, lblTotalRevenue, lblTodayRevenue;
    private JPanel chartContainer;

    public AnalyticsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        initUI();
        refreshData();
    }

    private void initUI() {
        // ----- KPI bar -----
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiPanel.setPreferredSize(new Dimension(0, 90));

        lblTotalBills   = kpiCard("Total Bills",    "0",        new Color(41, 128, 185));
        lblTotalRevenue = kpiCard("Total Revenue",  "\u20B90.00", new Color(39, 174, 96));
        lblTodayRevenue = kpiCard("Today Revenue",  "\u20B90.00", new Color(211, 84, 0));

        kpiPanel.add(wrapKpi("Total Bills",    lblTotalBills,   new Color(41, 128, 185)));
        kpiPanel.add(wrapKpi("Total Revenue",  lblTotalRevenue, new Color(39, 174, 96)));
        kpiPanel.add(wrapKpi("Today Revenue",  lblTodayRevenue, new Color(211, 84, 0)));
        add(kpiPanel, BorderLayout.NORTH);

        // ----- Chart placeholder -----
        chartContainer = new JPanel(new BorderLayout());
        add(chartContainer, BorderLayout.CENTER);

        // ----- Refresh button -----
        JButton btnRefresh = new JButton("Refresh Data");
        UIUtils.styleButton(btnRefresh, new Color(41, 128, 185), Color.WHITE);
        btnRefresh.addActionListener(e -> refreshData());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnRefresh);
        add(south, BorderLayout.SOUTH);
    }

    private JLabel kpiCard(String title, String value, Color color) {
        JLabel lbl = new JLabel(value, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lbl.setForeground(color);
        return lbl;
    }

    private JPanel wrapKpi(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(new Color(100, 120, 140));

        card.add(lblTitle,    BorderLayout.NORTH);
        card.add(valueLabel,  BorderLayout.CENTER);
        return card;
    }

    /** Refreshes KPI numbers and chart from the database. */
    public void refreshData() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // KPI: total bills + revenue
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) AS cnt, COALESCE(SUM(grand_total),0) AS total FROM bills")) {
                if (rs.next()) {
                    lblTotalBills.setText(String.valueOf(rs.getInt("cnt")));
                    lblTotalRevenue.setText(String.format("\u20B9%.2f", rs.getDouble("total")));
                }
            }

            // KPI: today revenue
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(grand_total),0) AS today FROM bills WHERE DATE(date) = CURDATE()");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) lblTodayRevenue.setText(String.format("\u20B9%.2f", rs.getDouble("today")));
            }

            // Chart: last 14 days sales
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                    "SELECT DATE(date) AS day, SUM(grand_total) AS total " +
                    "FROM bills GROUP BY DATE(date) ORDER BY DATE(date) DESC LIMIT 14")) {
                while (rs.next()) {
                    dataset.addValue(rs.getDouble("total"), "Sales (₹)", rs.getString("day"));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            UIUtils.showError(this, "Analytics load error: " + ex.getMessage());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Daily Sales Report (Last 14 Days)",
                "Date", "Revenue (₹)",
                dataset,
                PlotOrientation.VERTICAL, true, true, false);

        chart.getPlot().setBackgroundPaint(Color.WHITE);

        chartContainer.removeAll();
        chartContainer.add(new ChartPanel(chart), BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }
}
