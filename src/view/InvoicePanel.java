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
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;

public class InvoicePanel extends JPanel {
    private MainFrame mainFrame;
    private JLabel lblTotalPaid;
    private JLabel lblTotalUnpaid;
    private JLabel lblTotalCount;

    private DefaultTableModel tableModel;
    private JTable table;
    private final DecimalFormat moneyFmt = new DecimalFormat("#,###");

    public InvoicePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 18));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(createKpiRow(), BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
        loadData();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý Viện phí & Hóa đơn");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);

        JLabel lblSub = new JLabel("Theo dõi công nợ khám chữa bệnh và thực hiện thu tiền trực tiếp");
        lblSub.setFont(UIStyle.FONT_SUBTITLE);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actions.setOpaque(false);

        JButton btnAdd = UIStyle.createButton("+ Lập hóa đơn mới", UIStyle.PRIMARY_TEAL, Color.WHITE);
        JButton btnCollect = UIStyle.createButton("Thu tiền", UIStyle.PRIMARY_BLUE, Color.WHITE);
        JButton btnExport = UIStyle.createButton("Xuất hóa đơn TXT", new Color(22, 163, 74), Color.WHITE);
        JButton btnDelete = UIStyle.createButton("Xóa", new Color(254, 226, 226), new Color(185, 28, 28));

        btnAdd.addActionListener(e -> openCreateInvoiceDialog());
        btnCollect.addActionListener(e -> collectPayment());
        btnExport.addActionListener(e -> exportSelectedInvoice());
        btnDelete.addActionListener(e -> deleteSelectedInvoice());

        actions.add(btnAdd);
        actions.add(btnCollect);
        actions.add(btnExport);
        actions.add(btnDelete);
        header.add(actions, BorderLayout.EAST);

        return header;
    }

    private JPanel createKpiRow() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 18, 0));
        grid.setOpaque(false);

        lblTotalPaid = new JLabel("0 đ");
        grid.add(createStatCard("TỔNG ĐÃ THU (VNĐ)", lblTotalPaid, new Color(22, 163, 74)));

        lblTotalUnpaid = new JLabel("0 đ");
        grid.add(createStatCard("CHƯA THANH TOÁN (VNĐ)", lblTotalUnpaid, new Color(220, 38, 38)));

        lblTotalCount = new JLabel("0");
        grid.add(createStatCard("TỔNG SỐ HÓA ĐƠN", lblTotalCount, UIStyle.TEXT_DARK));

        return grid;
    }

    private JPanel createStatCard(String title, JLabel lblValue, Color valColor) {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new GridLayout(2, 1, 0, 6));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(valColor);

        card.add(lblTitle);
        card.add(lblValue);
        return card;
    }

    private JPanel createTableCard() {
        UIStyle.CardPanel card = new UIStyle.CardPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        String[] cols = {"ID", "MÃ HĐ", "BỆNH NHÂN", "DỊCH VỤ KHÁM / ĐIỀU TRỊ", "NGÀY LẬP", "TỔNG TIỀN", "TRẠNG THÁI", "HÀNH ĐỘNG"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override
            public String getToolTipText(MouseEvent event) {
                int row = rowAtPoint(event.getPoint());
                int column = columnAtPoint(event.getPoint());
                if (row >= 0 && column == 3) {
                    Object value = getValueAt(row, column);
                    return value == null ? null : value.toString();
                }
                return super.getToolTipText(event);
            }
        };
        styleTable(table);

        // Ẩn cột ID gốc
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

        // Căn giữa toàn bộ tiêu đề và các ô
        UIStyle.applyCenterAlignment(t);

        // Cột 1: Mã HĐ in đậm
        t.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setForeground(UIStyle.TEXT_DARK);
                return lbl;
            }
        });

        // Cột 2: Bệnh nhân 2 dòng căn giữa (Tên BN + Mã BN)
        t.getColumnModel().getColumn(2).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new GridLayout(2, 1, 0, 2));
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            cell.setBorder(new EmptyBorder(6, 8, 6, 8));

            String[] parts = (val != null ? val.toString() : "").split("\\|");
            JLabel lblName = new JLabel(parts.length > 0 ? parts[0] : "", SwingConstants.CENTER);
            lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblName.setForeground(UIStyle.TEXT_DARK);

            JLabel lblCode = new JLabel(parts.length > 1 ? parts[1] : "", SwingConstants.CENTER);
            lblCode.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblCode.setForeground(UIStyle.TEXT_MUTED);

            cell.add(lblName);
            cell.add(lblCode);
            return cell;
        });
        t.getColumnModel().getColumn(2).setPreferredWidth(220);
        t.getColumnModel().getColumn(2).setMinWidth(170);

        // Dịch vụ dài tự xuống dòng; chiều cao hàng được cập nhật theo bề rộng cột.
        t.getColumnModel().getColumn(3).setPreferredWidth(220);
        t.getColumnModel().getColumn(3).setMinWidth(135);
        t.getColumnModel().getColumn(3).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JTextArea cell = new JTextArea(val == null ? "" : val.toString());
            cell.setFont(tbl.getFont());
            cell.setLineWrap(true);
            cell.setWrapStyleWord(true);
            cell.setOpaque(true);
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            cell.setForeground(isSel ? tbl.getSelectionForeground() : UIStyle.TEXT_DARK);
            cell.setBorder(new EmptyBorder(6, 10, 6, 10));
            return cell;
        });
        t.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateServiceRowHeights();
            }
        });

        // Cột 5: Tổng tiền in đậm
        t.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setForeground(UIStyle.TEXT_DARK);
                return lbl;
            }
        });

        // Cột 6: Trạng thái Badge màu căn giữa
        t.getColumnModel().getColumn(6).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 13));
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            String st = val != null ? val.toString() : "";
            JLabel badge = st.contains("Đã thanh toán")
                    ? UIStyle.createBadge(st, new Color(220, 252, 231), new Color(22, 163, 74))
                    : UIStyle.createBadge(st, new Color(254, 226, 226), new Color(220, 38, 38));
            cell.add(badge);
            return cell;
        });

        // Cột 7: Hành động căn giữa
        t.getColumnModel().getColumn(7).setCellRenderer((tbl, val, isSel, hasFocus, r, c) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
            cell.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            String st = tbl.getValueAt(r, 6).toString();
            if (st.contains("Đã thanh toán")) {
                JLabel lblDone = new JLabel("Đã thu");
                lblDone.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lblDone.setForeground(new Color(22, 163, 74));
                cell.add(lblDone);
            } else {
                JLabel btnTag = UIStyle.createBadge("Thu tiền", UIStyle.PRIMARY_TEAL, Color.WHITE);
                cell.add(btnTag);
            }
            return cell;
        });
    }

    private void updateServiceRowHeights() {
        if (table == null || tableModel == null || table.getColumnCount() <= 3) return;
        int serviceColumn = table.convertColumnIndexToView(3);
        if (serviceColumn < 0) return;
        int textWidth = Math.max(100, table.getColumnModel().getColumn(serviceColumn).getWidth() - 20);

        for (int row = 0; row < table.getRowCount(); row++) {
            Object value = table.getValueAt(row, serviceColumn);
            JTextArea measurement = new JTextArea(value == null ? "" : value.toString());
            measurement.setFont(table.getFont());
            measurement.setLineWrap(true);
            measurement.setWrapStyleWord(true);
            measurement.setSize(textWidth, Short.MAX_VALUE);
            int height = measurement.getPreferredSize().height + 12;
            table.setRowHeight(row, Math.max(54, Math.min(144, height)));
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        long totalPaid = 0;
        long totalUnpaid = 0;
        int count = 0;

        String sql = "SELECT i.invoice_id, p.patient_id, p.full_name, i.service_details, " +
                     "CONVERT(VARCHAR(10), i.created_date, 103) AS fmt_date, i.total_amount, i.status " +
                     "FROM Invoices i JOIN Patients p ON i.patient_id = p.patient_id " +
                     "ORDER BY i.invoice_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("invoice_id");
                String rawPid = rs.getString("patient_id");
                String fmtPid = (rawPid != null && rawPid.startsWith("BN"))
                        ? rawPid
                        : String.format("BN%03d", Integer.parseInt(rawPid));
                long amount = rs.getLong("total_amount");
                String status = rs.getString("status");

                if (status.contains("Đã thanh toán")) totalPaid += amount;
                else totalUnpaid += amount;
                count++;

                tableModel.addRow(new Object[]{
                    id,
                    String.format("HD%03d", id),
                    rs.getString("full_name") + "|" + fmtPid,
                    rs.getString("service_details"),
                    rs.getString("fmt_date"),
                    moneyFmt.format(amount) + " đ",
                    status,
                    ""
                });
            }
            updateServiceRowHeights();
            lblTotalPaid.setText(moneyFmt.format(totalPaid) + " đ");
            lblTotalUnpaid.setText(moneyFmt.format(totalUnpaid) + " đ");
            lblTotalCount.setText(String.valueOf(count));

            if (mainFrame != null) mainFrame.updateSidebarCounts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void exportSelectedInvoice() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xuất.");
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);
        String invoiceCode = String.valueOf(tableModel.getValueAt(row, 1));
        String[] patientParts = String.valueOf(tableModel.getValueAt(row, 2)).split("\\|", 2);
        String patientName = patientParts.length > 0 ? patientParts[0].trim() : "";
        String patientCode = patientParts.length > 1 ? patientParts[1].trim() : "";
        String services = String.valueOf(tableModel.getValueAt(row, 3));
        String date = String.valueOf(tableModel.getValueAt(row, 4));
        String amount = String.valueOf(tableModel.getValueAt(row, 5));
        String status = String.valueOf(tableModel.getValueAt(row, 6));

        String content = new StringBuilder()
            .append("HÓA ĐƠN VIỆN PHÍ\n")
            .append("========================================\n")
            .append("Mã hóa đơn: ").append(invoiceCode).append('\n')
            .append("Mã bệnh nhân: ").append(patientCode).append('\n')
            .append("Họ và tên: ").append(patientName).append('\n')
            .append("Dịch vụ khám / điều trị: ").append(services).append('\n')
            .append("Ngày lập: ").append(date).append('\n')
            .append("Tổng tiền: ").append(amount).append('\n')
            .append("Trạng thái: ").append(status).append('\n')
            .toString();
        UIStyle.showTextPreview(this, "Hóa đơn " + invoiceCode, content,
                () -> saveInvoiceText(invoiceCode, content));
    }

    private void saveInvoiceText(String invoiceCode, String content) {
        File outputFile = UIStyle.showTextSaveDialog(this, "hóa đơn", "HoaDon_" + invoiceCode + ".txt");
        if (outputFile == null) {
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(content);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Không xuất được hóa đơn: " + ex.getMessage(),
                    "Lỗi xuất hóa đơn", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Đã xuất hóa đơn ra tệp:\n" + outputFile.getAbsolutePath());
    }

    private void openCreateInvoiceDialog() {
        Map<String, String> patientMap = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(
                     "SELECT patient_id, full_name FROM Patients ORDER BY patient_id ASC")) {
            while (rs.next()) {
                String rawPid = rs.getString("patient_id");
                String fmtPid = (rawPid != null && rawPid.startsWith("BN"))
                        ? rawPid
                        : String.format("BN%03d", Integer.parseInt(rawPid));
                patientMap.put(fmtPid + " - " + rs.getString("full_name"), rawPid);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách bệnh nhân: " + e.getMessage());
            return;
        }

        if (patientMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có bệnh nhân nào trong hệ thống!");
            return;
        }

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this), "Lập Hóa đơn Viện phí", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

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

        // 1. Header xanh chuyển sắc đồng bộ với các form khác
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UIStyle.PRIMARY_BLUE,
                        getWidth(), 0, UIStyle.PRIMARY_TEAL));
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

        JLabel iconBadge = new JLabel("🧾", SwingConstants.CENTER) {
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
        iconBadge.setPreferredSize(new Dimension(36, 36));
        iconBadge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 17));

        JLabel lblTitle = new JLabel("Lập Hóa đơn Viện phí");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleGroup.setOpaque(false);
        titleGroup.add(iconBadge);
        titleGroup.add(lblTitle);

        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.setPreferredSize(new Dimension(30, 30));
        btnClose.addActionListener(e -> dialog.dispose());

        header.add(titleGroup, BorderLayout.WEST);
        header.add(btnClose, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // 2. BODY FORM (3 trường chuẩn theo giao diện mẫu)
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBackground(Color.WHITE);
        fields.setBorder(new EmptyBorder(18, 22, 18, 22));

        JComboBox<String> cbPatient = new JComboBox<>(patientMap.keySet().toArray(new String[0]));
        cbPatient.setPreferredSize(new Dimension(415, 40));
        UIStyle.styleRoundedComboBox(cbPatient);

        JTextField txtServices = createInvoiceTextField("VD: Khám Nội tổng quát + Xét nghiệm máu");
        JTextField txtAmount = createInvoiceTextField("VD: 450000");

        fields.add(createInvoiceField("Bệnh nhân (*)", cbPatient));
        fields.add(Box.createVerticalStrut(14));
        fields.add(createInvoiceField("Dịch vụ khám / Điều trị (*)", txtServices));
        fields.add(Box.createVerticalStrut(14));
        fields.add(createInvoiceField("Tổng tiền (VNĐ) (*)", txtAmount));

        root.add(fields, BorderLayout.CENTER);

        // 3. FOOTER MODAL
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(1, -10, getWidth() - 2, getHeight() + 9, 18, 18);
                g2.dispose();
            }
        };
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, UIStyle.BORDER_COLOR),
            new EmptyBorder(0, 12, 0, 12)));

        JButton btnCancel = UIStyle.createButton("Hủy", Color.WHITE, new Color(71, 85, 105));
        JButton btnCreate = UIStyle.createButton("Tạo hóa đơn", UIStyle.PRIMARY_TEAL, Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(80, 38));
        btnCreate.setPreferredSize(new Dimension(135, 38));
        footer.add(btnCancel);
        footer.add(btnCreate);
        root.add(footer, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnCreate.addActionListener(e -> {
            String services = txtServices.getText().trim();
            String amountStr = txtAmount.getText().trim().replace(",", "").replace(".", "");
            if (services.isEmpty() || amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập đầy đủ Dịch vụ khám và Tổng tiền!");
                return;
            }
            try {
                long amount = Long.parseLong(amountStr);
                if (amount <= 0) throw new NumberFormatException();

                String pId = patientMap.get(cbPatient.getSelectedItem().toString());
                String sql = "INSERT INTO Invoices (patient_id, service_details, total_amount, status, created_date) "
                           + "VALUES (?, ?, ?, N'Chưa thanh toán', GETDATE())";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, pId);
                    ps.setString(2, services);
                    ps.setLong(3, amount);
                    ps.executeUpdate();
                    loadData();
                    dialog.dispose();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dialog, "Số tiền không hợp lệ! Vui lòng chỉ nhập số (VD: 450000).");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi lập hóa đơn: " + ex.getMessage());
            }
        });

        dialog.getRootPane().setDefaultButton(btnCreate);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(UIStyle.PRIMARY_BLUE, 2));
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(root);
        UIStyle.applyRoundedDialog(dialog, 500, 430, 18);
        dialog.setLocationRelativeTo(this);
        UIStyle.applyModalDimOverlay(SwingUtilities.getWindowAncestor(this), dialog);
        SwingUtilities.invokeLater(txtServices::requestFocusInWindow);
        dialog.setVisible(true);
    }

    private JTextField createInvoiceTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(getFont());
                    g2.setColor(new Color(148, 163, 184));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, getInsets().left, y);
                    g2.dispose();
                }
            }
        };
        field.setFont(UIStyle.FONT_REGULAR);
        field.setForeground(UIStyle.TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(415, 40));
        field.setBorder(UIStyle.createFocusRoundedBorder(field, 10, 6, 12));
        return field;
    }

    private JPanel createInvoiceField(String labelText, JComponent comp) {
        JPanel col = new JPanel(new BorderLayout(0, 6));
        col.setOpaque(false);
        col.setMaximumSize(new Dimension(415, 64));
        col.setPreferredSize(new Dimension(415, 64));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        col.add(lbl, BorderLayout.NORTH);
        col.add(comp, BorderLayout.CENTER);
        return col;
    }

    private void collectPayment() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn trên bảng để thu tiền!");
            return;
        }
        String status = tableModel.getValueAt(row, 6).toString();
        if (status.contains("Đã thanh toán")) {
            JOptionPane.showMessageDialog(this, "Hóa đơn này đã được thanh toán trước đó!");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String maHD = tableModel.getValueAt(row, 1).toString();
        String amount = tableModel.getValueAt(row, 5).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận thu đủ " + amount + " cho hóa đơn " + maHD + "?",
                "Xác nhận thanh toán", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE Invoices SET status = N'Đã thanh toán' WHERE invoice_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi cập nhật thanh toán: " + ex.getMessage());
            }
        }
    }

    private void deleteSelectedInvoice() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xóa!");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Xác nhận xóa hóa đơn " + tableModel.getValueAt(row, 1) + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM Invoices WHERE invoice_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xóa hóa đơn: " + ex.getMessage());
            }
        }
    }
}
