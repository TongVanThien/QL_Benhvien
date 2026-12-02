package view;

import config.DatabaseConnection;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StatisticsPanel extends JPanel {
    private JLabel lblTotalPatients, lblSubPatients;
    private JLabel lblTotalDoctors, lblSubDoctors;
    private JLabel lblTodayAppts, lblSubAppts;
    private JLabel lblTotalRecords, lblSubRecords;

    private DefaultTableModel recentTableModel;
    private JTable recentTable;
    private JPanel specialtyHeader;
    private JPanel specialtyList;
    private JLabel lblSpecialtyStatus;

    public StatisticsPanel() {
        this(null, null);
    }

    public StatisticsPanel(Runnable onQuickPatient, Runnable onQuickAppointment) {
        setLayout(new BorderLayout(0, 20));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // 1. PHẦN HEADER (TIÊU ĐỀ + 2 NÚT NHANH)
        add(createHeader(onQuickPatient, onQuickAppointment), BorderLayout.NORTH);

        // 2. NỘI DUNG CHÍNH (4 THẺ KPI + KHU VỰC DƯỚI CHIA 2 CỘT)
        JPanel centerBody = new JPanel(new BorderLayout(0, 20));
        centerBody.setOpaque(false);

        centerBody.add(createKpiRow(), BorderLayout.NORTH);
        centerBody.add(createBottomSplit(), BorderLayout.CENTER);

        add(centerBody, BorderLayout.CENTER);

        // Tải dữ liệu từ SQL Server
        loadData();
    }

    private JPanel createHeader(Runnable onQuickPatient, Runnable onQuickAppointment) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel lblTitle = new JLabel("Tổng quan hoạt động bệnh viện");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);

        String todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        JLabel lblSub = new JLabel("Số liệu cập nhật theo thời gian thực — Ngày " + todayStr);
        lblSub.setFont(UIStyle.FONT_SUBTITLE);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.WEST);

        // 2 Nút thao tác nhanh bên phải
        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btnGroup.setOpaque(false);

        JButton btnQuickPatient = UIStyle.createButton("+ Tiếp nhận BN", UIStyle.PRIMARY_BLUE, Color.WHITE);
        JButton btnQuickAppt = UIStyle.createButton("Đặt lịch khám", UIStyle.PRIMARY_TEAL, Color.WHITE);

        btnQuickPatient.addActionListener(e -> {
            if (onQuickPatient != null) {
                onQuickPatient.run();
            } else {
                JOptionPane.showMessageDialog(this, "Chuyển sang mục Quản lý Bệnh nhân để tiếp nhận bệnh nhân mới!");
            }
        });
        btnQuickAppt.addActionListener(e -> {
            if (onQuickAppointment != null) {
                onQuickAppointment.run();
            } else {
                JOptionPane.showMessageDialog(this, "Chuyển sang mục Lịch khám bệnh để đặt lịch hẹn mới!");
            }
        });

        btnGroup.add(btnQuickPatient);
        btnGroup.add(btnQuickAppt);
        header.add(btnGroup, BorderLayout.EAST);

        return header;
    }

    private JPanel createKpiRow() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 18, 0));
        grid.setOpaque(false);

        lblTotalPatients = new JLabel("0");
        lblSubPatients = new JLabel("Đang cập nhật...");
        grid.add(createKpiCard("TỔNG SỐ BỆNH NHÂN", lblTotalPatients, lblSubPatients,
                new Color(2, 132, 199), "👤", new Color(224, 242, 254)));

        lblTotalDoctors = new JLabel("0");
        lblSubDoctors = new JLabel("Đang trực hôm nay");
        grid.add(createKpiCard("TỔNG SỐ BÁC SĨ", lblTotalDoctors, lblSubDoctors,
                new Color(13, 148, 136), "🩺", new Color(204, 251, 241)));

        lblTodayAppts = new JLabel("0");
        lblSubAppts = new JLabel("Lịch hẹn trong hệ thống");
        grid.add(createKpiCard("LỊCH KHÁM BỆNH", lblTodayAppts, lblSubAppts,
                new Color(217, 119, 6), "📅", new Color(254, 243, 199)));

        lblTotalRecords = new JLabel("0");
        lblSubRecords = new JLabel("Hồ sơ đã lưu trữ");
        grid.add(createKpiCard("HỒ SƠ BỆNH ÁN", lblTotalRecords, lblSubRecords,
                new Color(22, 163, 74), "📋", new Color(220, 252, 231)));

        return grid;
    }

    private JPanel createKpiCard(String title, JLabel lblValue, JLabel lblSub, Color subColor, String iconText, Color iconBg) {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel leftText = new JPanel(new GridLayout(3, 1, 0, 4));
        leftText.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(UIStyle.TEXT_DARK);

        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSub.setForeground(subColor);

        leftText.add(lblTitle);
        leftText.add(lblValue);
        leftText.add(lblSub);
        card.add(leftText, BorderLayout.CENTER);

        // Hộp Icon bo góc bên phải
        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setOpaque(false);
        JLabel lblIcon = new JLabel(iconText, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblIcon.setPreferredSize(new Dimension(44, 44));
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        lblIcon.setForeground(subColor);
        iconWrap.add(lblIcon);
        card.add(iconWrap, BorderLayout.EAST);

        return card;
    }

    private JPanel createBottomSplit() {
        JPanel split = new JPanel(new BorderLayout(18, 0));
        split.setOpaque(false);

        // BÊN TRÁI (70%): BẢNG LỊCH KHÁM GẦN NHẤT
        UIStyle.CardPanel leftCard = new UIStyle.CardPanel(new BorderLayout(0, 12));
        leftCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        JLabel lblTblTitle = new JLabel("🕒 Lịch khám gần nhất");
        lblTblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTblTitle.setForeground(UIStyle.TEXT_DARK);

        JLabel lblViewAll = new JLabel();
        lblViewAll.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblViewAll.setForeground(UIStyle.PRIMARY_BLUE);

        tableTop.add(lblTblTitle, BorderLayout.WEST);
        tableTop.add(lblViewAll, BorderLayout.EAST);
        leftCard.add(tableTop, BorderLayout.NORTH);

        String[] cols = {"MÃ LK", "BỆNH NHÂN", "BÁC SĨ PHỤ TRÁCH", "THỜI GIAN", "TRẠNG THÁI"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentTable = new JTable(recentTableModel);
        styleRecentTable(recentTable);

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        leftCard.add(scroll, BorderLayout.CENTER);

        split.add(leftCard, BorderLayout.CENTER);

        // BÊN PHẢI (30%): TRẠNG THÁI CHUYÊN KHOA
        UIStyle.CardPanel rightCard = new UIStyle.CardPanel(new BorderLayout(0, 14));
        rightCard.setPreferredSize(new Dimension(330, 0));
        rightCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        specialtyHeader = new JPanel(new BorderLayout());
        specialtyHeader.setOpaque(false);
        JLabel lblSpecTitle = new JLabel("🩺 Trạng thái chuyên khoa");
        lblSpecTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSpecTitle.setForeground(UIStyle.TEXT_DARK);
        lblSpecialtyStatus = UIStyle.createBadge("0 bác sĩ", new Color(241, 245, 249), UIStyle.TEXT_MUTED);
        specialtyHeader.add(lblSpecTitle, BorderLayout.WEST);
        specialtyHeader.add(lblSpecialtyStatus, BorderLayout.EAST);
        rightCard.add(specialtyHeader, BorderLayout.NORTH);

        specialtyList = new JPanel(new GridLayout(0, 1, 0, 10));
        specialtyList.setOpaque(false);
        JScrollPane specialtyScroll = new JScrollPane(specialtyList);
        specialtyScroll.setBorder(BorderFactory.createEmptyBorder());
        specialtyScroll.getViewport().setOpaque(false);
        specialtyScroll.setOpaque(false);
        rightCard.add(specialtyScroll, BorderLayout.CENTER);
        split.add(rightCard, BorderLayout.EAST);

        return split;
    }

    private JPanel createSpecialtyItem(String name, String sub) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(new Color(248, 250, 252));
        item.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel textStack = new JPanel(new GridLayout(2, 1, 0, 2));
        textStack.setOpaque(false);
        JLabel lblName = new JLabel(name);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblName.setForeground(UIStyle.TEXT_DARK);
        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        textStack.add(lblName);
        textStack.add(lblSub);
        item.add(textStack, BorderLayout.WEST);

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        JLabel badge = UIStyle.createBadge("Có bác sĩ", new Color(204, 251, 241), new Color(13, 148, 136));
        badgeWrap.add(badge);
        item.add(badgeWrap, BorderLayout.EAST);

        return item;
    }

    private void loadSpecialties(Connection conn) throws SQLException {
        specialtyList.removeAll();
        int totalDoctors = 0;
        String sql = "SELECT COALESCE(NULLIF(LTRIM(RTRIM(specialty)), ''), N'Chưa phân khoa') AS specialty, "
                   + "COUNT(*) AS doctor_count FROM Doctors "
                   + "GROUP BY COALESCE(NULLIF(LTRIM(RTRIM(specialty)), ''), N'Chưa phân khoa') "
                   + "ORDER BY specialty";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int count = rs.getInt("doctor_count");
                totalDoctors += count;
                specialtyList.add(createSpecialtyItem(rs.getString("specialty"), count + " bác sĩ"));
            }
        }

        if (totalDoctors == 0) {
            JLabel emptyMessage = new JLabel("Chưa có dữ liệu chuyên khoa", SwingConstants.CENTER);
            emptyMessage.setForeground(UIStyle.TEXT_MUTED);
            specialtyList.add(emptyMessage);
        }

        specialtyHeader.remove(lblSpecialtyStatus);
        lblSpecialtyStatus = totalDoctors == 0
                ? UIStyle.createBadge("0 bác sĩ", new Color(241, 245, 249), UIStyle.TEXT_MUTED)
                : UIStyle.createBadge(totalDoctors + " bác sĩ", new Color(220, 252, 231), new Color(22, 163, 74));
        specialtyHeader.add(lblSpecialtyStatus, BorderLayout.EAST);
        specialtyHeader.revalidate();
        specialtyHeader.repaint();
        specialtyList.revalidate();
        specialtyList.repaint();
    }

    private void styleRecentTable(JTable table) {
        table.setRowHeight(50);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 245, 249));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(240, 249, 255));
        table.setSelectionForeground(UIStyle.TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(UIStyle.TEXT_MUTED);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setPreferredSize(new Dimension(0, 38));

        // Căn giữa toàn bộ tiêu đề và dữ liệu
        UIStyle.applyCenterAlignment(table);

        // Cột 0: Mã LK màu xanh đậm + căn giữa
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFocus, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setForeground(UIStyle.PRIMARY_BLUE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                return lbl;
            }
        });

        // Cột 4: Trạng thái dạng Badge màu + căn giữa
        table.getColumnModel().getColumn(4).setCellRenderer((t, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 11));
            cell.setBackground(isSel ? t.getSelectionBackground() : Color.WHITE);
            String status = val != null ? val.toString() : "";

            JLabel badge;
            if (status.contains("Hoàn thành") || status.contains("Đã khám")) {
                badge = UIStyle.createBadge(status, new Color(220, 252, 231), new Color(22, 163, 74));
            } else if (status.contains("Đang")) {
                badge = UIStyle.createBadge(status, new Color(224, 242, 254), new Color(2, 132, 199));
            } else {
                badge = UIStyle.createBadge(status, new Color(254, 243, 199), new Color(180, 83, 9));
            }
            cell.add(badge);
            return cell;
        });
    }
        

    public void loadData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 1. Đếm tổng số bệnh nhân
            lblTotalPatients.setText(String.valueOf(queryCount(conn, "SELECT COUNT(*) FROM Patients")));
            lblSubPatients.setText("Hồ sơ bệnh nhân đang quản lý");

            // 2. Đếm tổng số bác sĩ
            int docCount = queryCount(conn, "SELECT COUNT(*) FROM Doctors");
            lblTotalDoctors.setText(String.valueOf(docCount));
            lblSubDoctors.setText(docCount + " bác sĩ thuộc các chuyên khoa");
            loadSpecialties(conn);

            // 3. Đếm tổng lịch khám
            int apptCount = queryCount(conn, "SELECT COUNT(*) FROM Appointments");
            lblTodayAppts.setText(String.valueOf(apptCount));
            lblSubAppts.setText("Lịch hẹn đã điều phối");

            // 4. Đếm tổng hồ sơ bệnh án
            int recCount = queryCount(conn, "SELECT COUNT(*) FROM MedicalRecords");
            lblTotalRecords.setText(String.valueOf(recCount));
            lblSubRecords.setText("Bệnh án điện tử đã lưu");

            // 5. Tải 5 lịch khám gần nhất vào bảng
            recentTableModel.setRowCount(0);
            String sql = "SELECT TOP 5 a.appointment_id, p.full_name AS patient_name, d.full_name AS doctor_name, " +
                         "CONVERT(VARCHAR(10), a.appointment_date, 105) + ' ' + " +
                         "CONVERT(VARCHAR(5), a.appointment_date, 108) AS appt_time, a.status " +
                         "FROM Appointments a " +
                         "JOIN Patients p ON a.patient_id = p.patient_id " +
                         "JOIN Doctors d ON a.doctor_id = d.doctor_id " +
                         "ORDER BY a.appointment_date DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maLK = String.format("LK%03d", rs.getInt("appointment_id"));
                    recentTableModel.addRow(new Object[]{
                        maLK,
                        rs.getString("patient_name"),
                        rs.getString("doctor_name"),
                        rs.getString("appt_time"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int queryCount(Connection conn, String sql) {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ignored) {}
        return 0;
    }

}
