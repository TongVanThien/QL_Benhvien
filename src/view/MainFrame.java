package view;

import config.DatabaseConnection;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentArea;
    private Map<String, JPanel> menuMap = new LinkedHashMap<>();

    private String currentUserName;
    private String currentUserRole;

    private StatisticsPanel dashboardPanel;
    private PatientPanel patientPanel;
    private AppointmentPanel appointmentPanel;
    private MedicalRecordPanel medicalRecordPanel;
    private DoctorPanel doctorPanel;
    private JLabel lblDoctorCount;

    private JLabel lblPatientCount;
    private JLabel lblAppointmentCount;
    private JLabel lblRecordCount;

    private InvoicePanel invoicePanel;
    private JLabel lblUnpaidInvoiceCount;

    public MainFrame() {
        this("Quản trị viên", "ADMIN");
    }

    public MainFrame(String userName, String userRole) {
        this.currentUserName = (userName != null && !userName.isEmpty()) ? userName : "Quản trị viên";
        this.currentUserRole = (userRole != null && !userRole.isEmpty()) ? userRole : "ADMIN";

        setTitle("HMS - Hệ Thống Quản Lý Thông Tin Bệnh Viện (" + this.currentUserRole + ")");
        setSize(1360, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. SIDEBAR TRÁI
        add(createSidebar(), BorderLayout.WEST);

        // 2. KHUNG PHẢI (TOPBAR + CONTENT AREA)
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UIStyle.BG_MAIN);
        rightContainer.add(createTopbar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UIStyle.BG_MAIN);

        patientPanel = new PatientPanel(this);
        doctorPanel = new DoctorPanel(this);
        appointmentPanel = new AppointmentPanel(this);
        medicalRecordPanel = new MedicalRecordPanel(this);
        invoicePanel = new InvoicePanel(this);
        dashboardPanel = new StatisticsPanel(
            () -> {
                patientPanel.showNewPatientForm();
                dashboardPanel.loadData();
                updateSidebarCounts();
            },
            () -> {
                appointmentPanel.showNewAppointmentForm();
                dashboardPanel.loadData();
                updateSidebarCounts();
            }
        );

        contentArea.add(dashboardPanel, "DASHBOARD");
        contentArea.add(patientPanel, "PATIENTS");
        contentArea.add(doctorPanel, "DOCTORS");
        contentArea.add(appointmentPanel, "APPOINTMENTS");
        contentArea.add(medicalRecordPanel, "RECORDS");
        contentArea.add(invoicePanel, "INVOICES");

        rightContainer.add(contentArea, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.CENTER);

        applyRolePermissions();
        updateSidebarCounts();
        navigateTo("DASHBOARD");
    }

    // Phân quyền hiển thị menu theo vai trò đăng nhập
    private void applyRolePermissions() {
        String roleLower = currentUserRole.toLowerCase();
        if (roleLower.contains("bác sĩ") || roleLower.contains("doctor")) {
            setMenuVisible("DOCTORS", false);
            setMenuVisible("INVOICES", false);
        } else if (roleLower.contains("lễ tân") || roleLower.contains("thu ngân")) {
            setMenuVisible("RECORDS", false);
        }
    }

    private void setMenuVisible(String cardName, boolean visible) {
        JPanel item = menuMap.get(cardName);
        if (item != null) {
            item.setVisible(visible);
        }
    }

    public void navigateTo(String cardName) {
        switch (cardName) {
            case "DASHBOARD": dashboardPanel.loadData(); break;
            case "PATIENTS": patientPanel.loadData(); break;
            case "DOCTORS": doctorPanel.loadData(); break;
            case "APPOINTMENTS": appointmentPanel.loadData(); break;
            case "RECORDS": medicalRecordPanel.loadData(); break;
            case "INVOICES": invoicePanel.loadData(); break;
        }

        for (Map.Entry<String, JPanel> entry : menuMap.entrySet()) {
            JPanel p = entry.getValue();
            JLabel lbl = (JLabel) p.getComponent(0);
            if (entry.getKey().equals(cardName)) {
                p.setBackground(UIStyle.ACTIVE_BG);
                lbl.setForeground(UIStyle.PRIMARY_BLUE);
            } else {
                p.setBackground(Color.WHITE);
                lbl.setForeground(UIStyle.TEXT_DARK);
            }
        }
        cardLayout.show(contentArea, cardName);
        updateSidebarCounts();
    }

    public void updateSidebarCounts() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            lblPatientCount.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM Patients")));
            lblDoctorCount.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM Doctors")));
            lblAppointmentCount.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM Appointments")));
            lblRecordCount.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM MedicalRecords")));
            lblUnpaidInvoiceCount.setText(String.valueOf(getCount(conn, "SELECT COUNT(*) FROM Invoices WHERE status = N'Chưa thanh toán'")));
        } catch (Exception ignored) {}
    }

    private int getCount(Connection conn, String sql) {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ignored) {}
        return 0;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, UIStyle.BORDER_COLOR));

        // Logo Bệnh viện
        JPanel logoBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 16));
        logoBox.setBackground(Color.WHITE);
        logoBox.setBorder(new MatteBorder(0, 0, 1, 0, UIStyle.BORDER_COLOR));

        JLabel iconBox = new JLabel("♥", SwingConstants.CENTER);
        iconBox.setPreferredSize(new Dimension(38, 38));
        iconBox.setOpaque(true);
        iconBox.setBackground(UIStyle.PRIMARY_TEAL);
        iconBox.setForeground(Color.WHITE);
        iconBox.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel titleStack = new JPanel(new GridLayout(2, 1));
        titleStack.setOpaque(false);
        JLabel lblBrand = new JLabel("BỆNH VIỆN ĐA KHOA");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblBrand.setForeground(UIStyle.TEXT_DARK);
        JLabel lblSub = new JLabel("Hệ thống HMS nội bộ");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(UIStyle.PRIMARY_TEAL);
        titleStack.add(lblBrand);
        titleStack.add(lblSub);

        logoBox.add(iconBox);
        logoBox.add(titleStack);
        sidebar.add(logoBox, BorderLayout.NORTH);

        // Danh sách Menu
        JPanel menuList = new JPanel();
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setBackground(Color.WHITE);
        menuList.setBorder(new EmptyBorder(18, 12, 18, 12));

        JLabel lblSection = new JLabel("CHỨC NĂNG CHÍNH");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSection.setForeground(UIStyle.TEXT_MUTED);
        lblSection.setBorder(new EmptyBorder(0, 10, 10, 0));
        lblSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuList.add(lblSection);

        lblPatientCount = UIStyle.createBadge("0", new Color(241, 245, 249), UIStyle.TEXT_MUTED);
        lblDoctorCount = UIStyle.createBadge("0", new Color(241, 245, 249), UIStyle.TEXT_MUTED);
        lblAppointmentCount = UIStyle.createBadge("0", new Color(254, 243, 199), new Color(180, 83, 9));
        lblRecordCount = UIStyle.createBadge("0", new Color(254, 226, 226), new Color(185, 28, 28));
        lblUnpaidInvoiceCount = UIStyle.createBadge("0", new Color(254, 226, 226), new Color(185, 28, 28));

        menuList.add(createMenuItem("Tổng quan", "DASHBOARD", null));
        menuList.add(Box.createVerticalStrut(6));
        menuList.add(createMenuItem("Quản lý Bệnh nhân", "PATIENTS", lblPatientCount));
        menuList.add(Box.createVerticalStrut(6));
        menuList.add(createMenuItem("Quản lý Bác sĩ", "DOCTORS", lblDoctorCount));
        menuList.add(Box.createVerticalStrut(6));
        menuList.add(createMenuItem("Lịch khám bệnh", "APPOINTMENTS", lblAppointmentCount));
        menuList.add(Box.createVerticalStrut(6));
        menuList.add(createMenuItem("Hồ sơ Bệnh án", "RECORDS", lblRecordCount));
        menuList.add(Box.createVerticalStrut(6));
        menuList.add(createMenuItem("Viện phí & Hóa đơn", "INVOICES", lblUnpaidInvoiceCount));

        sidebar.add(menuList, BorderLayout.CENTER);

        // Footer CSDL
        JPanel footerBox = new JPanel(new BorderLayout());
        footerBox.setBackground(Color.WHITE);
        footerBox.setBorder(new EmptyBorder(12, 14, 16, 14));

        UIStyle.CardPanel dbCard = new UIStyle.CardPanel(new GridLayout(2, 1, 2, 4));
        dbCard.setBackground(new Color(248, 250, 252));
        dbCard.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JLabel lblDbName = new JLabel("CSDL SQL Server");
        lblDbName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel lblOnline = new JLabel("● Online");
        lblOnline.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblOnline.setForeground(new Color(16, 185, 129));
        row1.add(lblDbName, BorderLayout.WEST);
        row1.add(lblOnline, BorderLayout.EAST);

        JLabel lblDate = new JLabel("Local: SQL Server 2022");
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDate.setForeground(UIStyle.TEXT_MUTED);

        dbCard.add(row1);
        dbCard.add(lblDate);
        footerBox.add(dbCard, BorderLayout.CENTER);
        sidebar.add(footerBox, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel createMenuItem(String title, String cardName, JLabel badge) {
        JPanel item = new JPanel(new BorderLayout());
        item.setMaximumSize(new Dimension(230, 42));
        item.setPreferredSize(new Dimension(230, 42));
        item.setBackground(Color.WHITE);
        item.setBorder(new EmptyBorder(0, 14, 0, 12));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(UIStyle.TEXT_DARK);
        item.add(lblTitle, BorderLayout.WEST);

        if (badge != null) {
            JPanel badgeWrap = new JPanel(new GridBagLayout());
            badgeWrap.setOpaque(false);
            badgeWrap.add(badge);
            item.add(badgeWrap, BorderLayout.EAST);
        }

        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                navigateTo(cardName);
            }
        });

        menuMap.put(cardName, item);
        return item;
    }

    private JPanel createTopbar() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setPreferredSize(new Dimension(0, 64));
        topbar.setBackground(Color.WHITE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, UIStyle.BORDER_COLOR),
            new EmptyBorder(10, 24, 10, 24)
        ));

        JTextField txtQuickSearch = new JTextField();
        txtQuickSearch.setPreferredSize(new Dimension(380, 38));
        txtQuickSearch.setBackground(new Color(241, 245, 249));
        txtQuickSearch.setFont(UIStyle.FONT_SUBTITLE);
        txtQuickSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
            new EmptyBorder(5, 12, 5, 12)
        ));
        txtQuickSearch.setToolTipText("Nhập tên/SĐT bệnh nhân và nhấn Enter để tìm nhanh");
        txtQuickSearch.addActionListener(e -> {
            String kw = txtQuickSearch.getText().trim();
            navigateTo("PATIENTS");
            patientPanel.searchKeyword(kw);
        });

        JPanel leftWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        leftWrap.setOpaque(false);
        JLabel lblSearchHint = new JLabel("Tìm nhanh BN:");
        lblSearchHint.setFont(UIStyle.FONT_BOLD);
        lblSearchHint.setForeground(UIStyle.TEXT_MUTED);
        leftWrap.add(lblSearchHint);
        leftWrap.add(txtQuickSearch);
        topbar.add(leftWrap, BorderLayout.WEST);

        // Khu vực thông tin người đăng nhập + Nút Đăng xuất
        JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        rightWrap.setOpaque(false);

        String initials = getInitials(currentUserName);
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setOpaque(true);
        avatar.setBackground(new Color(224, 242, 254));
        avatar.setForeground(UIStyle.PRIMARY_BLUE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel userInfo = new JPanel(new GridLayout(2, 1));
        userInfo.setOpaque(false);
        JLabel lblUser = new JLabel(currentUserName);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUser.setForeground(UIStyle.TEXT_DARK);
        JLabel lblRole = new JLabel("Vai trò: " + currentUserRole);
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRole.setForeground(UIStyle.PRIMARY_TEAL);
        userInfo.add(lblUser);
        userInfo.add(lblRole);

        JButton btnLogout = UIStyle.createButton("Đăng xuất", new Color(254, 226, 226), new Color(185, 28, 28));
        btnLogout.setPreferredSize(new Dimension(96, 34));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                    "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        });

        rightWrap.add(avatar);
        rightWrap.add(userInfo);
        rightWrap.add(Box.createHorizontalStrut(4));
        rightWrap.add(btnLogout);
        topbar.add(rightWrap, BorderLayout.EAST);

        return topbar;
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[parts.length - 2].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
