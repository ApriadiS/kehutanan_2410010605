/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package core;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import net.miginfocom.swing.MigLayout;
import java.awt.Image;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import javax.swing.ImageIcon;

/**
 *
 * @author Apriadi Salim
 */
public class UIHelper {
    
    public static final Color PRIMARY = new Color(46, 125, 50);        // #2E7D32
    public static final Color PRIMARY_DARK = new Color(27, 94, 32);    // #1B5E20
    public static final Color PRIMARY_SOFT = new Color(232, 245, 233); // #E8F5E9
    public static final Color BG_LIGHT = new Color(248, 250, 252);     // #F8FAFC
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // #E2E8F0
    public static final Color TEXT_DARK = new Color(30, 41, 59);       // #1E293B
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // #64748B
    public static final Color WARNING = new Color(217, 119, 6);        // #D97706
    public static final Color WARNING_SOFT = new Color(254, 243, 199); // #FEF3C7
    public static final Color WARNING_DARK = new Color(146, 64, 14);   // #92400E
    public static final Color DANGER = new Color(220, 38, 38);         // #DC2626
    public static final Color INFO = new Color(37, 99, 235);           // #2563EB
    public static final Color SECONDARY = new Color(100, 116, 139);    // #64748B

    private static final DecimalFormatSymbols ID_SYMBOLS =
            DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID"));
    private static final DecimalFormat DF_INT = new DecimalFormat("#,##0", ID_SYMBOLS);
    private static final DecimalFormat DF_DEC = new DecimalFormat("#,##0.##", ID_SYMBOLS);

    public static class FieldRow {
        public final String label;
        public final JComponent component;

        public FieldRow(String label, JComponent component) {
            this.label = label;
            this.component = component;
        }
    }

    public static FieldRow field(String label, JComponent component) {
        return new FieldRow(label, component);
    }

    public static void initTheme() {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusColor", PRIMARY);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
    }

    public static void styleFrame(JFrame frame, String title, int width, int height, boolean exitOnClose) {
        frame.setTitle("SIKPH Kehutanan — " + title);
        List<Image> icons = getAppIcons();
        if (icons != null) {
            frame.setIconImages(icons);
        }
        frame.setSize(width, height);
        frame.setMinimumSize(new Dimension(Math.min(width, 820), Math.min(height, 560)));
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
    }

    public static JPanel createHeader(String title, String subtitle) {
        JPanel header = new JPanel(new MigLayout("insets 14 20 14 20, fillx", "[grow]", "[][]"));
        header.setBackground(PRIMARY);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(PRIMARY_SOFT);

        header.add(lblTitle, "wrap");
        header.add(lblSub);
        return header;
    }

    public static void styleButton(JButton btn, String text, Color bg) {
        btn.setText(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void stylePrimaryButton(JButton btn, String text) {
        styleButton(btn, text, PRIMARY);
    }

    public static void styleWarningButton(JButton btn, String text) {
        styleButton(btn, text, WARNING);
    }

    public static void styleDangerButton(JButton btn, String text) {
        styleButton(btn, text, DANGER);
    }

    public static void styleInfoButton(JButton btn, String text) {
        styleButton(btn, text, INFO);
    }

    public static void styleSecondaryButton(JButton btn, String text) {
        styleButton(btn, text, SECONDARY);
    }

    public static void setPlaceholder(JTextField field, String placeholder) {
        field.setText("");
        field.putClientProperty("JTextField.placeholderText", placeholder);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(true);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT_DARK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        table.setAutoCreateRowSorter(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                String colName = tbl.getColumnName(column).toLowerCase();
                if (value instanceof Number) {
                    if (colName.contains("nominal") || colName.contains("(rp)")) {
                        setText("Rp " + DF_INT.format(((Number) value).longValue()));
                        setHorizontalAlignment(SwingConstants.RIGHT);
                    } else if (colName.contains("koor")) {
                        setText(value.toString());
                        setHorizontalAlignment(SwingConstants.RIGHT);
                    } else if (colName.startsWith("id") || colName.startsWith("no.") || colName.contains("tahun")) {
                        setText(value.toString());
                        setHorizontalAlignment(SwingConstants.CENTER);
                    } else if (value instanceof Double || value instanceof Float || value instanceof BigDecimal) {
                        setText(DF_DEC.format(((Number) value).doubleValue()));
                        setHorizontalAlignment(SwingConstants.RIGHT);
                    } else {
                        setText(DF_INT.format(((Number) value).longValue()));
                        setHorizontalAlignment(SwingConstants.RIGHT);
                    }
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return this;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
    }

    /**
     * Poin 2: Konversi baris terpilih dari tampilan (setelah sort) ke indeks model asli.
     */
    public static int getSelectedModelRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow >= 0 ? table.convertRowIndexToModel(viewRow) : -1;
    }

    /**
     * Poin 1: Atur state aktif/nonaktif tombol CRUD + ubah warna badge mode.
     */
    public static void setCrudMode(
            JFrame frame,
            boolean isEdit,
            Object selectedId,
            JButton btnSimpan,
            JButton btnUbah,
            JButton btnHapus,
            JButton btnReset,
            JButton... extraCreateButtons
    ) {
        btnSimpan.setEnabled(!isEdit);
        for (JButton extra : extraCreateButtons) {
            if (extra != null) extra.setEnabled(!isEdit);
        }
        btnUbah.setEnabled(isEdit);
        btnHapus.setEnabled(isEdit);
        btnReset.setText(isEdit ? "Batal" : "Reset");

        Object prop = frame.getRootPane().getClientProperty("crudModeLabel");
        if (prop instanceof JLabel) {
            JLabel lbl = (JLabel) prop;
            if (isEdit) {
                lbl.setText("● Mode: Edit Data" + (selectedId != null ? " (ID #" + selectedId + ")" : ""));
                lbl.setBackground(WARNING_SOFT);
                lbl.setForeground(WARNING_DARK);
            } else {
                lbl.setText("● Mode: Tambah Baru");
                lbl.setBackground(PRIMARY_SOFT);
                lbl.setForeground(PRIMARY_DARK);
            }
        }
    }

    /**
     * Poin 7: Auto-refresh dropdown/data setiap kali jendela form kembali aktif.
     */
    public static void bindAutoRefreshOnFocus(JFrame frame, Runnable refreshAction) {
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refreshAction.run();
            }
        });
    }

