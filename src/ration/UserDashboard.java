package ration;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class UserDashboard extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;

    public UserDashboard(String username) {
        setTitle("User Portal — " + username);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        initUI(username);
        loadAllCards();
        setVisible(true);
    }

    private void initUI(String username) {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(LoginFrame.SUCCESS);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel title = new JLabel("🌾  Ration Distribution — Beneficiary Portal");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);

        JPanel rightH = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        rightH.setOpaque(false);
        JLabel userLbl = new JLabel("👤 " + username + "  |  VIEW ONLY");
        userLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userLbl.setForeground(new Color(0xD5F5E3));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        logoutBtn.setBackground(LoginFrame.ERROR);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorder(new EmptyBorder(5, 12, 5, 12));
        logoutBtn.setOpaque(true);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(); });

        rightH.add(userLbl); rightH.add(logoutBtn);
        header.add(title, BorderLayout.WEST);
        header.add(rightH, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(LoginFrame.LIGHT_BG);

        // Tab 1: Ration Cards
        tableModel = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        JScrollPane sp1 = new JScrollPane(table);
        sp1.setBorder(BorderFactory.createEmptyBorder());

        // Tab 2: Distributions
        DefaultTableModel distModel = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable distTable = new JTable(distModel);
        styleTable(distTable);
        JScrollPane sp2 = new JScrollPane(distTable);
        sp2.setBorder(BorderFactory.createEmptyBorder());

        tabs.addTab("📋 Ration Cards", sp1);
        tabs.addTab("📦 Distributions", sp2);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) loadAllCards();
            else loadAllDistributions(distModel, distTable);
        });

        // Info banner
        JLabel info = new JLabel(
                "  ℹ️  You are in READ-ONLY mode. Contact your administrator to make changes.",
                SwingConstants.LEFT);
        info.setFont(new Font("SansSerif", Font.ITALIC, 12));
        info.setForeground(new Color(0x7D6608));
        info.setOpaque(true);
        info.setBackground(new Color(0xFEF9E7));
        info.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(0xF9CA24)),
                new EmptyBorder(6, 12, 6, 12)
        ));

        add(header, BorderLayout.NORTH);
        add(info, BorderLayout.CENTER);
        add(tabs, BorderLayout.SOUTH);

        // Fix layout so tabs take most of the space
        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(info, BorderLayout.CENTER);

        JPanel main = new JPanel(new BorderLayout());
        main.add(info, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);
    }

    private void loadAllCards() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        for (String col : new String[]{"Card ID","Holder Name","Address","Family Members","Card Type","Quota (kg)","Status"})
            tableModel.addColumn(col);

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ration_cards WHERE is_active=1 ORDER BY card_id")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("card_id"),
                        rs.getString("holder_name"),
                        rs.getString("address"),
                        rs.getInt("family_members"),
                        rs.getString("card_type"),
                        rs.getDouble("monthly_quota_kg"),
                        "✅ Active"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
        colorRows(table);
    }

    private void loadAllDistributions(DefaultTableModel model, JTable t) {
        model.setRowCount(0); model.setColumnCount(0);
        for (String col : new String[]{"Dist ID","Card ID","Holder","Date","Rice (kg)","Wheat (kg)","Sugar (kg)","Oil (L)","Collected"})
            model.addColumn(col);

        String sql = "SELECT d.*, r.holder_name FROM distributions d " +
                "JOIN ration_cards r ON d.card_id=r.card_id ORDER BY d.dist_date DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("dist_id"),
                        rs.getInt("card_id"),
                        rs.getString("holder_name"),
                        rs.getDate("dist_date"),
                        rs.getDouble("rice_kg"),
                        rs.getDouble("wheat_kg"),
                        rs.getDouble("sugar_kg"),
                        rs.getDouble("oil_litres"),
                        rs.getBoolean("collected") ? "✅ Yes" : "⏳ Pending"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
        colorRows(t);
    }

    private void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setGridColor(new Color(0xE8EAED));
        t.setSelectionBackground(new Color(0xD5F5E3));
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("SansSerif", Font.BOLD, 13));
        h.setBackground(LoginFrame.SUCCESS);
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 34));
        h.setReorderingAllowed(false);
    }

    private void colorRows(JTable t) {
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                                                           boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setBackground(sel ? new Color(0xD5F5E3) : (row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA)));
                return this;
            }
        });
    }
}