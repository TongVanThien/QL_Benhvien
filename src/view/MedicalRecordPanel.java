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
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class MedicalRecordPanel extends JPanel {
    private MainFrame mainFrame;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public MedicalRecordPanel(MainFrame mainFrame) {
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
        JLabel lblTitle = new JLabel("Quản lý Hồ sơ Bệnh án & Đơn thuốc");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);
        JLabel lblSub = new JLabel("Lưu trữ kết quả chẩn đoán lâm sàng, phác đồ điều trị và in đơn thuốc cho bệnh nhân");
        lblSub.setFont(UIStyle.FONT_SUBTITLE);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);

        JButton btnAdd = UIStyle.createButton("+ Lập hồ sơ bệnh án", UIStyle.PRIMARY_BLUE, Color.WHITE);
        JButton btnPrint = UIStyle.createButton("Xem / Xuất đơn thuốc", new Color(22, 163, 74), Color.WHITE);
        JButton btnDelete = UIStyle.createButton("Xóa", new Color(254, 226, 226), new Color(185, 28, 28));

        btnAdd.addActionListener(e -> openAddRecordDialog());
        btnPrint.addActionListener(e -> viewPrescription());
        btnDelete.addActionListener(e -> deleteSelectedRecord());

        actions.add(btnAdd);
        actions.add(btnPrint);
        actions.add(btnDelete);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainCard() {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(340, 38));
        txtSearch.setFont(UIStyle.FONT_REGULAR);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
            new EmptyBorder(5, 12, 5, 12)
        ));
        txtSearch.addActionListener(e -> searchRecords(txtSearch.getText().trim()));

        JButton btnSearch = UIStyle.createButton("Tìm kiếm", UIStyle.PRIMARY_TEAL, Color.WHITE);
        btnSearch.addActionListener(e -> searchRecords(txtSearch.getText().trim()));

        JButton btnReset = UIStyle.createButton("Làm mới", new Color(241, 245, 249), UIStyle.TEXT_DARK);
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadData(); });

        filterBar.add(new JLabel("Tìm theo bệnh nhân / chẩn đoán:"));
        filterBar.add(txtSearch);
        filterBar.add(btnSearch);
        filterBar.add(btnReset);
        card.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "MÃ BA", "BỆNH NHÂN", "BÁC SĨ & CHUYÊN KHOA", "NGÀY LẬP", "CHẨN ĐOÁN", "ĐƠN THUỐC & CHỈ ĐỊNH", "TRẠNG THÁI"};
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

        // Cột 1: Mã BA màu xanh đậm + căn giữa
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

        // Cột 7: Trạng thái căn giữa
        t.getColumnModel().getColumn(7).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 13));
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            cell.add(UIStyle.createBadge("Đã lưu trữ", new Color(220, 252, 231), new Color(22, 163, 74)));
            return cell;
        });
    }

    public void loadData() {
        searchRecords(txtSearch.getText().trim());
    }

    private void searchRecords(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT m.record_id, COALESCE(p.full_name, N'Không rõ') AS patient_name, " +
                     "COALESCE(d.full_name, N'Không rõ') AS doctor_name, COALESCE(d.specialty, N'') AS specialization, " +
                     "CONVERT(VARCHAR(10), m.created_at, 105) AS rec_date, " +
                     "COALESCE(m.diagnosis, N'') AS diagnosis, COALESCE(m.prescription, N'') AS treatment " +
                     "FROM MedicalRecords m " +
                     "LEFT JOIN Patients p ON m.patient_id = p.patient_id " +
                     "LEFT JOIN Doctors d ON m.doctor_id = d.doctor_id " +
                     "WHERE COALESCE(p.full_name, N'') LIKE ? " +
                     "OR COALESCE(m.diagnosis, N'') LIKE ? " +
                     "OR COALESCE(m.symptoms, N'') LIKE ? " +
                     "ORDER BY m.created_at DESC, m.record_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("record_id");
                String docInfo = rs.getString("doctor_name") + "|" + rs.getString("specialization");
                tableModel.addRow(new Object[]{
                    id,
                    String.format("BA%03d", id),
                    rs.getString("patient_name"),
                    docInfo,
                    rs.getString("rec_date"),
                    rs.getString("diagnosis"),
                    rs.getString("treatment"),
                    "Đã lưu trữ"
                });
            }
            if (mainFrame != null) mainFrame.updateSidebarCounts();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Không tải được danh sách hồ sơ bệnh án: " + e.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAddRecordDialog() {
        JComboBox<String> appointments = new JComboBox<>();
        Map<String, Integer> appointmentIds = new LinkedHashMap<>();
        String appointmentSql = "SELECT a.appointment_id, p.patient_id, p.full_name AS patient_name, "
                              + "d.doctor_id, d.full_name AS doctor_name, a.appointment_date "
                              + "FROM Appointments a "
                              + "JOIN Patients p ON p.patient_id = a.patient_id "
                              + "JOIN Doctors d ON d.doctor_id = a.doctor_id "
                              + "WHERE a.status <> N'Đã khám' AND a.status <> N'Đã hủy' "
                              + "ORDER BY a.appointment_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(appointmentSql)) {
            while (rs.next()) {
                Timestamp appointmentDate = rs.getTimestamp("appointment_date");
                String formattedAppointmentDate = appointmentDate.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
                String label = String.format("LK%03d", rs.getInt("appointment_id")) + " — "
                    + rs.getString("patient_name") + " (BS: " + rs.getString("doctor_name")
                    + " • " + formattedAppointmentDate + ")";
                appointments.addItem(label);
                appointmentIds.put(label, rs.getInt("appointment_id"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được lịch khám: " + e.getMessage());
            return;
        }

        if (appointments.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không có lịch khám đang chờ để lập bệnh án.");
            return;
        }

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this), "Lập Hồ sơ Bệnh án mới", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        // Khung modal hồ sơ bệnh án
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(UIStyle.PRIMARY_BLUE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        // 1. Header xanh chuyển sắc giống các form còn lại
        JPanel header = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIStyle.PRIMARY_BLUE,
                        getWidth(), 0, UIStyle.PRIMARY_TEAL);
                g2.setPaint(gp);
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() + 10, 18, 18);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 90)),
            new EmptyBorder(16, 20, 16, 16)));

        final Point[] dragOffset = {null};
        header.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        header.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { dragOffset[0] = e.getPoint(); }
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

        JLabel iconBadge = new JLabel("📋", SwingConstants.CENTER) {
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

        JLabel lblTitle = new JLabel("Lập Hồ sơ Bệnh án mới");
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

        // 2. BODY FORM GỌN GÀNG, DỄ NHÌN
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBackground(Color.WHITE);
        fields.setBorder(new EmptyBorder(14, 20, 14, 20));

        appointments.setPreferredSize(new Dimension(440, 38));
        UIStyle.styleRoundedComboBox(appointments);
        appointments.setBackground(new Color(240, 249, 255));

        JTextArea symptoms = createRecordArea(2, "VD: Đau họng, sốt nhẹ 38°C, ho khan kéo dài...");
        JScrollPane symptomsScroll = createRoundedAreaScroll(symptoms, 62);

        JTextArea diagnosis = createRecordArea(2, "VD: Viêm họng cấp, theo dõi huyết áp...");
        JScrollPane diagnosisScroll = createRoundedAreaScroll(diagnosis, 62);

        JTextArea prescription = createRecordArea(3, "VD: Paracetamol 500mg (Sáng 1v, Tối 1v sau ăn), Vitamin C...");
        JScrollPane prescriptionScroll = createRoundedAreaScroll(prescription, 78);

        fields.add(createRecordField("Chọn Lịch khám (Bệnh nhân — Bác sĩ) (*)", appointments, 60));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createRecordField("Triệu chứng lâm sàng (*)", symptomsScroll, 84));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createRecordField("Chẩn đoán của bác sĩ (*)", diagnosisScroll, 84));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createRecordField("Đơn thuốc & Chỉ định điều trị (*)", prescriptionScroll, 100));

        root.add(fields, BorderLayout.CENTER);

        // 3. FOOTER NỀN XÁM XANH NHẸ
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
        JButton btnSave = UIStyle.createButton("✓ Lưu bệnh án", UIStyle.PRIMARY_TEAL, Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(80, 36));
        btnSave.setPreferredSize(new Dimension(145, 36));
        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String symText = symptoms.getText().trim();
            String diagText = diagnosis.getText().trim();
            String prescText = prescription.getText().trim();

            if (symText.isEmpty() || diagText.isEmpty() || prescText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập đầy đủ Triệu chứng, Chẩn đoán và Đơn thuốc!");
                return;
            }

            Integer appointmentId = appointmentIds.get(appointments.getSelectedItem().toString());
            String patientId = null;
            String doctorId = null;
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    try (PreparedStatement lookup = conn.prepareStatement(
                            "SELECT patient_id, doctor_id FROM Appointments WHERE appointment_id = ?")) {
                        lookup.setInt(1, appointmentId);
                        try (ResultSet rs = lookup.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Lịch khám đã bị xóa hoặc không còn tồn tại.");
                            }
                            patientId = rs.getString("patient_id");
                            doctorId = rs.getString("doctor_id");
                        }
                    }

                    String insertSql = "INSERT INTO MedicalRecords "
                        + "(appointment_id, patient_id, doctor_id, symptoms, diagnosis, prescription) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                        insert.setInt(1, appointmentId);
                        insert.setString(2, patientId);
                        insert.setString(3, doctorId);
                        insert.setString(4, symText);
                        insert.setString(5, diagText);
                        insert.setString(6, prescText);
                        insert.executeUpdate();
                    }

                    try (PreparedStatement update = conn.prepareStatement(
                            "UPDATE Appointments SET status = N'Đã khám' WHERE appointment_id = ?")) {
                        update.setInt(1, appointmentId);
                        update.executeUpdate();
                    }
                    conn.commit();
                } catch (Exception ex) {
                    conn.rollback();
                    throw ex;
                } finally {
                    conn.setAutoCommit(true);
                }

                loadData();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Không lưu được bệnh án: " + ex.getMessage());
            }
        });

        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(UIStyle.PRIMARY_BLUE, 2));
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(root);
        UIStyle.applyRoundedDialog(dialog, 540, 560, 18);
        dialog.setLocationRelativeTo(this);
        UIStyle.applyModalDimOverlay(SwingUtilities.getWindowAncestor(this), dialog);
        SwingUtilities.invokeLater(symptoms::requestFocusInWindow);
        dialog.setVisible(true);
    }

    private JTextArea createRecordArea(int rows, String placeholder) {
        JTextArea area = new JTextArea(rows, 24) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(getFont());
                    g2.setColor(new Color(148, 163, 184));
                    g2.drawString(placeholder, getInsets().left, getInsets().top + g2.getFontMetrics().getAscent());
                    g2.dispose();
                }
            }
        };
        area.setFont(UIStyle.FONT_REGULAR);
        area.setForeground(UIStyle.TEXT_DARK);
        area.setBackground(new Color(248, 250, 252));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        return area;
    }

    private JScrollPane createRoundedAreaScroll(JTextArea area, int height) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(440, height));
        scroll.setBorder(UIStyle.createFocusRoundedBorder(area, 10, 0, 0));
        scroll.setBackground(new Color(248, 250, 252));
        scroll.getViewport().setBackground(new Color(248, 250, 252));
        return scroll;
    }

    private JPanel createRecordField(String labelText, JComponent comp, int height) {
        JPanel col = new JPanel(new BorderLayout(0, 4));
        col.setOpaque(false);
        col.setMaximumSize(new Dimension(440, height));
        col.setPreferredSize(new Dimension(440, height));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        col.add(lbl, BorderLayout.NORTH);
        col.add(comp, BorderLayout.CENTER);
        return col;
    }

    private void viewPrescription() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn bệnh án cần xem.");
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);
        String recordCode = String.valueOf(tableModel.getValueAt(row, 1));
        String patientName = String.valueOf(tableModel.getValueAt(row, 2));
        String[] doctorParts = String.valueOf(tableModel.getValueAt(row, 3)).split("\\|", 2);
        String doctorName = doctorParts.length > 0 ? doctorParts[0].trim() : "";
        String specialty = doctorParts.length > 1 ? doctorParts[1].trim() : "";
        String date = String.valueOf(tableModel.getValueAt(row, 4));
        String diagnosis = String.valueOf(tableModel.getValueAt(row, 5));
        String prescription = String.valueOf(tableModel.getValueAt(row, 6));

        String content = new StringBuilder()
            .append("ĐƠN THUỐC VÀ CHỈ ĐỊNH\n")
            .append("========================================\n")
            .append("Mã bệnh án: ").append(recordCode).append('\n')
            .append("Bệnh nhân: ").append(patientName).append('\n')
            .append("Bác sĩ: ").append(doctorName).append('\n')
            .append("Chuyên khoa: ").append(specialty).append('\n')
            .append("Ngày lập: ").append(date).append('\n')
            .append("Chẩn đoán: ").append(diagnosis).append('\n')
            .append("Đơn thuốc / chỉ định: ").append(prescription).append('\n')
            .toString();

        UIStyle.showTextPreview(this, "Đơn thuốc - " + recordCode, content,
                () -> exportPrescription(recordCode, content));
    }

    private void exportPrescription(String recordCode, String content) {
        File outputFile = UIStyle.showTextSaveDialog(this, "đơn thuốc", "DonThuoc_" + recordCode + ".txt");
        if (outputFile == null) {
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(content);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Không xuất được đơn thuốc: " + ex.getMessage(),
                    "Lỗi xuất đơn thuốc", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Đã xuất đơn thuốc ra tệp:\n" + outputFile.getAbsolutePath());
    }

    private void deleteSelectedRecord() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn bệnh án cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xóa bệnh án đã chọn?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM MedicalRecords WHERE record_id = ?")) {
            ps.setInt(1, Integer.parseInt(tableModel.getValueAt(row, 0).toString()));
            ps.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không xóa được bệnh án: " + e.getMessage());
        }
    }
}
