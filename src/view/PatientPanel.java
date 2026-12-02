package view;

import config.DatabaseConnection;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PatientPanel extends JPanel {
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private MainFrame mainFrame;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    public PatientPanel(MainFrame mainFrame) {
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
        JLabel lblTitle = new JLabel("Quản lý Hồ sơ Bệnh nhân");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);
        JLabel lblSub = new JLabel("Tra cứu, tiếp nhận mới và cập nhật thông tin hành chính bệnh nhân");
        lblSub.setFont(UIStyle.FONT_SUBTITLE);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);
        JButton btnAdd = UIStyle.createButton("+ Thêm bệnh nhân", UIStyle.PRIMARY_BLUE, Color.WHITE);
        JButton btnEdit = UIStyle.createButton("Sửa thông tin", new Color(231, 235, 249), UIStyle.TEXT_DARK);
        JButton btnDelete = UIStyle.createButton("Xóa", new Color(254, 226, 226), new Color(185, 28, 28));

        btnAdd.addActionListener(e -> openPatientDialog(null));
        btnEdit.addActionListener(e -> editSelectedPatient());
        btnDelete.addActionListener(e -> deleteSelectedPatient());

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainCard() {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Thanh tìm kiếm bên trong Card
        JPanel filterBar = new JPanel(new BorderLayout(12, 0));
        filterBar.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(360, 38));
        txtSearch.setFont(UIStyle.FONT_REGULAR);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIStyle.BORDER_COLOR),
            new EmptyBorder(5, 12, 5, 12)
        ));
        txtSearch.addActionListener(e -> searchKeyword(txtSearch.getText().trim()));

        JButton btnSearch = UIStyle.createButton("Tìm kiếm", UIStyle.PRIMARY_TEAL, Color.WHITE);
        btnSearch.addActionListener(e -> searchKeyword(txtSearch.getText().trim()));

        JButton btnReset = UIStyle.createButton("Làm mới", new Color(241, 245, 249), UIStyle.TEXT_DARK);
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadData(); });

        JPanel leftSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftSearch.setOpaque(false);
        leftSearch.add(new JLabel("Tìm theo tên / SĐT:"));
        leftSearch.add(txtSearch);
        leftSearch.add(btnSearch);
        leftSearch.add(btnReset);
        filterBar.add(leftSearch, BorderLayout.WEST);

        card.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "MÃ BN", "HỌ VÀ TÊN", "NGÀY SINH", "GIỚI TÍNH", "SỐ ĐIỆN THOẠI", "ĐỊA CHỈ", "TRẠNG THÁI"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable(table);

        // Ẩn cột ID gốc (index 0)
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(50);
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

        // Cột 1: Mã BN màu xanh đậm + căn giữa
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

        // Cột 7: Trạng thái căn giữa
        t.getColumnModel().getColumn(7).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 11));
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            cell.add(UIStyle.createBadge("Đang theo dõi", new Color(224, 242, 254), new Color(2, 132, 199)));
            return cell;
        });
    }

    public void loadData() {
        searchKeyword("");
    }

    public void searchKeyword(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT patient_id, full_name, dob, gender, phone, address FROM Patients " +
                     "WHERE full_name LIKE ? OR phone LIKE ? ORDER BY patient_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String id = rs.getString("patient_id");
                tableModel.addRow(new Object[]{
                    id,
                    id,
                    rs.getString("full_name"),
                    formatDisplayDate(rs.getDate("dob")),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("address"),
                    "Đang theo dõi"
                });
            }
            if (mainFrame != null) mainFrame.updateSidebarCounts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generateNextPatientId(Connection conn) throws SQLException {
        String sql = "SELECT ISNULL(MAX(TRY_CONVERT(INT, SUBSTRING(patient_id, 3, 8))), 0) + 1 "
                   + "FROM Patients WITH (TABLOCKX, HOLDLOCK) "
                   + "WHERE patient_id LIKE 'BN%' "
                   + "AND TRY_CONVERT(INT, SUBSTRING(patient_id, 3, 8)) IS NOT NULL";
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            if (!rs.next()) {
                throw new SQLException("Không tạo được mã bệnh nhân mới.");
            }
            int nextId = rs.getInt(1);
            if (nextId > 99_999_999) {
                throw new SQLException("Đã vượt quá số mã bệnh nhân BN tối đa.");
            }
            return String.format(java.util.Locale.ROOT, "BN%03d", nextId);
        }
    }

    private void openPatientDialog(String patientId) {
        String title = patientId == null ? "Thêm Bệnh nhân mới" : "Cập nhật hồ sơ bệnh nhân";
        String displayedPatientId = patientId;
        if (patientId == null) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                displayedPatientId = generateNextPatientId(conn);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Không lấy được mã bệnh nhân: " + ex.getMessage());
                return;
            }
        }

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JTextField txtPatientId = new JTextField(displayedPatientId);
        JTextField txtName = createPatientTextField("VD: Nguyễn Văn Minh");
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        JTextField txtDob = createPatientTextField("VD: 1995-05-15");
        JTextField txtPhone = createPatientTextField("09xxxxxxxx");
        JTextField txtAddress = createPatientTextField("VD: TP. Ninh Bình, Ninh Bình");

        stylePatientTextField(txtPatientId);
        stylePatientTextField(txtName);
        stylePatientTextField(txtDob);
        stylePatientTextField(txtPhone);
        stylePatientTextField(txtAddress);
        txtPatientId.setEditable(false);
        txtPatientId.setBackground(new Color(248, 250, 252));
        txtPatientId.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cbGender.setPreferredSize(new Dimension(220, 42));
        UIStyle.styleRoundedComboBox(cbGender);

        if (patientId != null) {
            int row = table.getSelectedRow();
            txtPatientId.setText(tableValue(row, 0));
            txtName.setText(tableValue(row, 2));
            txtDob.setText(formatInputDate(tableValue(row, 3)));
            cbGender.setSelectedItem(tableValue(row, 4));
            txtPhone.setText(tableValue(row, 5));
            txtAddress.setText(tableValue(row, 6));
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header Modal
        JPanel header = new JPanel(new BorderLayout()) {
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
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 90)),
            new EmptyBorder(18, 24, 18, 20)));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setPreferredSize(new Dimension(32, 32));
        btnClose.addActionListener(e -> dialog.dispose());
        header.add(lblTitle, BorderLayout.WEST);
        header.add(btnClose, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Body Form (khóa kích thước từng hàng để các ô cao bằng nhau và gọn gàng)
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBackground(Color.WHITE);
        fields.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel identityRow = new JPanel(new GridLayout(1, 2, 16, 0));
        identityRow.setOpaque(false);
        identityRow.setMaximumSize(new Dimension(520, 68));
        identityRow.setPreferredSize(new Dimension(520, 68));
        identityRow.add(createPatientField("Mã bệnh nhân (*)", txtPatientId));
        identityRow.add(createPatientField("Họ và tên (*)", txtName));
        fields.add(identityRow);
        fields.add(Box.createVerticalStrut(14));

        JPanel personalRow = new JPanel(new GridLayout(1, 2, 16, 0));
        personalRow.setOpaque(false);
        personalRow.setMaximumSize(new Dimension(520, 68));
        personalRow.setPreferredSize(new Dimension(520, 68));
        personalRow.add(createPatientField("Giới tính", cbGender));
        personalRow.add(createPatientField("Ngày sinh (YYYY-MM-DD)", txtDob));
        fields.add(personalRow);
        fields.add(Box.createVerticalStrut(14));

        JPanel phoneRow = createPatientField("Số điện thoại (*)", txtPhone);
        phoneRow.setMaximumSize(new Dimension(520, 68));
        phoneRow.setPreferredSize(new Dimension(520, 68));
        fields.add(phoneRow);
        fields.add(Box.createVerticalStrut(14));

        JPanel addrRow = createPatientField("Địa chỉ", txtAddress);
        addrRow.setMaximumSize(new Dimension(520, 68));
        addrRow.setPreferredSize(new Dimension(520, 68));
        fields.add(addrRow);

        root.add(fields, BorderLayout.CENTER);

        // Footer Modal
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_COLOR),
            new EmptyBorder(0, 14, 0, 14)));
        JButton btnCancel = UIStyle.createButton("Hủy", Color.WHITE, UIStyle.TEXT_MUTED);
        JButton btnSave = UIStyle.createButton(
            patientId == null ? "Lưu thông tin" : "Lưu thay đổi", UIStyle.PRIMARY_BLUE, Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(90, 42));
        btnSave.setPreferredSize(new Dimension(150, 42));
        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String fullName = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String dobText = txtDob.getText().trim();
            if (fullName.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập họ tên và số điện thoại.");
                return;
            }
            try {
                Date dob = dobText.isEmpty() ? null : Date.valueOf(dobText);
                String newPatientId = null;
                try (Connection conn = DatabaseConnection.getConnection()) {
                    if (patientId == null) {
                        conn.setAutoCommit(false);
                        try {
                            newPatientId = generateNextPatientId(conn);
                            String sql = "INSERT INTO Patients "
                                + "(patient_id, full_name, dob, gender, phone, address) VALUES (?, ?, ?, ?, ?, ?)";
                            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                                ps.setString(1, newPatientId);
                                ps.setString(2, fullName);
                                if (dob == null) ps.setNull(3, Types.DATE); else ps.setDate(3, dob);
                                ps.setString(4, cbGender.getSelectedItem().toString());
                                ps.setString(5, phone);
                                ps.setString(6, txtAddress.getText().trim());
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
                        String sql = "UPDATE Patients SET full_name=?, dob=?, gender=?, phone=?, address=? "
                                   + "WHERE patient_id=?";
                        try (PreparedStatement ps = conn.prepareStatement(sql)) {
                            ps.setString(1, fullName);
                            if (dob == null) ps.setNull(2, Types.DATE); else ps.setDate(2, dob);
                            ps.setString(3, cbGender.getSelectedItem().toString());
                            ps.setString(4, phone);
                            ps.setString(5, txtAddress.getText().trim());
                            ps.setString(6, patientId);
                            ps.executeUpdate();
                        }
                    }
                }
                loadData();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, patientId == null
                    ? "Đã thêm bệnh nhân mới. Mã bệnh nhân: " + newPatientId
                    : "Đã cập nhật hồ sơ bệnh nhân.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, "Ngày sinh phải đúng định dạng YYYY-MM-DD.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Không lưu được dữ liệu: " + ex.getMessage());
            }
        });

        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(UIStyle.PRIMARY_BLUE, 2));
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(root);
        UIStyle.applyRoundedDialog(dialog, 560, 470, 18);
        dialog.setLocationRelativeTo(this);
        UIStyle.applyModalDimOverlay(SwingUtilities.getWindowAncestor(this), dialog);
        SwingUtilities.invokeLater(txtName::requestFocusInWindow);
        dialog.setVisible(true);
    }

    public void showNewPatientForm() {
        openPatientDialog(null);
    }

    private JPanel createPatientField(String label, JComponent input) {
        JPanel field = new JPanel(new BorderLayout(0, 6));
        field.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        field.add(lbl, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        return field;
    }

    private void stylePatientTextField(JTextField field) {
        field.setFont(UIStyle.FONT_REGULAR);
        field.setPreferredSize(new Dimension(220, 42));
        field.setBorder(BorderFactory.createCompoundBorder(
            createPatientInputBorder(), new EmptyBorder(6, 12, 6, 12)));
    }

    private JTextField createPatientTextField(String placeholder) {
        return new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!getText().isEmpty()) return;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(new Color(148, 163, 184));
                FontMetrics metrics = g2.getFontMetrics();
                Insets insets = getInsets();
                int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        };
    }

    private javax.swing.border.Border createPatientInputBorder() {
        return new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component component, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(203, 213, 225));
                g2.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component component) {
                return new Insets(1, 1, 1, 1);
            }
        };
    }

    private String tableValue(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private String formatDisplayDate(Date date) {
        return date == null ? "" : date.toLocalDate().format(DISPLAY_DATE_FORMAT);
    }

    private String formatInputDate(String displayDate) {
        if (displayDate == null || displayDate.trim().isEmpty()) return "";
        try {
            return LocalDate.parse(displayDate.trim(), DISPLAY_DATE_FORMAT).toString();
        } catch (java.time.format.DateTimeParseException ignored) {
            return displayDate;
        }
    }

    private void editSelectedPatient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một bệnh nhân trên bảng để sửa!");
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        openPatientDialog(id);
    }

    private void deleteSelectedPatient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một bệnh nhân để xóa!");
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        String name = tableModel.getValueAt(row, 2).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa bệnh nhân: " + name + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM Patients WHERE patient_id=?")) {
                ps.setString(1, id);
                ps.executeUpdate();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Không thể xóa bệnh nhân đang có lịch khám/bệnh án!");
            }
        }
    }
}
