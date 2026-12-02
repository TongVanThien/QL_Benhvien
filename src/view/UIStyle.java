package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIStyle {
    public static final Color PRIMARY_COLOR = new Color(0, 119, 182);    // Xanh dương đậm
    public static final Color SECONDARY_COLOR = new Color(0, 180, 216);  // Xanh ngọc
    public static final Color BG_COLOR = new Color(240, 244, 248);       // Nền xám xanh dịu mắt
    public static final Color CARD_BG = Color.WHITE;
    
    public static final Color BTN_ADD = new Color(40, 167, 69);          // Xanh lá
    public static final Color BTN_EDIT = new Color(0, 123, 255);         // Xanh dương
    public static final Color BTN_DELETE = new Color(220, 53, 69);       // Đỏ
    public static final Color BTN_REFRESH = new Color(108, 117, 125);    // Xám

    // Tăng cỡ chữ toàn hệ thống cho dễ đọc
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);

    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 38));
        return btn;
    }

    public static void styleTextField(JTextField txt) {
        txt.setFont(FONT_REGULAR);
        txt.setPreferredSize(new Dimension(200, 34));
        txt.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(180, 190, 200), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }

    public static void styleComboBox(JComboBox<?> cb) {
        cb.setFont(FONT_REGULAR);
        cb.setPreferredSize(new Dimension(200, 34));
        cb.setBackground(Color.WHITE);
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT_REGULAR);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(34);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 235, 240));
        table.setSelectionBackground(new Color(202, 240, 248));
        table.setSelectionForeground(Color.BLACK);

        // Sửa triệt để lỗi mất tiêu đề bảng trên Windows Look & Feel
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARY_COLOR);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0, 150, 199)),
                    new EmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });

        // Tô màu xen kẽ từng dòng
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(246, 249, 252));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }
}