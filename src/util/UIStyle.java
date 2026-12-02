package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.Locale;

public class UIStyle {
    // Bảng màu chuẩn HMS
    public static final Color BG_MAIN = new Color(244, 247, 250);       // Nền xám nhạt
    public static final Color SIDEBAR_BG = Color.WHITE;
    public static final Color PRIMARY_BLUE = new Color(2, 132, 199);    // Xanh dương nút chính
    public static final Color PRIMARY_TEAL = new Color(13, 148, 136);   // Xanh ngọc logo & nút phụ
    public static final Color ACTIVE_BG = new Color(240, 249, 255);     // Nền menu đang chọn
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER_COLOR = new Color(226, 232, 240);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    // Panel bo góc nền trắng có viền mảnh (dùng cho Card KPI, Bảng, Card Bác sĩ)
    public static class CardPanel extends JPanel {
        private int radius = 14;

        public CardPanel() {
            setOpaque(false);
            setBackground(Color.WHITE);
        }

        public CardPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(BORDER_COLOR);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Nút bấm bo góc hiện đại
    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static JTextField createPlaceholderField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!getText().isEmpty() || isFocusOwner()) return;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(getFont());
                Insets insets = getInsets();
                FontMetrics metrics = g2.getFontMetrics();
                int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setPreferredSize(new Dimension(220, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        return field;
    }

    public static void styleRoundedComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(FONT_REGULAR);
        comboBox.setForeground(TEXT_DARK);
        comboBox.setBackground(Color.WHITE);
        comboBox.setFocusable(true);
        comboBox.setBorder(createFocusRoundedBorder(comboBox, 12, 6, 10));
        for (Component child : comboBox.getComponents()) {
            if (child instanceof AbstractButton) {
                ((AbstractButton) child).setBorder(BorderFactory.createEmptyBorder());
            }
        }
    }

