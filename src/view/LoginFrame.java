package view;

import config.DatabaseConnection;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;

    public LoginFrame() {
        setTitle("Đăng nhập Hệ thống - HMS Hospital");
        setUndecorated(true);
        setSize(820, 480);
        setShape(new RoundRectangle2D.Double(0, 0, 820, 480, 22, 22));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        root.add(createLeftBrandPanel());
        root.add(createRightFormPanel());

        enableWindowDrag(root);
        setContentPane(root);
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private JPanel createLeftBrandPanel() {
        JPanel left = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(2, 132, 199), getWidth(), getHeight(), new Color(13, 148, 136));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth() + 20, getHeight(), 22, 22);
                g2.dispose();
            }
        };
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(36, 36, 36, 36));

        // Logo phía trên
        JPanel topBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topBrand.setOpaque(false);

        JLabel iconBox = new JLabel("🏥", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBox.setPreferredSize(new Dimension(46, 46));
        iconBox.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconBox.setForeground(Color.WHITE);

        JLabel lblBrand = new JLabel("HMS HOSPITAL");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setForeground(Color.WHITE);

        topBrand.add(iconBox);
        topBrand.add(lblBrand);
        left.add(topBrand, BorderLayout.NORTH);

        // Nội dung giới thiệu ở giữa
        JPanel centerInfo = new JPanel();
        centerInfo.setLayout(new BoxLayout(centerInfo, BoxLayout.Y_AXIS));
        centerInfo.setOpaque(false);
        centerInfo.setBorder(new EmptyBorder(40, 0, 0, 0));

        JLabel lblHeadline = new JLabel("<html>Hệ thống Quản lý<br>Bệnh viện Thông minh</html>");
        lblHeadline.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblHeadline.setForeground(Color.WHITE);

        JLabel lblDesc = new JLabel("<html><div style='line-height: 1.5;'>Điều phối lịch khám bệnh, quản lý hồ sơ bệnh nhân, đội ngũ bác sĩ và thanh toán viện phí tập trung, chính xác.</div></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(224, 242, 254));

        centerInfo.add(lblHeadline);
        centerInfo.add(Box.createVerticalStrut(14));
        centerInfo.add(lblDesc);
        left.add(centerInfo, BorderLayout.CENTER);

        // Chân trang bên trái
        JLabel lblFooter = new JLabel("Phiên bản 2.0 • Kết nối SQL Server Local");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooter.setForeground(new Color(186, 230, 253));
        left.add(lblFooter, BorderLayout.SOUTH);

        return left;
    }

    private JPanel createRightFormPanel() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(20, 36, 28, 36));

        // Nút đóng cửa sổ góc trên phải
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);
        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        btnClose.setForeground(new Color(148, 163, 184));
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));
        topBar.add(btnClose);
        right.add(topBar, BorderLayout.NORTH);

        // Form nhập tài khoản & mật khẩu
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel lblWelcome = new JLabel("Chào mừng trở lại!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(UIStyle.TEXT_DARK);
        lblWelcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Vui lòng đăng nhập để truy cập hệ thống quản trị");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(lblWelcome);
        form.add(Box.createVerticalStrut(4));
        form.add(lblSub);
        form.add(Box.createVerticalStrut(24));

        // Ô Tên đăng nhập
        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(51, 65, 85));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = createStyledTextField("admin");
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(lblUser);
        form.add(Box.createVerticalStrut(6));
        form.add(txtUsername);
        form.add(Box.createVerticalStrut(16));

        // Ô Mật khẩu kèm nút con mắt hiện/ẩn
        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(51, 65, 85));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel passWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(txtPassword != null && txtPassword.hasFocus() ? UIStyle.PRIMARY_BLUE : new Color(203, 213, 225));
                g2.setStroke(new BasicStroke(txtPassword != null && txtPassword.hasFocus() ? 1.5f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        passWrapper.setOpaque(false);
        passWrapper.setMaximumSize(new Dimension(340, 42));
        passWrapper.setPreferredSize(new Dimension(340, 42));
        passWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField("123456");
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setForeground(UIStyle.TEXT_DARK);
        txtPassword.setOpaque(false);
        txtPassword.setBorder(new EmptyBorder(6, 14, 6, 6));
        txtPassword.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) { passWrapper.repaint(); }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) { passWrapper.repaint(); }
        });

        char defaultEcho = txtPassword.getEchoChar();
        JButton btnEye = new JButton("👁");
        btnEye.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        btnEye.setForeground(UIStyle.TEXT_MUTED);
        btnEye.setBorder(new EmptyBorder(0, 8, 0, 12));
        btnEye.setContentAreaFilled(false);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEye.addActionListener(e -> {
            if (txtPassword.getEchoChar() == 0) {
                txtPassword.setEchoChar(defaultEcho);
            } else {
                txtPassword.setEchoChar((char) 0);
            }
        });

        passWrapper.add(txtPassword, BorderLayout.CENTER);
        passWrapper.add(btnEye, BorderLayout.EAST);

        form.add(lblPass);
        form.add(Box.createVerticalStrut(6));
        form.add(passWrapper);
        form.add(Box.createVerticalStrut(10));

        // Thông báo lỗi
        lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblError.setForeground(new Color(220, 38, 38));
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblError);
        form.add(Box.createVerticalStrut(12));

        // Nút Đăng nhập
        JButton btnLogin = UIStyle.createButton("Đăng nhập hệ thống  →", UIStyle.PRIMARY_BLUE, Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(340, 44));
        btnLogin.setPreferredSize(new Dimension(340, 44));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());

        form.add(btnLogin);
        right.add(form, BorderLayout.CENTER);

        // Nhấn Enter ở ô mật khẩu hoặc tên đăng nhập đều kích hoạt đăng nhập
        getRootPane().setDefaultButton(btnLogin);
        return right;
    }

    private JTextField createStyledTextField(String defaultVal) {
        JTextField tf = new JTextField(defaultVal) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(hasFocus() ? UIStyle.PRIMARY_BLUE : new Color(203, 213, 225));
                g2.setStroke(new BasicStroke(hasFocus() ? 1.5f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setForeground(UIStyle.TEXT_DARK);
        tf.setMaximumSize(new Dimension(340, 42));
        tf.setPreferredSize(new Dimension(340, 42));
        tf.setBorder(new EmptyBorder(6, 14, 6, 14));
        return tf;
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }

        String sql = "SELECT full_name, role FROM Users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String fullName = rs.getString("full_name");
                String role = rs.getString("role");
                dispose();
                SwingUtilities.invokeLater(() -> {
                    MainFrame main = new MainFrame(fullName, role);
                    main.setVisible(true);
                });
            } else {
                lblError.setText("Sai tên đăng nhập hoặc mật khẩu. Vui lòng thử lại!");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
            }
        } catch (Exception ex) {
            lblError.setText("Lỗi kết nối SQL Server: " + ex.getMessage());
        }
    }

    private void enableWindowDrag(JComponent comp) {
        final Point[] offset = {null};
        comp.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                offset[0] = e.getPoint();
            }
        });
        comp.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (offset[0] != null) {
                    Point p = e.getLocationOnScreen();
                    setLocation(p.x - offset[0].x, p.y - offset[0].y);
                }
            }
        });
    }
}
