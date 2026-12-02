package view;

import config.DatabaseConnection;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class AppointmentPanel extends JPanel {
    private MainFrame mainFrame;
    private DefaultTableModel tableModel;
    private JTable table;
    private JComboBox<String> cbFilterStatus;

    public AppointmentPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 18));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainCard(), BorderLayout.CENTER);
        loadData();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Điều phối Lịch khám bệnh");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);
        JLabel lblSub = new JLabel("Đặt lịch hẹn khám mới, kiểm soát trùng lịch bác sĩ và cập nhật tiến độ khám");
        lblSub.setFont(UIStyle.FONT_SUBTITLE);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);

        JButton btnAdd = UIStyle.createButton("+ Đặt lịch khám mới", UIStyle.PRIMARY_BLUE, Color.WHITE);
        JButton btnStatus = UIStyle.createButton("Đổi trạng thái", UIStyle.PRIMARY_TEAL, Color.WHITE);
        JButton btnDelete = UIStyle.createButton("Hủy / Xóa", new Color(254, 226, 226), new Color(185, 28, 28));

        btnAdd.addActionListener(e -> openAddAppointmentDialog());
        btnStatus.addActionListener(e -> changeAppointmentStatus());
        btnDelete.addActionListener(e -> deleteSelectedAppointment());

        actions.add(btnAdd);
        actions.add(btnStatus);
        actions.add(btnDelete);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainCard() {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Thanh lọc trạng thái
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        JLabel lblFilter = new JLabel("Lọc theo trạng thái:");
        lblFilter.setFont(UIStyle.FONT_BOLD);
        lblFilter.setForeground(UIStyle.TEXT_MUTED);

        cbFilterStatus = new JComboBox<>(new String[]{"Tất cả", "Chờ khám", "Đang khám", "Hoàn thành", "Đã hủy"});
        cbFilterStatus.setPreferredSize(new Dimension(180, 36));
        cbFilterStatus.setFont(UIStyle.FONT_REGULAR);
        cbFilterStatus.addActionListener(e -> loadData());

        JButton btnRefresh = UIStyle.createButton("Làm mới", new Color(241, 245, 249), UIStyle.TEXT_DARK);
        btnRefresh.addActionListener(e -> {
            cbFilterStatus.setSelectedIndex(0);
            loadData();
        });

        filterBar.add(lblFilter);
        filterBar.add(cbFilterStatus);
        filterBar.add(btnRefresh);
        card.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "MÃ LK", "BỆNH NHÂN", "BÁC SĨ & CHUYÊN KHOA", "THỜI GIAN KHÁM", "TRIỆU CHỨNG / GHI CHÚ", "TRẠNG THÁI"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(54);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(241, 245, 249));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setSelectionBackground(new Color(240, 249, 255));
        t.setSelectionForeground(UIStyle.TEXT_DARK);

        JTableHeader header = t.getTableHeader();
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(UIStyle.TEXT_MUTED);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setPreferredSize(new Dimension(0, 40));

        // Căn giữa toàn bộ tiêu đề và dữ liệu
        UIStyle.applyCenterAlignment(t);

        // Cột 1: Mã LK màu xanh đậm + căn giữa
        t.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setForeground(UIStyle.PRIMARY_BLUE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                return lbl;
            }
        });

        // Cột 3: Bác sĩ & Chuyên khoa (2 dòng căn giữa)
        t.getColumnModel().getColumn(3).setCellRenderer(UIStyle.createDoctorSpecRenderer());

        // Cột 6: Trạng thái dạng Badge màu + căn giữa
        t.getColumnModel().getColumn(6).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 13));
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            String st = val != null ? val.toString() : "";

            JLabel badge;
            if (st.contains("Hoàn thành")) {
                badge = UIStyle.createBadge(st, new Color(220, 252, 231), new Color(22, 163, 74));
            } else if (st.contains("Đang khám")) {
                badge = UIStyle.createBadge(st, new Color(224, 242, 254), new Color(2, 132, 199));
            } else if (st.contains("Hủy")) {
                badge = UIStyle.createBadge(st, new Color(254, 226, 226), new Color(185, 28, 28));
            } else {
                badge = UIStyle.createBadge(st, new Color(254, 243, 199), new Color(180, 83, 9));
            }
            cell.add(badge);
            return cell;
        });
    }

    public void loadData() {
        tableModel.setRowCount(0);
        String selectedStatus = cbFilterStatus != null ? cbFilterStatus.getSelectedItem().toString() : "Tất cả";

        String sql = "SELECT a.appointment_id, p.full_name AS patient_name, d.full_name AS doctor_name, " +
                     "d.specialty AS specialization, CONVERT(VARCHAR(10), a.appointment_date, 105) " +
                     "+ ' ' + CONVERT(VARCHAR(5), a.appointment_date, 108) AS appt_time, a.note AS notes, a.status " +
                     "FROM Appointments a " +
                     "JOIN Patients p ON a.patient_id = p.patient_id " +
                     "JOIN Doctors d ON a.doctor_id = d.doctor_id ";
        if (!"Tất cả".equals(selectedStatus)) {
            sql += "WHERE a.status = ? ";
        }
        sql += "ORDER BY a.appointment_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!"Tất cả".equals(selectedStatus)) {
                ps.setString(1, selectedStatus);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("appointment_id");
                String docInfo = rs.getString("doctor_name") + "|" + rs.getString("specialization");
                tableModel.addRow(new Object[]{
                    id,
                    String.format("LK%03d", id),
                    rs.getString("patient_name"),
                    docInfo,
                    rs.getString("appt_time"),
                    rs.getString("notes"),
                    rs.getString("status")
                });
            }
            if (mainFrame != null) mainFrame.updateSidebarCounts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openAddAppointmentDialog() {
        Map<String, String> patientMap = new LinkedHashMap<>();
        Map<String, String> doctorMap = new LinkedHashMap<>();
        Map<String, String> doctorShifts = new LinkedHashMap<>();
        Map<String, String> doctorStatuses = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement patientStatement = conn.createStatement();
             ResultSet patientRows = patientStatement.executeQuery(
                 "SELECT patient_id, full_name, phone FROM Patients ORDER BY patient_id ASC")) {
            while (patientRows.next()) {
                String pId = patientRows.getString("patient_id");
                String phone = patientRows.getString("phone");
                String label = pId + " - " + patientRows.getString("full_name")
                        + (phone != null && !phone.isEmpty() ? " (" + phone + ")" : "");
                patientMap.put(label, pId);
            }
            try (Statement doctorStatement = conn.createStatement();
                 ResultSet doctorRows = doctorStatement.executeQuery(
                     "SELECT doctor_id, full_name, specialty, "
                         + "ISNULL(shift, N'Sáng (07:00 - 12:00)') AS shift, "
                         + "ISNULL(status, N'Đang trực') AS status "
                         + "FROM Doctors ORDER BY doctor_id ASC")) {
                while (doctorRows.next()) {
                    String dId = doctorRows.getString("doctor_id");
                    String label = doctorRows.getString("full_name") + " — " + doctorRows.getString("specialty");
                    doctorMap.put(label, dId);
                    doctorShifts.put(dId, doctorRows.getString("shift"));
                    doctorStatuses.put(dId, doctorRows.getString("status"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được bệnh nhân/bác sĩ: " + e.getMessage());
            return;
        }

        if (patientMap.isEmpty() || doctorMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cần có ít nhất một bệnh nhân và một bác sĩ để đặt lịch.");
            return;
        }

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this), "Đặt Lịch khám bệnh mới", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        // Khung tổng bo góc 18px với viền xanh sky dịu
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(2, 132, 199));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        // 1. HEADER GRADIENT GỌN GÀNG + KÉO THẢ DI CHUYỂN ĐƯỢC
        JPanel header = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(2, 132, 199), getWidth(), 0, new Color(13, 148, 136));
                g2.setPaint(gp);
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() + 10, 18, 18);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 90)),
            new EmptyBorder(16, 20, 16, 16)));

        // Kéo thả chuột trên header để di chuyển hộp thoại
        final Point[] dragOffset = {null};
        header.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset[0] = e.getPoint();
            }
        });
        header.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset[0] != null) {
                    Point p = e.getLocationOnScreen();
                    dialog.setLocation(p.x - dragOffset[0].x, p.y - dragOffset[0].y);
                }
            }
        });

        JLabel iconBadge = new JLabel("📅", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 48));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBadge.setPreferredSize(new Dimension(34, 34));
        iconBadge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
        iconBadge.setForeground(Color.WHITE);

        JLabel lblTitle = new JLabel("Đặt Lịch khám bệnh mới");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftHeader.setOpaque(false);
        leftHeader.add(iconBadge);
        leftHeader.add(lblTitle);

        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setPreferredSize(new Dimension(28, 28));
        btnClose.addActionListener(e -> dialog.dispose());

        header.add(leftHeader, BorderLayout.WEST);
        header.add(btnClose, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // 2. BODY FORM THU GỌN CÂN ĐỐI
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBackground(Color.WHITE);
        fields.setBorder(new EmptyBorder(14, 20, 14, 20));

        JComboBox<String> patients = new JComboBox<>(patientMap.keySet().toArray(new String[0]));
        patients.setPreferredSize(new Dimension(420, 36));
        UIStyle.styleRoundedComboBox(patients);
        patients.setBackground(new Color(248, 250, 252));

        JComboBox<String> doctors = new JComboBox<>(doctorMap.keySet().toArray(new String[0]));
        doctors.setPreferredSize(new Dimension(420, 36));
        UIStyle.styleRoundedComboBox(doctors);
        doctors.setBackground(new Color(240, 253, 250));

        String todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        JTextField txtDate = createIconTextField(todayStr, "📅");
        txtDate.setPreferredSize(new Dimension(190, 36));
        JTextField txtTime = createIconTextField("09:00", "🕒");
        txtTime.setPreferredSize(new Dimension(190, 36));

        JPanel dateTimeCard = new JPanel(new GridLayout(1, 2, 14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(240, 249, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(224, 242, 254));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        dateTimeCard.setOpaque(false);
        dateTimeCard.setBorder(new EmptyBorder(8, 12, 10, 12));
        dateTimeCard.setMaximumSize(new Dimension(420, 74));
        dateTimeCard.setPreferredSize(new Dimension(420, 74));
        dateTimeCard.add(createApptField("Ngày khám", txtDate, 56));
        dateTimeCard.add(createApptField("Giờ khám", txtTime, 56));

        JTextArea note = new JTextArea(2, 24) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(getFont());
                    g2.setColor(new Color(148, 163, 184));
                    g2.drawString("VD: Đau tức ngực nhẹ, khó thở...", getInsets().left, getInsets().top + g2.getFontMetrics().getAscent());
                    g2.dispose();
                }
            }
        };
        note.setFont(UIStyle.FONT_REGULAR);
        note.setForeground(UIStyle.TEXT_DARK);
        note.setBackground(new Color(248, 250, 252));
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane noteScroll = new JScrollPane(note);
        noteScroll.setPreferredSize(new Dimension(420, 64));
        noteScroll.setBorder(UIStyle.createFocusRoundedBorder(note, 12, 0, 0));
        noteScroll.setViewportBorder(BorderFactory.createEmptyBorder());
        noteScroll.setBackground(new Color(248, 250, 252));
        noteScroll.getViewport().setBackground(new Color(248, 250, 252));

        fields.add(createApptField("Chọn Bệnh nhân (*)", patients, 58));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createApptField("Chọn Bác sĩ phụ trách (*)", doctors, 58));
        fields.add(Box.createVerticalStrut(10));
        fields.add(dateTimeCard);
        fields.add(Box.createVerticalStrut(10));
        fields.add(createApptField("Triệu chứng / Lý do khám (*)", noteScroll, 86));
        root.add(fields, BorderLayout.CENTER);

        // 3. FOOTER GỌN GÀNG
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(1, -10, getWidth() - 2, getHeight() + 9, 18, 18);
                g2.dispose();
            }
        };
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            new EmptyBorder(0, 12, 0, 12)));

        JButton btnCancel = UIStyle.createButton("Hủy", Color.WHITE, new Color(71, 85, 105));
        JButton btnSave = UIStyle.createButton("✓ Xác nhận đặt lịch", UIStyle.PRIMARY_BLUE, Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(80, 36));
        btnSave.setPreferredSize(new Dimension(160, 36));
        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String noteText = note.getText().trim();
            if (noteText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập Triệu chứng / Lý do khám!");
                return;
            }

            Timestamp apptTimestamp;
            try {
                String dRaw = txtDate.getText().trim();
                LocalDate datePart = LocalDate.parse(dRaw, DateTimeFormatter.ofPattern("dd-MM-yyyy"));

                LocalTime timePart = parseAppointmentTime(txtTime.getText());

                apptTimestamp = Timestamp.valueOf(datePart.atTime(timePart));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Ngày hoặc giờ chưa đúng định dạng!\n- Ngày: dd-MM-yyyy (VD: 30-11-2026)"
                                + "\n- Giờ: HH:mm (VD: 15:00) hoặc hh:mm AM/PM (VD: 03:00 PM)");
                return;
            }
            LocalTime timePart = apptTimestamp.toLocalDateTime().toLocalTime();
            LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
            if (apptTimestamp.toLocalDateTime().isBefore(now)) {
                JOptionPane.showMessageDialog(dialog,
                        "Không thể đặt lịch khám trong quá khứ. Vui lòng chọn thời gian hiện tại hoặc tương lai.",
                        "Thời gian không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String selectedDoctorLabel = String.valueOf(doctors.getSelectedItem());
            String doctorId = doctorMap.get(selectedDoctorLabel);
            String doctorShift = doctorShifts.get(doctorId);
            String doctorStatus = doctorStatuses.get(doctorId);
            if (doctorStatus != null && doctorStatus.trim().equalsIgnoreCase("Nghỉ")) {
                JOptionPane.showMessageDialog(dialog,
                        "Không thể đặt lịch vì bác sĩ " + selectedDoctorLabel + " hiện đang nghỉ.",
                        "Bác sĩ không làm việc", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalTime shiftStart;
            LocalTime shiftEnd;
            String shiftName;
            String normalizedShift = doctorShift == null ? "" : doctorShift.toLowerCase(Locale.ROOT);
            if (normalizedShift.contains("sáng")) {
                shiftStart = LocalTime.of(7, 0);
                shiftEnd = LocalTime.of(12, 0);
                shiftName = "ca sáng (07:00 - 12:00)";
            } else if (normalizedShift.contains("chiều")) {
                shiftStart = LocalTime.of(13, 30);
                shiftEnd = LocalTime.of(17, 30);
                shiftName = "ca chiều (13:30 - 17:30)";
            } else if (normalizedShift.contains("tối")) {
                shiftStart = LocalTime.of(18, 0);
                shiftEnd = LocalTime.of(22, 0);
                shiftName = "ca tối (18:00 - 22:00)";
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Chưa xác định được ca trực của bác sĩ " + selectedDoctorLabel
                                + ". Vui lòng cập nhật ca trực trong hồ sơ bác sĩ.",
                        "Thiếu thông tin ca trực", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (timePart.isBefore(shiftStart) || !timePart.isBefore(shiftEnd)) {
                JOptionPane.showMessageDialog(dialog,
                        "Giờ hẹn " + timePart.format(DateTimeFormatter.ofPattern("HH:mm"))
                                + " không nằm trong " + shiftName + " của bác sĩ " + selectedDoctorLabel + ".",
                        "Ngoài ca trực", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String conflictSql = "SELECT TOP 1 appointment_date FROM Appointments WITH (UPDLOCK, HOLDLOCK) "
                    + "WHERE doctor_id = ? AND ISNULL(status, N'') <> N'Đã hủy' "
                    + "AND appointment_date > DATEADD(MINUTE, -10, ?) "
                    + "AND appointment_date < DATEADD(MINUTE, 10, ?) "
                    + "ORDER BY appointment_date";
            String insertSql = "INSERT INTO Appointments (patient_id, doctor_id, appointment_date, status, note) "
                    + "VALUES (?, ?, ?, N'Chờ khám', ?)";
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                conn.setAutoCommit(false);

                try (PreparedStatement check = conn.prepareStatement(conflictSql)) {
                    check.setString(1, doctorId);
                    check.setTimestamp(2, apptTimestamp);
                    check.setTimestamp(3, apptTimestamp);
                    try (ResultSet conflict = check.executeQuery()) {
                        if (conflict.next()) {
                            LocalDateTime existingTime = conflict.getTimestamp("appointment_date").toLocalDateTime();
                            conn.rollback();
                            JOptionPane.showMessageDialog(dialog,
                                    "Bác sĩ đã có lịch lúc "
                                            + existingTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
                                            + ". Vui lòng chọn giờ cách lịch khác ít nhất 10 phút.",
                                    "Lịch khám bị trùng", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, patientMap.get(patients.getSelectedItem().toString()));
                    ps.setString(2, doctorId);
                    ps.setTimestamp(3, apptTimestamp);
                    ps.setString(4, noteText);
                    ps.executeUpdate();
                }
                conn.commit();
                loadData();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Không đặt được lịch khám: " + ex.getMessage());
            }
        });

        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(root);
        UIStyle.applyRoundedDialog(dialog, 460, 465, 18);
        dialog.setLocationRelativeTo(this);
        UIStyle.applyModalDimOverlay(SwingUtilities.getWindowAncestor(this), dialog);
        SwingUtilities.invokeLater(note::requestFocusInWindow);
        dialog.setVisible(true);
    }

    public void showNewAppointmentForm() {
        openAddAppointmentDialog();
    }

    private JTextField createIconTextField(String initialText, String trailingIcon) {
        JTextField field = new JTextField(initialText) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                g2.setColor(UIStyle.PRIMARY_BLUE);
                g2.drawString(trailingIcon, getWidth() - 28, (getHeight() + 10) / 2);
                g2.dispose();
            }
        };
        field.setFont(new Font("Segoe UI", Font.BOLD, 13));
        field.setForeground(UIStyle.TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(190, 36));
        field.setBorder(UIStyle.createFocusRoundedBorder(field, 10, 5, 12));
        return field;
    }

    private LocalTime parseAppointmentTime(String rawTime) {
        String value = rawTime.trim().toUpperCase(Locale.ROOT);
        String meridiem = "";
        if (value.endsWith("AM") || value.endsWith("PM")) {
            meridiem = value.substring(value.length() - 2);
            value = value.substring(0, value.length() - 2).trim();
        }

        LocalTime entered = LocalTime.parse(value, DateTimeFormatter.ofPattern("H:mm"));
        if (meridiem.isEmpty()) {
            return entered;
        }

        int hour = entered.getHour();
        if (hour >= 1 && hour <= 12) {
            int normalizedHour = hour % 12;
            if ("PM".equals(meridiem)) normalizedHour += 12;
            return entered.withHour(normalizedHour);
        }
        if ("PM".equals(meridiem) && hour >= 13 && hour <= 23) {
            return entered;
        }
        throw new IllegalArgumentException("Giờ và AM/PM không khớp.");
    }

    private JPanel createApptField(String labelText, JComponent comp, int height) {
        JPanel col = new JPanel(new BorderLayout(0, 4));
        col.setOpaque(false);
        col.setMaximumSize(new Dimension(420, height));
        col.setPreferredSize(new Dimension(420, height));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        col.add(lbl, BorderLayout.NORTH);
        col.add(comp, BorderLayout.CENTER);
        return col;
    }

    private void changeAppointmentStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn lịch khám cần cập nhật.");
            return;
        }

        JComboBox<String> statuses = new JComboBox<>(new String[]{"Chờ khám", "Đang khám", "Hoàn thành", "Đã hủy"});
        statuses.setSelectedItem(tableModel.getValueAt(row, 6).toString());
        if (JOptionPane.showConfirmDialog(this, statuses, "Cập nhật trạng thái", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) {
            return;
        }

        String sql = "UPDATE Appointments SET status = ? WHERE appointment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statuses.getSelectedItem().toString());
            ps.setInt(2, Integer.parseInt(tableModel.getValueAt(row, 0).toString()));
            ps.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không cập nhật được trạng thái: " + e.getMessage());
        }
    }

    private void deleteSelectedAppointment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn lịch khám cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xóa lịch khám đã chọn?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM Appointments WHERE appointment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(tableModel.getValueAt(row, 0).toString()));
            ps.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không xóa được lịch khám: " + e.getMessage());
        }
    }
}