    public static javax.swing.border.Border createFocusRoundedBorder(
            JComponent component, int radius, int paddingVertical, int paddingHorizontal) {
        javax.swing.border.Border outline = new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean focused = c.hasFocus()
                        || (c instanceof JComboBox<?> && ((JComboBox<?>) c).isPopupVisible());
                g2.setColor(focused ? PRIMARY_BLUE : new Color(203, 213, 225));
                g2.setStroke(new BasicStroke(focused ? 1.5f : 1.0f));
                g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(1, 1, 1, 1);
            }
        };

        component.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                component.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                component.repaint();
            }
        });
        return BorderFactory.createCompoundBorder(outline,
                new EmptyBorder(paddingVertical, paddingHorizontal, paddingVertical, paddingHorizontal));
    }

    public static void applyRoundedDialog(JDialog dialog, int width, int height, int radius) {
        dialog.setUndecorated(true);
        dialog.setSize(width, height);
        try {
            dialog.setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, width, height, radius, radius));
        } catch (UnsupportedOperationException ignored) {
            // Window shaping is unavailable on some graphics environments.
        }
    }

    public static void showTextPreview(Component parent, String title, String content, Runnable onExport) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(203, 213, 225));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PRIMARY_BLUE, getWidth(), 0, PRIMARY_TEAL));
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() + 12, 18, 18);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSubtitle = new JLabel("Xem nội dung trước khi lưu thành tệp TXT");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(224, 242, 254));
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(lblTitle);
        heading.add(lblSubtitle);
        header.add(heading, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JTextArea text = new JTextArea(content);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.setForeground(TEXT_DARK);
        text.setBackground(new Color(248, 250, 252));
        text.setBorder(new EmptyBorder(14, 16, 14, 16));
        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scroll.getViewport().setBackground(new Color(248, 250, 252));

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 22, 18, 22));
        JLabel lblPreview = new JLabel("BẢN XEM TRƯỚC");
        lblPreview.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPreview.setForeground(PRIMARY_TEAL);
        body.add(lblPreview, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            new EmptyBorder(0, 12, 0, 12)));
        JButton btnClose = createButton("Đóng", new Color(241, 245, 249), TEXT_DARK);
        JButton btnExport = createButton("Xuất TXT", new Color(22, 163, 74), Color.WHITE);
        btnClose.setPreferredSize(new Dimension(96, 38));
        btnExport.setPreferredSize(new Dimension(120, 38));
        btnClose.addActionListener(e -> dialog.dispose());
        btnExport.addActionListener(e -> {
            dialog.dispose();
            SwingUtilities.invokeLater(onExport);
        });
        footer.add(btnClose);
        footer.add(btnExport);
        root.add(footer, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(btnExport);
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(root);
        applyRoundedDialog(dialog, 620, 520, 18);
        dialog.setLocationRelativeTo(parent);
        applyModalDimOverlay(owner, dialog);
        dialog.setVisible(true);
    }

    public static File showTextSaveDialog(Component parent, String documentTitle, String defaultFileName) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Lưu tệp TXT", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        File startDirectory = new File(System.getProperty("user.dir", ".")).getAbsoluteFile();
        JTextField folderField = new JTextField(startDirectory.getAbsolutePath());
        folderField.setEditable(false);
        folderField.setFont(FONT_REGULAR);
        folderField.setForeground(TEXT_DARK);
        folderField.setBackground(new Color(248, 250, 252));
        folderField.setBorder(createFocusRoundedBorder(folderField, 10, 6, 10));

        JTextField fileNameField = new JTextField(defaultFileName);
        fileNameField.setFont(FONT_REGULAR);
        fileNameField.setForeground(TEXT_DARK);
        fileNameField.setBorder(createFocusRoundedBorder(fileNameField, 10, 6, 10));

        JLabel lblError = new JLabel(" ");
        lblError.setFont(FONT_SMALL);
        lblError.setForeground(new Color(185, 28, 28));
        File[] chosenFile = {null};

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(203, 213, 225));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PRIMARY_BLUE, getWidth(), 0, PRIMARY_TEAL));
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() + 12, 18, 18);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(18, 22, 18, 22));
        JLabel lblTitle = new JLabel("Lưu " + documentTitle);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSubtitle = new JLabel("Chọn tên tệp và thư mục lưu trên máy tính");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(224, 242, 254));
        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(lblTitle);
        headerText.add(lblSubtitle);
        header.add(headerText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(22, 24, 18, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 7, 0);
        JLabel lblFile = new JLabel("Tên tệp");
        lblFile.setFont(FONT_BOLD);
        lblFile.setForeground(TEXT_DARK);
        form.add(lblFile, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        form.add(fileNameField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 7, 0);
        JLabel lblFolder = new JLabel("Thư mục lưu");
        lblFolder.setFont(FONT_BOLD);
        lblFolder.setForeground(TEXT_DARK);
        form.add(lblFolder, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 8, 8);
        form.add(folderField, gbc);

        JButton btnBrowse = createButton("Chọn thư mục", new Color(224, 242, 254), PRIMARY_BLUE);
        btnBrowse.setPreferredSize(new Dimension(132, 38));
        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(btnBrowse, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(lblError, gbc);
        root.add(form, BorderLayout.CENTER);

        btnBrowse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(new File(folderField.getText()));
            chooser.setDialogTitle("Chọn thư mục lưu tệp");
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.setAcceptAllFileFilterUsed(false);
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                folderField.setText(chooser.getSelectedFile().getAbsolutePath());
                lblError.setText(" ");
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            new EmptyBorder(0, 12, 0, 12)));
        JButton btnCancel = createButton("Hủy", new Color(241, 245, 249), TEXT_DARK);
        JButton btnSave = createButton("Lưu tệp TXT", new Color(22, 163, 74), Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(88, 38));
        btnSave.setPreferredSize(new Dimension(132, 38));
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            String name = fileNameField.getText().trim();
            File directory = new File(folderField.getText().trim());
            if (name.isEmpty()) {
                lblError.setText("Vui lòng nhập tên tệp.");
                fileNameField.requestFocusInWindow();
                return;
            }
            if (!directory.isDirectory() || !directory.canWrite()) {
                lblError.setText("Thư mục không tồn tại hoặc không thể ghi tệp.");
                return;
            }
            if (!name.toLowerCase(Locale.ROOT).endsWith(".txt")) {
                name += ".txt";
            }
            File target = new File(directory, name);
            if (target.exists()
                    && JOptionPane.showConfirmDialog(dialog, "Tệp đã tồn tại. Bạn có muốn ghi đè không?",
                            "Xác nhận ghi đè", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            chosenFile[0] = target;
            dialog.dispose();
        });
        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(btnSave);
        dialog.getRootPane().registerKeyboardAction(
            e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(root);
        applyRoundedDialog(dialog, 580, 340, 18);
        dialog.setLocationRelativeTo(parent);
        applyModalDimOverlay(owner, dialog);
        dialog.setVisible(true);
        return chosenFile[0];
    }

    public static void applyModalDimOverlay(Window owner, JDialog dialog) {
        if (!(owner instanceof RootPaneContainer ownerRoot)) return;

        Component previousGlassPane = ownerRoot.getGlassPane();
        boolean previousGlassPaneVisible = previousGlassPane.isVisible();
        JPanel dimOverlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(15, 23, 42, 105));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        dimOverlay.setOpaque(false);
        ownerRoot.setGlassPane(dimOverlay);
        dimOverlay.setVisible(true);

        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (ownerRoot.getGlassPane() == dimOverlay) {
                    ownerRoot.setGlassPane(previousGlassPane);
                    previousGlassPane.setVisible(previousGlassPaneVisible);
                }
            }
        });
    }

    // Nhãn trạng thái dạng viên thuốc (Pill Badge)
    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setForeground(fg);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setBorder(new EmptyBorder(4, 12, 4, 12));
        return lbl;
    }

    // Căn giữa toàn bộ tiêu đề cột và dữ liệu trong bảng
    public static void applyCenterAlignment(JTable table) {
        // 1. Căn giữa tiêu đề cột (TableHeader)
        javax.swing.table.JTableHeader header = table.getTableHeader();
        javax.swing.table.DefaultTableCellRenderer headerRenderer =
                (javax.swing.table.DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        // 2. Căn giữa mặc định cho tất cả các cột dữ liệu
        javax.swing.table.DefaultTableCellRenderer centerRenderer =
                new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // Renderer hiển thị 2 dòng căn giữa trong 1 ô bảng (Dòng 1: Tên bác sĩ đậm, Dòng 2: Chuyên khoa màu xanh)
    public static javax.swing.table.TableCellRenderer createDoctorSpecRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            JPanel cell = new JPanel(new GridLayout(2, 1, 0, 2));
            cell.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            cell.setBorder(new EmptyBorder(6, 8, 6, 8));

            String raw = value != null ? value.toString() : "";
            String[] parts = raw.split("\\|");
            String docName = parts.length > 0 ? parts[0].trim() : raw;
            String spec = parts.length > 1 ? parts[1].trim() : "";

            JLabel lblDoc = new JLabel(docName, SwingConstants.CENTER);
            lblDoc.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblDoc.setForeground(TEXT_DARK);

            JLabel lblSpec = new JLabel(spec, SwingConstants.CENTER);
            lblSpec.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblSpec.setForeground(PRIMARY_TEAL);

            cell.add(lblDoc);
            cell.add(lblSpec);
            return cell;
        };
    }  

    // Cho phép kéo thả chuột để di chuyển JDialog không viền (undecorated)
    public static void enableDialogDrag(JDialog dialog, JComponent dragHandle) {
        final Point[] clickOffset = {null};
        dragHandle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        dragHandle.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                clickOffset[0] = e.getPoint();
            }
        });
        dragHandle.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (clickOffset[0] != null) {
                    Point curr = e.getLocationOnScreen();
                    dialog.setLocation(curr.x - clickOffset[0].x, curr.y - clickOffset[0].y);
                }
            }
        });
    }
}
