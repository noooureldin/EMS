package ems.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * One look for the whole application. Every colour, font and styled component comes from here.
 * Values follow the team's "GUI Theme and Layout Rules" wireframe sheet.
 *
 * Contract methods (TEAM-GUIDE 13.1): applyLookAndFeel, styleButton(b), styleTable, styleField, markInvalid, markValid.
 * Extra helpers (optional for others): styleButton(b, kind), styleSidebarButton, styleCombo, styleScrollPane,
 * setInvalid, clearInvalidOnEdit, createTitle, createFieldLabel, createHint, createCard.
 */
public final class Theme {

    // ---- colours (Theme constants) ----
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color SIDEBAR = new Color(0x1F2937);
    public static final Color BACKGROUND = new Color(0xF3F4F6);
    public static final Color SURFACE = new Color(0xFFFFFF);
    public static final Color TEXT = new Color(0x111827);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xD1D5DB);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color ERROR = new Color(0xDC2626);

    // ---- derived colours (not in the class diagram) ----
    public static final Color SELECTION = new Color(0xDBEAFE);
    public static final Color TABLE_HEADER = new Color(0xF9FAFB);
    public static final Color SIDEBAR_TEXT = new Color(0xE5E7EB);
    public static final Color SIDEBAR_HOVER = new Color(0x374151);

    /** Segoe UI when installed, otherwise the first available fallback, otherwise SansSerif. Size 13. */
    public static final Font BASE_FONT = pickBaseFont();

    private static final String PROP_NORMAL_BORDER = "ems.normalBorder";
    private static final String PROP_BASE_BG = "ems.baseBackground";
    private static final String PROP_HOVER_BG = "ems.hoverBackground";
    private static final String PROP_HOVER_INSTALLED = "ems.hoverInstalled";

    private Theme() {
    }

    // =====================================================================================
    // Look and feel
    // =====================================================================================

    /** Call once at start-up. Uses the cross-platform (Metal) look so colours behave the same on Windows, Mac and Linux. */
    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep whatever look and feel is active
        }
        String[] fontKeys = {"Label.font", "Button.font", "ToggleButton.font", "CheckBox.font", "RadioButton.font",
                "TextField.font", "PasswordField.font", "TextArea.font", "ComboBox.font", "List.font",
                "Table.font", "TableHeader.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "ToolTip.font", "TitledBorder.font"};
        for (String key : fontKeys) {
            UIManager.put(key, BASE_FONT);
        }
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("TextField.selectionBackground", SELECTION);
        UIManager.put("TextField.selectionForeground", TEXT);
        UIManager.put("PasswordField.selectionBackground", SELECTION);
        UIManager.put("PasswordField.selectionForeground", TEXT);
    }

    // =====================================================================================
    // Buttons
    // =====================================================================================

    /** Primary button: PRIMARY background, white bold text, hand cursor. */
    public static void styleButton(JButton b) {
        styleButton(b, "primary");
    }

    /** kind = "primary" (default), "secondary" (white with border) or "danger" (red). */
    public static void styleButton(JButton b, String kind) {
        String k = kind == null ? "primary" : kind.toLowerCase();
        Color bg;
        Color fg;
        Color hover;
        Border border;
        if ("secondary".equals(k)) {
            bg = SURFACE;
            fg = TEXT;
            hover = BACKGROUND;
            border = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(7, 17, 7, 17));
        } else if ("danger".equals(k)) {
            bg = ERROR;
            fg = Color.WHITE;
            hover = ERROR.darker();
            border = BorderFactory.createEmptyBorder(8, 18, 8, 18);
        } else {
            bg = PRIMARY;
            fg = Color.WHITE;
            hover = PRIMARY.darker();
            border = BorderFactory.createEmptyBorder(8, 18, 8, 18);
        }
        applyFlat(b, bg, hover, fg, border, font(Font.BOLD, 13f));
        b.setHorizontalAlignment(SwingConstants.CENTER);
    }

    /** Sidebar menu button. The active one is PRIMARY, the others blend into the SIDEBAR colour. */
    public static void styleSidebarButton(JButton b, boolean active) {
        Color bg = active ? PRIMARY : SIDEBAR;
        Color hover = active ? PRIMARY : SIDEBAR_HOVER;
        Color fg = active ? Color.WHITE : SIDEBAR_TEXT;
        applyFlat(b, bg, hover, fg, BorderFactory.createEmptyBorder(10, 16, 10, 16),
                font(active ? Font.BOLD : Font.PLAIN, 14f));
        b.setHorizontalAlignment(SwingConstants.LEFT);
    }

    private static void applyFlat(JButton b, Color bg, Color hover, Color fg, Border border, Font font) {
        b.setUI(new FlatButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorder(border);
        b.setFont(font);
        b.setForeground(fg);
        b.setBackground(bg);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty(PROP_BASE_BG, bg);
        b.putClientProperty(PROP_HOVER_BG, hover);
        if (b.getClientProperty(PROP_HOVER_INSTALLED) == null) {
            b.putClientProperty(PROP_HOVER_INSTALLED, Boolean.TRUE);
            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (b.isEnabled()) {
                        b.setBackground((Color) b.getClientProperty(PROP_HOVER_BG));
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    b.setBackground((Color) b.getClientProperty(PROP_BASE_BG));
                }
            });
        }
    }

    /** Flat button painting that works the same in every look and feel. */
    private static class FlatButtonUI extends BasicButtonUI {
        @Override
        protected void paintButtonPressed(Graphics g, javax.swing.AbstractButton b) {
            Color base = (Color) b.getClientProperty(PROP_HOVER_BG);
            g.setColor(base == null ? b.getBackground().darker() : base.darker());
            g.fillRect(0, 0, b.getWidth(), b.getHeight());
        }
    }

    // =====================================================================================
    // Text fields
    // =====================================================================================

    /** Font, colours, padding and the normal border. Safe to call more than once. */
    public static void styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 13f));
        f.setForeground(TEXT);
        f.setBackground(SURFACE);
        f.setCaretColor(TEXT);
        Border normal = normalFieldBorder();
        f.putClientProperty(PROP_NORMAL_BORDER, normal);
        f.setBorder(normal);
    }

    /** Red border. Safe to call many times, also on a JPasswordField. */
    public static void markInvalid(JTextField f) {
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ERROR, 2),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    /** Restores the normal border. Safe to call many times, also before styleField was ever called. */
    public static void markValid(JTextField f) {
        Object saved = f.getClientProperty(PROP_NORMAL_BORDER);
        f.setBorder(saved instanceof Border ? (Border) saved : normalFieldBorder());
    }

    /** Typing in the field removes its red border. Call once per field. */
    public static void clearInvalidOnEdit(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                markValid(field);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                markValid(field);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                markValid(field);
            }
        });
    }

    public static void setInvalid(JTextField f, boolean invalid) {
        if (invalid) {
            markInvalid(f);
        } else {
            markValid(f);
        }
    }

    private static Border normalFieldBorder() {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    public static void styleCombo(JComboBox<?> c) {
        c.setFont(font(Font.PLAIN, 13f));
        c.setBackground(SURFACE);
        c.setForeground(TEXT);
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // =====================================================================================
    // Tables
    // =====================================================================================

    /** Row height 34, header 38, light-blue selection, no vertical grid, "Salary..." columns right-aligned. */
    public static void styleTable(JTable t) {
        t.setFont(font(Font.PLAIN, 12f));
        t.setForeground(TEXT);
        t.setBackground(SURFACE);
        t.setRowHeight(34);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(SELECTION);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setFocusable(true);

        CellRenderer left = new CellRenderer(SwingConstants.LEFT);
        t.setDefaultRenderer(Object.class, left);
        t.setDefaultRenderer(Number.class, left);

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));

        TableColumnModel columns = t.getColumnModel();
        for (int i = 0; i < columns.getColumnCount(); i++) {
            if (isSalaryColumn(t.getColumnName(i))) {
                columns.getColumn(i).setCellRenderer(new CellRenderer(SwingConstants.RIGHT));
            }
        }
    }

    public static void styleScrollPane(JScrollPane s) {
        s.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        s.getViewport().setBackground(SURFACE);
    }

    private static boolean isSalaryColumn(String name) {
        return name != null && name.toLowerCase().startsWith("salary");
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        private final int alignment;

        CellRenderer(int alignment) {
            this.alignment = alignment;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setHorizontalAlignment(alignment);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(font(Font.PLAIN, 12f));
            setForeground(TEXT);
            setBackground(isSelected ? SELECTION : SURFACE);
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(TABLE_HEADER);
            setForeground(MUTED);
            setFont(font(Font.BOLD, 12f));
            setHorizontalAlignment(isSalaryColumn(table.getColumnName(column)) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    // =====================================================================================
    // Small builders used by the screens (optional for others)
    // =====================================================================================

    /** Page title: 22 bold. */
    public static JLabel createTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 22f));
        l.setForeground(TEXT);
        return l;
    }

    /** Field label: 12 bold. */
    public static JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 12f));
        l.setForeground(TEXT);
        return l;
    }

    /** Hint text: 11, muted. */
    public static JLabel createHint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 11f));
        l.setForeground(MUTED);
        return l;
    }

    /** White card with a light border and 20 px padding. */
    public static JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        return p;
    }

    /** BASE_FONT with another style and size. */
    public static Font font(int style, float size) {
        return BASE_FONT.deriveFont(style, size);
    }

    private static Font pickBaseFont() {
        String[] wanted = {"Segoe UI", "Helvetica Neue", "Inter", "Roboto", "Arial"};
        try {
            Set<String> installed = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String name : wanted) {
                if (installed.contains(name)) {
                    return new Font(name, Font.PLAIN, 13);
                }
            }
        } catch (Exception e) {
            // fall through to SansSerif
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    }
}
