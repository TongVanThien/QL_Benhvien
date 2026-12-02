package view;

import config.DatabaseConnection;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorPanel extends JPanel {
    private MainFrame mainFrame;
    private JPanel gridContainer;
    private JPanel filterBar;
    private String selectedSpec = "Tất cả";
    private List<JButton> filterButtons = new ArrayList<>();

    public DoctorPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 18));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(createFilterTabs(), BorderLayout.NORTH);

        gridContainer = new ResponsiveDoctorGrid();
        JScrollPane scroll = new JScrollPane(gridContainer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UIStyle.BG_MAIN);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        body.add(scroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        loadData();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý Đội ngũ Bác sĩ");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);

        JLabel lblSub = new JLabel("Danh sách bác sĩ theo chuyên khoa và lịch phân công ca trực");
        lblSub.setFont(UIStyle.FONT_SUBTITLE);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);
        JButton btnAdd = UIStyle.createButton("+ Thêm bác sĩ", UIStyle.PRIMARY_TEAL, Color.WHITE);
        btnAdd.addActionListener(e -> openDoctorModal(null, "", "", "", "", ""));
        actions.add(btnAdd);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createFilterTabs() {
        filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        String[] specs = {"Tất cả", "Nội tổng quát", "Tim mạch", "Nhi khoa", "Tai Mũi Họng", "Ngoại khoa"};
        for (String spec : specs) {
            boolean isActive = spec.equals(selectedSpec);
            JButton btn = UIStyle.createButton(
                    spec,
                    isActive ? UIStyle.PRIMARY_TEAL : Color.WHITE,
                    isActive ? Color.WHITE : UIStyle.TEXT_DARK
            );
            btn.addActionListener(e -> {
                selectedSpec = spec;
                updateFilterStyles();
                loadData();
            });
            filterButtons.add(btn);
            filterBar.add(btn);
        }
        return filterBar;
    }

    private void updateFilterStyles() {
        for (JButton btn : filterButtons) {
            boolean active = btn.getText().equals(selectedSpec);
            btn.setBackground(active ? UIStyle.PRIMARY_TEAL : Color.WHITE);
            btn.setForeground(active ? Color.WHITE : UIStyle.TEXT_DARK);
        }
    }

    public void loadData() {
        gridContainer.removeAll();
        String sql = "SELECT doctor_id, full_name, specialty, phone, " +
                     "ISNULL(shift, N'Sáng (07:00 - 12:00)') AS shift, " +
                     "ISNULL(status, N'Đang trực') AS status " +
                     "FROM Doctors ";
        if (!"Tất cả".equals(selectedSpec)) {
            sql += "WHERE specialty LIKE ? ";
        }
        sql += "ORDER BY doctor_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!"Tất cả".equals(selectedSpec)) {
                ps.setString(1, "%" + selectedSpec + "%");
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String id = rs.getString("doctor_id");
                String name = rs.getString("full_name");
                String spec = rs.getString("specialty");
                String phone = rs.getString("phone");
                String shift = rs.getString("shift");
                String status = rs.getString("status");
                gridContainer.add(createDoctorCard(id, name, spec, phone, shift, status));
            }
            if (mainFrame != null) mainFrame.updateSidebarCounts();
        } catch (Exception e) {
            e.printStackTrace();
        }

        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private JPanel createDoctorCard(String id, String name, String spec, String phone, String shift, String status) {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(14, 14, 12, 14));

        // PHẦN TRÊN: Icon + Mã BS + Tên + Tag Chuyên khoa + Badge Trạng thái
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JLabel iconAvatar = new JLabel("🩺", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(204, 251, 241));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconAvatar.setPreferredSize(new Dimension(40, 40));
        iconAvatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconAvatar.setForeground(UIStyle.PRIMARY_TEAL);

        JPanel avatarWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        avatarWrap.setOpaque(false);
        avatarWrap.add(iconAvatar);
        topRow.add(avatarWrap, BorderLayout.WEST);

        JPanel infoStack = new JPanel();
        infoStack.setLayout(new BoxLayout(infoStack, BoxLayout.Y_AXIS));
        infoStack.setOpaque(false);
        infoStack.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCode = new JLabel(id);
        lblCode.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCode.setForeground(UIStyle.TEXT_MUTED);
        lblCode.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblCode.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel lblName = new JLabel(name);
        lblName.setToolTipText(name);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblName.setForeground(UIStyle.TEXT_DARK);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblName.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel badgeSpec = UIStyle.createBadge(spec, new Color(224, 242, 254), UIStyle.PRIMARY_BLUE);
        badgeSpec.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean isOff = status != null && status.equalsIgnoreCase("Nghỉ");
        JLabel statusBadge = isOff
                ? UIStyle.createBadge(status, new Color(241, 245, 249), UIStyle.TEXT_MUTED)
                : UIStyle.createBadge(status, new Color(220, 252, 231), new Color(22, 163, 74));
        JPanel codeStatusRow = new JPanel(new BorderLayout(6, 0));
        codeStatusRow.setOpaque(false);
        codeStatusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        codeStatusRow.add(lblCode, BorderLayout.WEST);
        codeStatusRow.add(statusBadge, BorderLayout.EAST);

        infoStack.add(codeStatusRow);
        infoStack.add(Box.createVerticalStrut(2));
        infoStack.add(lblName);
        infoStack.add(Box.createVerticalStrut(6));
        infoStack.add(badgeSpec);
        topRow.add(infoStack, BorderLayout.CENTER);

        card.add(topRow, BorderLayout.NORTH);

        // PHẦN DƯỚI: SĐT + Ca trực thật từ CSDL + Nút Sửa/Xóa
        JPanel bottomSection = new JPanel(new BorderLayout(0, 8));
        bottomSection.setOpaque(false);
        bottomSection.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(241, 245, 249)),
                new EmptyBorder(10, 0, 0, 0)
        ));

        JPanel details = new JPanel(new GridLayout(2, 1, 0, 4));
        details.setOpaque(false);
        JLabel lblPhone = new JLabel("Liên hệ: " + phone);
        lblPhone.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPhone.setForeground(UIStyle.TEXT_DARK);

        JLabel lblShift = new JLabel("Ca trực:  " + shift);
        lblShift.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblShift.setForeground(UIStyle.TEXT_DARK);

        details.add(lblPhone);
        details.add(lblShift);
        bottomSection.add(details, BorderLayout.CENTER);

        JPanel cardActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        cardActions.setOpaque(false);

        JButton btnEdit = new JButton("Sửa");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEdit.setForeground(UIStyle.PRIMARY_BLUE);
        btnEdit.setBackground(new Color(240, 249, 255));
        btnEdit.setBorder(new EmptyBorder(4, 10, 4, 10));
        btnEdit.setFocusPainted(false);
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEdit.addActionListener(e -> openDoctorModal(id, name, spec, phone, shift, status));

        JButton btnDel = new JButton("Xóa");
        btnDel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDel.setForeground(new Color(185, 28, 28));
        btnDel.setBackground(new Color(254, 226, 226));
        btnDel.setBorder(new EmptyBorder(4, 10, 4, 10));
        btnDel.setFocusPainted(false);
        btnDel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDel.addActionListener(e -> deleteDoctor(id, name));

        cardActions.add(btnEdit);
        cardActions.add(btnDel);
        bottomSection.add(cardActions, BorderLayout.EAST);

        card.add(bottomSection, BorderLayout.SOUTH);
        return card;
    }

    private String getNextDoctorCode() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return getNextDoctorCode(conn);
        } catch (SQLException ex) {
            return "Sẽ cấp khi lưu";
        }
    }

    private String getNextDoctorCode(Connection conn) throws SQLException {
        String sql = "SELECT ISNULL(MAX(TRY_CONVERT(INT, SUBSTRING(doctor_id, 3, 8))), 0) + 1 "
                   + "FROM Doctors WITH (TABLOCKX, HOLDLOCK) "
                   + "WHERE doctor_id LIKE 'BS%' "
                   + "AND TRY_CONVERT(INT, SUBSTRING(doctor_id, 3, 8)) IS NOT NULL";
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            if (!rs.next()) throw new SQLException("Không tạo được mã bác sĩ mới.");
            int nextId = rs.getInt(1);
            if (nextId > 99_999_999) throw new SQLException("Đã vượt quá số mã bác sĩ BS tối đa.");
            return String.format(java.util.Locale.ROOT, "BS%03d", nextId);
        }
    }

    // Modal Thêm / Sửa Bác sĩ thiết kế y hệt ảnh mẫu
    private void openDoctorModal(String doctorId, String oldName, String oldSpec, String oldPhone, String oldShift, String oldStatus) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                doctorId == null ? "Thêm Bác sĩ mới" : "Cập nhật thông tin Bác sĩ", true);
        dialog.setUndecorated(true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(UIStyle.PRIMARY_BLUE, 2));

        // Header
        JPanel modalHeader = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UIStyle.PRIMARY_BLUE,
                        getWidth(), 0, UIStyle.PRIMARY_TEAL));
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() + 12, 18, 18);
                g2.dispose();
            }
        };
        modalHeader.setOpaque(false);
        modalHeader.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.MatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 90)),
                new EmptyBorder(18, 22, 18, 16)
        ));
        JLabel lblTitle = new JLabel(doctorId == null ? "Thêm Bác sĩ mới" : "Cập nhật thông tin Bác sĩ");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setPreferredSize(new Dimension(30, 30));
        btnClose.addActionListener(e -> dialog.dispose());
        modalHeader.add(lblTitle, BorderLayout.WEST);
        modalHeader.add(btnClose, BorderLayout.EAST);
        dialog.add(modalHeader, BorderLayout.NORTH);

        // Body
        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setBackground(Color.WHITE);
        formBody.setBorder(new EmptyBorder(18, 22, 16, 22));

        JTextField txtCode = UIStyle.createPlaceholderField("");
        txtCode.setText(doctorId == null ? getNextDoctorCode() : doctorId);
        txtCode.setEditable(false);
        txtCode.setBackground(new Color(248, 250, 252));
        txtCode.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JComboBox<String> cbSpec = new JComboBox<>(new String[]{"Nội tổng quát", "Tim mạch", "Nhi khoa", "Tai Mũi Họng", 
        "Ngoại khoa", "Xương Khớp", "Thần Kinh", "Phụ Sản", "Cấp Cứu", "Phẫu Thuật"});
        cbSpec.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbSpec.setBackground(Color.WHITE);
        if (oldSpec != null && !oldSpec.isEmpty()) cbSpec.setSelectedItem(oldSpec);

        JTextField txtName = UIStyle.createPlaceholderField("VD: BS. Nguyễn Quang Huy");
        txtName.setText(oldName);

        JTextField txtPhone = UIStyle.createPlaceholderField("09xxxxxxxx");
        txtPhone.setText(oldPhone);

        JComboBox<String> cbShift = new JComboBox<>(new String[]{
                "Sáng (07:00 - 12:00)", "Chiều (13:30 - 17:30)", "Tối (18:00 - 22:00)"
        });
        cbShift.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbShift.setBackground(Color.WHITE);
        if (oldShift != null && !oldShift.isEmpty()) cbShift.setSelectedItem(oldShift);

        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Đang trực", "Nghỉ"});
        cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbStatus.setBackground(Color.WHITE);
        if (oldStatus != null && !oldStatus.isEmpty()) cbStatus.setSelectedItem(oldStatus);

        // Hàng 1: Mã Bác sĩ & Chuyên khoa
        formBody.add(createTwoColRow("Mã Bác sĩ", txtCode, "Chuyên khoa", cbSpec));
        formBody.add(Box.createVerticalStrut(12));

        // Hàng 2: Họ và Tên Bác sĩ (*)
        formBody.add(createSingleColRow("Họ và Tên Bác sĩ (*)", txtName));
        formBody.add(Box.createVerticalStrut(12));

        // Hàng 3: Số điện thoại
        formBody.add(createSingleColRow("Số điện thoại", txtPhone));
        formBody.add(Box.createVerticalStrut(12));

        // Hàng 4: Ca trực & Trạng thái
        formBody.add(createTwoColRow("Ca trực", cbShift, "Trạng thái", cbStatus));

        dialog.add(formBody, BorderLayout.CENTER);

        // Footer
        JPanel modalFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        modalFooter.setBackground(Color.WHITE);
        modalFooter.setBorder(new javax.swing.border.MatteBorder(1, 0, 0, 0, UIStyle.BORDER_COLOR));

        JButton btnCancel = UIStyle.createButton("Hủy", Color.WHITE, UIStyle.TEXT_MUTED);
        btnCancel.addActionListener(e -> dialog.dispose());

        JButton btnSave = UIStyle.createButton(doctorId == null ? "Thêm bác sĩ" : "Lưu thay đổi", UIStyle.PRIMARY_TEAL, Color.WHITE);
        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String spec = cbSpec.getSelectedItem().toString();
            String phone = txtPhone.getText().trim();
            String shift = cbShift.getSelectedItem().toString();
            String status = cbStatus.getSelectedItem().toString();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập Họ và Tên Bác sĩ!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (name.length() > 200 || phone.length() > 15) {
                JOptionPane.showMessageDialog(dialog,
                        "Họ tên tối đa 200 ký tự và số điện thoại tối đa 15 ký tự.",
                        "Thông tin quá dài", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String savedDoctorId = doctorId;
            try (Connection conn = DatabaseConnection.getConnection()) {
                if (doctorId == null) {
                    conn.setAutoCommit(false);
                    try {
                        savedDoctorId = getNextDoctorCode(conn);
                        String sql = "INSERT INTO Doctors "
                                + "(doctor_id, full_name, specialty, phone, shift, status) VALUES (?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement ps = conn.prepareStatement(sql)) {
                            ps.setString(1, savedDoctorId);
                            ps.setString(2, name);
                            ps.setString(3, spec);
                            ps.setString(4, phone);
                            ps.setString(5, shift);
                            ps.setString(6, status);
                            ps.executeUpdate();
                        }
                        conn.commit();
                    } catch (Exception ex) {
                        conn.rollback();
                        throw ex;
                    } finally {
                        conn.setAutoCommit(true);
                    }
                } else {
                    String sql = "UPDATE Doctors SET full_name=?, specialty=?, phone=?, shift=?, status=? WHERE doctor_id=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, name);
                        ps.setString(2, spec);
                        ps.setString(3, phone);
                        ps.setString(4, shift);
                        ps.setString(5, status);
                        ps.setString(6, doctorId);
                        ps.executeUpdate();
                    }
                }

                dialog.dispose();
                loadData();
                if (doctorId == null) {
                    JOptionPane.showMessageDialog(this, "Đã thêm bác sĩ. Mã bác sĩ: " + savedDoctorId);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi lưu thông tin bác sĩ: " + ex.getMessage());
            }
        });

        modalFooter.add(btnCancel);
        modalFooter.add(btnSave);
        dialog.add(modalFooter, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        UIStyle.applyRoundedDialog(dialog, 500, 490, 18);
        dialog.setLocationRelativeTo(this);
        UIStyle.applyModalDimOverlay(SwingUtilities.getWindowAncestor(this), dialog);
        dialog.setVisible(true);
    }

    private JPanel createTwoColRow(String label1, JComponent comp1, String label2, JComponent comp2) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(460, 64));
        row.add(createSingleColRow(label1, comp1));
        row.add(createSingleColRow(label2, comp2));
        return row;
    }

    private JPanel createSingleColRow(String labelText, JComponent comp) {
        JPanel col = new JPanel(new BorderLayout(0, 5));
        col.setOpaque(false);
        col.setMaximumSize(new Dimension(460, 64));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        col.add(lbl, BorderLayout.NORTH);
        col.add(comp, BorderLayout.CENTER);
        return col;
    }

    private void deleteDoctor(String id, String name) {
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa bác sĩ: " + name + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM Doctors WHERE doctor_id=?")) {
                ps.setString(1, id);
                ps.executeUpdate();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Không thể xóa bác sĩ đang có lịch khám hoặc hồ sơ bệnh án!");
            }
        }
    }

    private static class ResponsiveDoctorGrid extends JPanel implements Scrollable {
        private ResponsiveDoctorGrid() {
            super(new GridLayout(0, 3, 18, 18));
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(24, visibleRect.height - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