    public static void selectComboById(JComboBox<ComboItem> combo, Object idObj) {
        Long targetId = null;
        if (idObj instanceof Number) {
            targetId = ((Number) idObj).longValue();
        } else if (idObj != null && !idObj.toString().trim().isEmpty()) {
            try {
                targetId = Long.parseLong(idObj.toString().trim());
            } catch (NumberFormatException ignored) {
            }
        }

        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem item = combo.getItemAt(i);
            if (Objects.equals(item.getId(), targetId)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    public static Long getSelectedComboId(JComboBox<ComboItem> combo) {
        Object sel = combo.getSelectedItem();
        if (sel instanceof ComboItem) {
            return ((ComboItem) sel).getId();
        }
        return null;
    }

    public static void buildCrudLayout(
            JFrame frame,
            String title,
            String subtitle,
            FieldRow[] rows,
            JButton[] actionButtons,
            JTextField txtCari,
            JTable table,
            int formColumns
    ) {
        frame.getContentPane().removeAll();
        frame.getContentPane().setLayout(new BorderLayout());
        frame.getContentPane().setBackground(BG_LIGHT);

        frame.getContentPane().add(createHeader(title, subtitle), BorderLayout.NORTH);

        JPanel body = new JPanel(new MigLayout("fill, insets 14 18 12 18, gapy 10", "[grow, fill]", "[][][grow, fill][]"));
        body.setBackground(BG_LIGHT);

        String colConstraints = (formColumns == 2)
                ? "[right, 130!]10[grow, fill]24[right, 130!]10[grow, fill]"
                : "[right, 140!]12[grow, fill]";
        String layoutConstraints = (formColumns == 2)
                ? "wrap 4, insets 14, gapy 8"
                : "wrap 2, insets 14, gapy 8";

        JPanel formPanel = new JPanel(new MigLayout(layoutConstraints, colConstraints));
        formPanel.setBackground(Color.WHITE);

        for (FieldRow row : rows) {
            JLabel lbl = new JLabel(row.label);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(TEXT_DARK);

            if (row.component instanceof JTextField) {
                ((JTextField) row.component).setText("");
            }
            formPanel.add(lbl);
            formPanel.add(row.component, "h 30!");
        }

        if (rows.length > 6) {
            JScrollPane formScroll = new JScrollPane(formPanel);
            formScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            formScroll.getVerticalScrollBar().setUnitIncrement(16);
            formScroll.setPreferredSize(new Dimension(0, 225));
            body.add(formScroll, "hmax 250, wrap");
        } else {
            formPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            body.add(formPanel, "wrap");
        }

        JPanel toolbar = new JPanel(new MigLayout("insets 0, fillx", "[][grow][]"));
        toolbar.setOpaque(false);

        JPanel btnGroup = new JPanel(new MigLayout("insets 0, gapx 8"));
        btnGroup.setOpaque(false);
        for (JButton btn : actionButtons) {
            btnGroup.add(btn, "h 32!");
        }
        toolbar.add(btnGroup, "left");

        JLabel lblMode = new JLabel("● Mode: Tambah Baru");
        lblMode.setOpaque(true);
        lblMode.setBackground(PRIMARY_SOFT);
        lblMode.setForeground(PRIMARY_DARK);
        lblMode.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMode.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        frame.getRootPane().putClientProperty("crudModeLabel", lblMode);
        toolbar.add(lblMode, "gapleft 8, left");

        if (txtCari != null) {
            setPlaceholder(txtCari, "Cari data...");
            toolbar.add(txtCari, "w 230!, h 32!, right");
        }
        body.add(toolbar, "wrap");

        styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        body.add(tableScroll, "grow, wrap");

        JLabel lblCount = new JLabel("Menampilkan 0 data");
        lblCount.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblCount.setForeground(TEXT_MUTED);
        table.putClientProperty("rowCountLabel", lblCount);
        body.add(lblCount);

        if (actionButtons.length >= 4 && actionButtons[3] != null) {
            JButton btnReset = actionButtons[3];
            JRootPane root = frame.getRootPane();
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "crudResetAction");
            root.getActionMap().put("crudResetAction", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (btnReset.isEnabled()) {
                        btnReset.doClick();
                    }
                }
            });
        }

        frame.getContentPane().add(body, BorderLayout.CENTER);
        frame.revalidate();
        frame.repaint();
    }
    private static List<Image> appIcons;

    private static List<Image> getAppIcons() {
        if (appIcons != null) return appIcons;
        URL url = UIHelper.class.getResource("/assets/icon.png");
        if (url != null) {
            Image raw = new ImageIcon(url).getImage();
            appIcons = Arrays.asList(
                    raw.getScaledInstance(16, 16, Image.SCALE_SMOOTH),
                    raw.getScaledInstance(32, 32, Image.SCALE_SMOOTH),
                    raw.getScaledInstance(64, 64, Image.SCALE_SMOOTH),
                    raw.getScaledInstance(128, 128, Image.SCALE_SMOOTH)
            );
        }
        return appIcons;
    }
}