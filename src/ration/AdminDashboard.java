package ration;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    // 🎨 COLORS
    Color PRIMARY = new Color(30, 136, 229);
    Color SIDEBAR = new Color(33, 47, 61);
    Color BG = new Color(245, 247, 250);
    Color WHITE = Color.WHITE;

    public AdminDashboard(String admin) {
        setTitle("Admin Dashboard - " + admin);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        initUI();
        loadCards();

        setVisible(true);
    }

    private void initUI() {

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setPreferredSize(new Dimension(0, 60));

        JLabel title = new JLabel("🌾 Smart Ration System", JLabel.CENTER);
        title.setForeground(WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JButton logout = new JButton("Logout");
        logout.setBackground(new Color(231, 76, 60));
        logout.setForeground(WHITE);
        logout.setFocusPainted(false);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        header.add(title, BorderLayout.CENTER);
        header.add(logout, BorderLayout.EAST);

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(200, 0));

        String[] menu = {
                "📋 Cards", "📦 Distributions", "➕ Add Card",
                "✏ Update", "🗑 Delete", "📤 Add Dist",
                "✔ Mark", "👤 Add User"
        };

        for (String m : menu) {
            JButton btn = new JButton(m);
            btn.setMaximumSize(new Dimension(200, 45));
            btn.setBackground(SIDEBAR);
            btn.setForeground(WHITE);
            btn.setBorder(new EmptyBorder(10, 20, 10, 10));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setFocusPainted(false);

            btn.addActionListener(e -> handleMenu(m));

            sidebar.add(btn);
        }

        // ===== TABLE =====
        model = new DefaultTableModel();
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader th = table.getTableHeader();
        th.setBackground(PRIMARY);
        th.setForeground(WHITE);
        th.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(10,10,10,10));

        // ===== MAIN =====
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        main.add(scroll, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);
    }

    // ===== MENU =====
    private void handleMenu(String m) {
        if (m.contains("Cards")) loadCards();
        else if (m.contains("Distributions")) loadDist();
        else if (m.contains("Add Card")) addCard();
        else if (m.contains("Update")) updateCard();
        else if (m.contains("Delete")) deleteCard();
        else if (m.contains("Add Dist")) addDist();
        else if (m.contains("Mark")) markCollected();
        else if (m.contains("User")) createUser();
    }

    // ===== LOAD =====
    private void loadCards() {
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{
                "ID","Name","Address","Members","Type","Quota"
        });

        try (Connection c = DBConnection.getConnection();
             ResultSet r = c.createStatement().executeQuery("SELECT * FROM ration_cards")) {

            while (r.next()) {
                model.addRow(new Object[]{
                        r.getInt("card_id"),
                        r.getString("holder_name"),
                        r.getString("address"),
                        r.getInt("family_members"),
                        r.getString("card_type"),
                        r.getDouble("monthly_quota_kg")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadDist() {
        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{
                "ID","Card ID","Date","Rice","Wheat","Sugar","Oil","Collected"
        });

        try (Connection c = DBConnection.getConnection();
             ResultSet r = c.createStatement().executeQuery("SELECT * FROM distributions")) {

            while (r.next()) {
                model.addRow(new Object[]{
                        r.getInt("dist_id"),
                        r.getInt("card_id"),
                        r.getDate("dist_date"),
                        r.getDouble("rice_kg"),
                        r.getDouble("wheat_kg"),
                        r.getDouble("sugar_kg"),
                        r.getDouble("oil_litres"),
                        r.getBoolean("collected")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ===== CRUD =====
    private void addCard() {
        JTextField n=new JTextField(),a=new JTextField(),m=new JTextField(),t=new JTextField(),q=new JTextField();

        JPanel p=new JPanel(new GridLayout(5,2));
        p.add(new JLabel("Name"));p.add(n);
        p.add(new JLabel("Address"));p.add(a);
        p.add(new JLabel("Members"));p.add(m);
        p.add(new JLabel("Type"));p.add(t);
        p.add(new JLabel("Quota"));p.add(q);

        if(JOptionPane.showConfirmDialog(this,p,"Add Card",0)==0){
            try(Connection c=DBConnection.getConnection();
                PreparedStatement ps=c.prepareStatement(
                        "INSERT INTO ration_cards(holder_name,address,family_members,card_type,monthly_quota_kg) VALUES(?,?,?,?,?)")){

                ps.setString(1,n.getText());
                ps.setString(2,a.getText());
                ps.setInt(3,Integer.parseInt(m.getText()));
                ps.setString(4,t.getText());
                ps.setDouble(5,Double.parseDouble(q.getText()));
                ps.executeUpdate();

                loadCards();
            }catch(Exception e){ JOptionPane.showMessageDialog(this,e.getMessage()); }
        }
    }

    private void updateCard() {
        int r = table.getSelectedRow();
        if (r == -1) return;

        int id = (int) model.getValueAt(r, 0);

        JTextField n=new JTextField(model.getValueAt(r,1).toString());
        JTextField a=new JTextField(model.getValueAt(r,2).toString());
        JTextField m=new JTextField(model.getValueAt(r,3).toString());
        JTextField t=new JTextField(model.getValueAt(r,4).toString());
        JTextField q=new JTextField(model.getValueAt(r,5).toString());

        JPanel p=new JPanel(new GridLayout(5,2));
        p.add(new JLabel("Name"));p.add(n);
        p.add(new JLabel("Address"));p.add(a);
        p.add(new JLabel("Members"));p.add(m);
        p.add(new JLabel("Type"));p.add(t);
        p.add(new JLabel("Quota"));p.add(q);

        if(JOptionPane.showConfirmDialog(this,p,"Update",0)==0){
            try(Connection c=DBConnection.getConnection();
                PreparedStatement ps=c.prepareStatement(
                        "UPDATE ration_cards SET holder_name=?,address=?,family_members=?,card_type=?,monthly_quota_kg=? WHERE card_id=?")){

                ps.setString(1,n.getText());
                ps.setString(2,a.getText());
                ps.setInt(3,Integer.parseInt(m.getText()));
                ps.setString(4,t.getText());
                ps.setDouble(5,Double.parseDouble(q.getText()));
                ps.setInt(6,id);

                ps.executeUpdate();
                loadCards();
            }catch(Exception e){ JOptionPane.showMessageDialog(this,e.getMessage()); }
        }
    }

    private void deleteCard() {
        int r = table.getSelectedRow();
        if (r == -1) return;

        int id = (int) model.getValueAt(r, 0);

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM ration_cards WHERE card_id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

            loadCards();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addDist() {
        JTextField id=new JTextField(),d=new JTextField("2026-04-14"),
                r=new JTextField(),w=new JTextField(),s=new JTextField(),o=new JTextField();

        JPanel p=new JPanel(new GridLayout(6,2));
        p.add(new JLabel("Card ID"));p.add(id);
        p.add(new JLabel("Date"));p.add(d);
        p.add(new JLabel("Rice"));p.add(r);
        p.add(new JLabel("Wheat"));p.add(w);
        p.add(new JLabel("Sugar"));p.add(s);
        p.add(new JLabel("Oil"));p.add(o);

        if(JOptionPane.showConfirmDialog(this,p,"Add Dist",0)==0){
            try(Connection c=DBConnection.getConnection();
                PreparedStatement ps=c.prepareStatement(
                        "INSERT INTO distributions(card_id,dist_date,rice_kg,wheat_kg,sugar_kg,oil_litres) VALUES(?,?,?,?,?,?)")){

                ps.setInt(1,Integer.parseInt(id.getText()));
                ps.setDate(2,Date.valueOf(d.getText()));
                ps.setDouble(3,Double.parseDouble(r.getText()));
                ps.setDouble(4,Double.parseDouble(w.getText()));
                ps.setDouble(5,Double.parseDouble(s.getText()));
                ps.setDouble(6,Double.parseDouble(o.getText()));

                ps.executeUpdate();
                loadDist();
            }catch(Exception e){ JOptionPane.showMessageDialog(this,e.getMessage()); }
        }
    }

    private void markCollected() {
        int r = table.getSelectedRow();
        if (r == -1) return;

        int id = (int) model.getValueAt(r, 0);

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE distributions SET collected=1 WHERE dist_id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

            loadDist();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void createUser() {
        JTextField u=new JTextField(),p=new JTextField(),r=new JTextField();

        JPanel panel=new JPanel(new GridLayout(3,2));
        panel.add(new JLabel("Username"));panel.add(u);
        panel.add(new JLabel("Password"));panel.add(p);
        panel.add(new JLabel("Role"));panel.add(r);

        if(JOptionPane.showConfirmDialog(this,panel,"Create User",0)==0){
            try(Connection c=DBConnection.getConnection();
                PreparedStatement ps=c.prepareStatement(
                        "INSERT INTO users(username,password,role) VALUES(?,?,?)")){

                ps.setString(1,u.getText());
                ps.setString(2,p.getText());
                ps.setString(3,r.getText());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,"User Added");
            }catch(Exception e){ JOptionPane.showMessageDialog(this,e.getMessage()); }
        }
    }
}