package utils;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Utility untuk menerapkan gaya tabel modern yang seragam pada seluruh JTable aplikasi:
 * - Tinggi baris yang nyaman (30px)
 * - Zebra striping (baris genap putih, baris ganjil biru muda lembut)
 * - Header tabel biru muda pastel (#E2EEF9) dengan font semi-bold dan border halus
 * - Perataan otomatis: No, Tanggal, dan Status rata tengah (Center)
 * - Indikator warna teks pada kolom Status (Aktif/Lunas = Hijau, Nonaktif/Batal = Merah)
 */
public class TableStyleUtil {

    public static final Color HEADER_BG = new Color(226, 238, 249);
    public static final Color HEADER_FG = new Color(30, 41, 59);
    public static final Color ROW_EVEN = Color.WHITE;
    public static final Color ROW_ODD = new Color(244, 248, 253);
    public static final Color ROW_SELECTED = new Color(219, 234, 254);
    public static final Color TEXT_SELECTED = new Color(15, 23, 42);
    public static final Color TEXT_NORMAL = new Color(30, 41, 59);
    public static final Color GRID_COLOR = new Color(226, 232, 240);
    public static final Color STATUS_ACTIVE = new Color(22, 163, 74);
    public static final Color STATUS_DANGER = new Color(220, 38, 38);
    public static final Color STATUS_WARN = new Color(217, 119, 6);

    public static void apply(JTable table) {
        if (table == null) {
            return;
        }

        table.setRowHeight(30);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setGridColor(GRID_COLOR);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT_SELECTED);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Styling Header Tabel
        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setPreferredSize(new Dimension(header.getWidth(), 34));
            header.setReorderingAllowed(false);
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tbl, Object value,
                        boolean isSelected, boolean hasFocus, int row, int col) {
                    Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                    comp.setBackground(HEADER_BG);
                    comp.setForeground(HEADER_FG);
                    comp.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(203, 213, 225)),
                            BorderFactory.createEmptyBorder(0, 8, 0, 8)
                    ));
                    setHorizontalAlignment(SwingConstants.CENTER);
                    return comp;
                }
            });
        }

        // Renderer untuk sel data
        TableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);

                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(ROW_EVEN);
                    } else {
                        c.setBackground(ROW_ODD);
                    }
                    c.setForeground(TEXT_NORMAL);
                } else {
                    c.setBackground(ROW_SELECTED);
                    c.setForeground(TEXT_SELECTED);
                }

                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                String colName = "";
                try {
                    colName = tbl.getColumnName(col) == null ? "" : tbl.getColumnName(col).trim().toLowerCase();
                } catch (Exception ignored) {
                }
                String valStr = value == null ? "" : value.toString().trim();

                if (colName.equals("no") || colName.equals("no.")
                        || (col == 0 && tbl.getColumnModel().getColumn(0).getMaxWidth() <= 50)) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (colName.contains("tgl") || colName.contains("tanggal") || colName.contains("date")) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (colName.contains("status")) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (valStr.equalsIgnoreCase("aktif") || valStr.equalsIgnoreCase("lunas")
                            || valStr.equalsIgnoreCase("disetujui") || valStr.equalsIgnoreCase("diterima")
                            || valStr.equalsIgnoreCase("selesai") || valStr.equalsIgnoreCase("sukses")
                            || valStr.equalsIgnoreCase("dipegang")) {
                        setForeground(STATUS_ACTIVE);
                    } else if (valStr.equalsIgnoreCase("nonaktif") || valStr.equalsIgnoreCase("ditolak")
                            || valStr.equalsIgnoreCase("batal") || valStr.equalsIgnoreCase("macet")
                            || valStr.equalsIgnoreCase("belum lunas") || valStr.equalsIgnoreCase("disita")) {
                        setForeground(STATUS_DANGER);
                    } else {
                        setForeground(STATUS_WARN);
                    }
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        };

        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(Number.class, cellRenderer);
        table.setDefaultRenderer(String.class, cellRenderer);
        table.setDefaultRenderer(Integer.class, cellRenderer);
        table.setDefaultRenderer(Double.class, cellRenderer);
        table.setDefaultRenderer(Boolean.class, cellRenderer);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }
}

