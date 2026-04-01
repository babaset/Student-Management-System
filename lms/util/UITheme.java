package lms.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * UITheme — centralised styling constants and helpers for the Swing GUI.
 * SDG 4: Clean, accessible UI promotes inclusive, quality education tools.
 */
public class UITheme {

    // ── Colour Palette ──────────────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(0x1E3A5F);   // Deep navy
    public static final Color PRIMARY_LIGHT  = new Color(0x2E5280);
    public static final Color ACCENT         = new Color(0x27AE60);   // Green (SDG 4)
    public static final Color ACCENT_HOVER   = new Color(0x1E8449);
    public static final Color DANGER         = new Color(0xC0392B);
    public static final Color WARNING        = new Color(0xE67E22);
    public static final Color BG_MAIN        = new Color(0xF4F6F9);
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color BG_SIDEBAR     = new Color(0x1E3A5F);
    public static final Color TEXT_PRIMARY   = new Color(0x1A1A2E);
    public static final Color TEXT_SECONDARY = new Color(0x6C757D);
    public static final Color TABLE_HEADER   = new Color(0x1E3A5F);
    public static final Color TABLE_ROW_ALT  = new Color(0xEFF3F8);
    public static final Color BORDER_COLOR   = new Color(0xDEE2E6);

    // ── Fonts ────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TABLE      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_TABLE_HDR  = new Font("Segoe UI", Font.BOLD, 12);

    // ── Borders ──────────────────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(12, 16, 12, 16)
        );
    }
    public static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        );
    }

    // ── Component Factories ──────────────────────────────────────────────────

    /** Creates a styled primary button */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 36));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(ACCENT); }
        });
        return btn;
    }

    /** Creates a styled danger/red button */
    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 36));
        return btn;
    }

    /** Creates a styled secondary (navy) button */
    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 36));
        return btn;
    }

    /** Creates a styled text field */
    public static JTextField styledField(int cols) {
        JTextField field = new JTextField(cols);
        field.setFont(FONT_BODY);
        field.setBorder(fieldBorder());
        field.setBackground(Color.WHITE);
        return field;
    }

    /** Creates a styled password field */
    public static JPasswordField styledPasswordField(int cols) {
        JPasswordField field = new JPasswordField(cols);
        field.setFont(FONT_BODY);
        field.setBorder(fieldBorder());
        return field;
    }

    /** Creates a styled label */
    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    /** Creates a section title label */
    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(PRIMARY);
        return l;
    }

    /** Styles a JTable with alternating row colours and themed header */
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(28);
        table.setGridColor(BORDER_COLOR);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xD0E8F5));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER);
        header.setForeground(Color.black);
        header.setFont(FONT_TABLE_HDR);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));

        // Alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) setBackground(row % 2 == 0 ? BG_CARD : TABLE_ROW_ALT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    /** Wraps a component in a white rounded card panel */
    public static JPanel card(JComponent content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_CARD);
        card.setBorder(cardBorder());
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** Creates a stat tile (label + big number) used on dashboards */
    public static JPanel statTile(String title, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 2, true),
            new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SMALL);
        titleLbl.setForeground(TEXT_SECONDARY);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(accent);

        p.add(titleLbl, BorderLayout.NORTH);
        p.add(valueLbl, BorderLayout.CENTER);
        return p;
    }
}
