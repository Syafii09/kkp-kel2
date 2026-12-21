package view;

import dao.SimpananDAO.Modal;
import java.awt.*;
import java.math.BigDecimal;
import dao.SHUDAO;
import dao.SHUDAO.Hasil;
import java.text.NumberFormat;
import java.time.Year;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import static javax.swing.BorderFactory.*;

/** @author sabil */
public class SHU extends JPanel {
    private static final Color BLUE = new Color(0x0066FF);
    private static final Color LINE = new Color(0xCBD5E1);
    private final NumberFormat angka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
    private final DefaultTableModel model;
    private Hasil hasil;
    private enum Aksi { SINKRON, HITUNG, SIMPAN, LAPORAN }
    private final ArrayDeque<Aksi> antrean = new ArrayDeque<>();
    private final Map<Integer, BigDecimal> simulasi = new HashMap<>();
    private boolean sibuk;

    public SHU() {
        initComponents();
        model = (DefaultTableModel) tblSHU.getModel();
        if (java.beans.Beans.isDesignTime()) return;
        tataHalaman();
        tataTabel();
        int sekarang = Year.now().getValue();
        for (int tahun = sekarang; tahun >= 1901; tahun--) cmbTahunBuku.addItem(tahun);
        cmbTahunBuku.addActionListener(e -> sinkronkan());
        btnHitungSHU.addActionListener(e -> jalankan(Aksi.HITUNG));
        btnSimpanHasil.addActionListener(e -> jalankan(Aksi.SIMPAN));
        btnLihatLaporan.addActionListener(e -> jalankan(Aksi.LAPORAN));
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing())
                sinkronkan();
        });
    }

    private void tataHalaman() {
        setBackground(new Color(0xF1F5F9));
        setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(0, 14, 12, 14)));
        for (JPanel p : new JPanel[]{pnlAtas, pnlHeader, pnlFilter, pnlTotalSimpanan,
                pnlJumlahAnggota, pnlRincian, pnlPencarian, pnlTabel, pnlAction, pnlTombol})
            p.setOpaque(false);
        pnlHeader.setBorder(createCompoundBorder(createMatteBorder(0,0,1,0,LINE), createEmptyBorder(4,0,4,0)));
        pnlFilter.setBorder(createEmptyBorder(4,0,4,0));
        ((FlowLayout)pnlFilter.getLayout()).setHgap(8);
        pnlPencarian.setBorder(createEmptyBorder(10,0,8,0));
        pnlAction.setBorder(createEmptyBorder(14,0,0,0));
        ((FlowLayout)pnlTombol.getLayout()).setHgap(12);
        Font font = new Font("Segoe UI", Font.PLAIN, 12);
        for (JLabel l : new JLabel[]{lblTahun,lblJudulSHU,lblRincian}) {
            l.setFont(font.deriveFont(Font.BOLD, l == lblTahun ? 12f : 18f));
            l.setForeground(new Color(0x111827));
        }
        pnlRingkasan.setCornerRadius(12);
        pnlRingkasan.setBorderColor(new Color(0x94A3B8));
        pnlRingkasan.setBorderWidth(1);
        utils.PanelStyleUtil.makeRounded(pnlRingkasan, 12, Color.WHITE, LINE);
        pnlRingkasan.setBorder(createCompoundBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new Insets(1,1,1,1),new Color(0x94A3B8),1,12),createEmptyBorder(5,1,5,1)));
        pnlJumlahAnggota.setBorder(createMatteBorder(0,1,0,0,new Color(0x94A3B8)));
        for (JPanel p : new JPanel[]{pnlTotalSimpanan,pnlJumlahAnggota}) {
            for (Component c : p.getComponents()) {
                ((JLabel)c).setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(c == p.getComponent(0) ? font : font.deriveFont(Font.BOLD,14f));
            }
        }
        lblCatatan.setFont(font.deriveFont(Font.ITALIC,14f));
        cmbTahunBuku.setFont(font);
        cmbTahunBuku.setPreferredSize(new Dimension(120, cmbTahunBuku.getPreferredSize().height));
        txtCariAnggota.putClientProperty("JTextField.placeholderText", "Cari ID atau nama anggota");
        txtCariAnggota.putClientProperty("JTextField.leadingIcon", ikonCari());
        txtCariAnggota.setFont(font);
        txtCariAnggota.setPreferredSize(new Dimension(220, txtCariAnggota.getPreferredSize().height));
        for (JButton b : new JButton[]{btnHitungSHU,btnLihatLaporan,btnSimpanHasil}) {
            boolean utama = b == btnSimpanHasil;
            b.setFont(font.deriveFont(Font.BOLD,16f));
            b.setForeground(utama ? Color.WHITE : BLUE);
            b.setBackground(utama ? BLUE : Color.WHITE);
            b.setMargin(new Insets(7,22,7,22));
            b.putClientProperty("FlatLaf.style", "arc: 10; borderColor: #0066FF; hoverBorderColor: #0845D9; hoverBackground: "
                    + (utama ? "#0845D9" : "#EAF3FF"));
        }
    }

    private Icon ikonCari() {
        return new Icon() {
            public int getIconWidth() { return 16; }
            public int getIconHeight() { return 16; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D h = (Graphics2D)g.create();
                h.translate(x,y);
                h.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                h.setStroke(new BasicStroke(1.5f));
                h.setColor(Color.GRAY);
                h.drawOval(1,1,9,9);
                h.drawLine(9,9,14,14);
                h.dispose();
            }
        };
    }

    private void tataTabel() {
        angka.setMaximumFractionDigits(2);
        tblTotal.setColumnModel(tblSHU.getColumnModel());
        tblTotal.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(tblTotal, BorderLayout.CENTER);
        pnlTabel.add(footer, BorderLayout.SOUTH);
        tblTotal.setTableHeader(null);
        tblTotal.setFocusable(false);
        tblTotal.setRowSelectionAllowed(false);
        utils.TableStyleUtil.apply(tblSHU);
        utils.TableStyleUtil.apply(tblTotal);
        tblTotal.setFont(tblSHU.getFont().deriveFont(Font.BOLD));
        pnlTabel.setBorder(createLineBorder(LINE));
        scrollSHU.setBorder(null);
        scrollSHU.getViewport().setBackground(Color.WHITE);
        tblSHU.setPreferredScrollableViewportSize(new Dimension(850,185));

        TableCellRenderer base = tblSHU.getDefaultRenderer(Object.class);
        TableCellRenderer renderer = (table, value, selected, focus, row, col) -> {
            Object text = value instanceof BigDecimal n ? angka.format(n) : value == null ? "-" : value;
            JLabel cell = (JLabel) base.getTableCellRendererComponent(table, text, selected, focus, row, col);
            if (col >= 2) cell.setHorizontalAlignment(SwingConstants.RIGHT);
            if (table == tblTotal) cell.setBackground(utils.TableStyleUtil.HEADER_BG);
            return cell;
        };
        for (int i = 0; i < tblSHU.getColumnCount(); i++) {
            tblSHU.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        scrollSHU.getViewport().addChangeListener(new javax.swing.event.ChangeListener() {
            private int lastWidth;

            public void stateChanged(javax.swing.event.ChangeEvent e) {
                int width = scrollSHU.getViewport().getWidth();
                if (width > 0 && width != lastWidth) {
                    lastWidth = width;
                    int left = scrollSHU.getViewport().getX();
                    footer.setBorder(createEmptyBorder(0, left, 0, Math.max(0, scrollSHU.getWidth() - left - width)));
                    int id = Math.round(width * .1f);
                    int nominal = Math.round(width * .2f);
                    int[] widths = {id, width - id - 3 * nominal, nominal, nominal, nominal};
                    for (int i = 0; i < widths.length; i++)
                        tblSHU.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                }
            }
        });
        tblSHU.setRowSorter(sorter);
        txtCariAnggota.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                sorter.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(txtCariAnggota.getText().trim()),0,1));
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
    }

    private void sinkronkan() {
        jalankan(Aksi.SINKRON);
    }

    // Klik selama sinkronisasi tetap diproses pada tahun buku yang sama.
    private void jalankan(Aksi aksi) {
        if (sibuk) {
            if (!antrean.contains(aksi)) antrean.addLast(aksi);
            return;
        }
        sibuk = true;
        cmbTahunBuku.setEnabled(false);
        int tahun = (Integer)cmbTahunBuku.getSelectedItem();
        BigDecimal manual = simulasi.get(tahun);
        new SwingWorker<SHUDAO.Ringkasan,Void>() {
            private net.sf.jasperreports.engine.JasperPrint print;

            protected SHUDAO.Ringkasan doInBackground() throws Exception {
                SHUDAO.Ringkasan data = new SHUDAO().proses(tahun, manual, aksi == Aksi.SIMPAN);
                if (aksi == Aksi.LAPORAN)
                    print = LaporanSHU.buat(data.hasil(), data.tersimpan());
                return data;
            }

            protected void done() {
                try {
                    hasil = get().hasil();
                    tampilkan();
                    switch (aksi) {
                        case SIMPAN -> {
                            simulasi.remove(tahun);
                            String pesan = hasil.alokasi() == null
                                    ? "Draft SHU tersimpan (Belum Dihitung)." : "Hasil SHU tersimpan.";
                            JOptionPane.showMessageDialog(SHU.this, pesan);
                        }
                        case LAPORAN -> {
                            if (isShowing()) LaporanSHU.preview(SHU.this, print, tahun);
                        }
                        case HITUNG -> {
                            if (hasil.total().signum() > 0) hitung();
                            else JOptionPane.showMessageDialog(SHU.this, "Tidak ada saldo simpanan untuk tahun " + tahun + ".");
                        }
                        default -> {}
                    }
                } catch (Exception ex) {
                    String detail = (ex.getCause() == null ? ex : ex.getCause()).getMessage();
                    if (hasil == null || hasil.tahun() != tahun) {
                        model.setRowCount(0);
                        ((DefaultTableModel)tblTotal.getModel()).setRowCount(0);
                        lblTotalSimpanan.setText("-");
                        lblJumlahAnggota.setText("-");
                    }
                    String pesan = switch (aksi) {
                        case SIMPAN -> "Gagal menyimpan SHU";
                        case LAPORAN -> "Gagal membuat laporan";
                        default -> "Gagal menyinkronkan";
                    };
                    JOptionPane.showMessageDialog(SHU.this, detail, pesan, JOptionPane.ERROR_MESSAGE);
                } finally {
                    sibuk = false;
                    if (antrean.isEmpty()) cmbTahunBuku.setEnabled(true);
                    else jalankan(antrean.removeFirst());
                }
            }
        }.execute();
    }

    private void hitung() {
        JPanel form = new JPanel(new GridLayout(0,2,12,8));
        form.add(new JLabel("Tahun Buku"));
        form.add(new JLabel(String.valueOf(hasil.tahun())));
        form.add(new JLabel("Total Simpanan"));
        form.add(new JLabel(lblTotalSimpanan.getText()));
        form.add(new JLabel("Jumlah Anggota"));
        form.add(new JLabel(lblJumlahAnggota.getText()));
        form.add(new JLabel("Alokasi Jasa Modal (Rp)"));
        JTextField input = new JTextField(16);
        if (hasil.alokasi() != null) input.setText(angka.format(hasil.alokasi()));
        form.add(input);
        while (JOptionPane.showOptionDialog(this, form, "Hitung SHU", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, new String[]{"Hitung","Batal"}, "Hitung") == 0) {
            String nilai = input.getText().trim().replaceFirst("(?i)^Rp\\s*", "");
            String digit = nilai.replace(".", "");
            if (nilai.matches("[0-9]+|[0-9]{1,3}(\\.[0-9]{3})+") && digit.length() <= 20) {
                hasil = SHUDAO.hitung(hasil.tahun(), hasil.saldo(), new BigDecimal(digit));
                simulasi.put(hasil.tahun(), hasil.alokasi());
                tampilkan();
                return;
            }
            JOptionPane.showMessageDialog(this,"Masukkan rupiah bulat nonnegatif, maksimal 20 digit.");
        }
    }

    private void tampilkan() {
        model.setRowCount(0);
        for (int i=0; i<hasil.saldo().size(); i++) {
            Modal m = hasil.saldo().get(i);
            model.addRow(new Object[]{m.nomor(),m.nama(),m.pokok(),m.wajib(),m.total()});
        }
        DefaultTableModel footer = (DefaultTableModel)tblTotal.getModel();
        footer.setRowCount(0);
        footer.addRow(new Object[]{"Total","",hasil.pokok(),hasil.wajib(),hasil.total()});
        lblTotalSimpanan.setText("Rp "+angka.format(hasil.total()));
        lblJumlahAnggota.setText(angka.format(hasil.saldo().size()));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlAtas = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblJudulSHU = new javax.swing.JLabel();
        pnlFilter = new javax.swing.JPanel();
        lblTahun = new javax.swing.JLabel();
        cmbTahunBuku = new javax.swing.JComboBox<>();
        pnlRingkasan = new utils.RoundedPanel();
        pnlTotalSimpanan = new javax.swing.JPanel();
        lblNamaTotalSimpanan = new javax.swing.JLabel();
        lblTotalSimpanan = new javax.swing.JLabel();
        pnlJumlahAnggota = new javax.swing.JPanel();
        lblNamaJumlahAnggota = new javax.swing.JLabel();
        lblJumlahAnggota = new javax.swing.JLabel();
        pnlRincian = new javax.swing.JPanel();
        pnlPencarian = new javax.swing.JPanel();
        lblRincian = new javax.swing.JLabel();
        txtCariAnggota = new javax.swing.JTextField();
        pnlTabel = new javax.swing.JPanel();
        scrollSHU = new javax.swing.JScrollPane();
        tblSHU = new javax.swing.JTable();
        tblTotal = new javax.swing.JTable();
        pnlAction = new javax.swing.JPanel();
        lblCatatan = new javax.swing.JLabel();
        pnlTombol = new javax.swing.JPanel();
        btnLihatLaporan = new javax.swing.JButton();
        btnHitungSHU = new javax.swing.JButton();
        btnSimpanHasil = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        pnlAtas.setLayout(new java.awt.BorderLayout());

        pnlHeader.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblJudulSHU.setText("Sisa Hasil Usaha (SHU)");
        pnlHeader.add(lblJudulSHU);

        pnlAtas.add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblTahun.setText("Tahun Buku");
        pnlFilter.add(lblTahun);
        pnlFilter.add(cmbTahunBuku);

        pnlAtas.add(pnlFilter, java.awt.BorderLayout.CENTER);

        pnlRingkasan.setLayout(new java.awt.GridLayout(1, 2));

        pnlTotalSimpanan.setLayout(new java.awt.GridLayout(2, 1));

        lblNamaTotalSimpanan.setText("Total Simpanan");
        pnlTotalSimpanan.add(lblNamaTotalSimpanan);

        lblTotalSimpanan.setText("-");
        pnlTotalSimpanan.add(lblTotalSimpanan);

        pnlRingkasan.add(pnlTotalSimpanan);

        pnlJumlahAnggota.setLayout(new java.awt.GridLayout(2, 1));

        lblNamaJumlahAnggota.setText("Jumlah Anggota");
        pnlJumlahAnggota.add(lblNamaJumlahAnggota);

        lblJumlahAnggota.setText("-");
        pnlJumlahAnggota.add(lblJumlahAnggota);

        pnlRingkasan.add(pnlJumlahAnggota);

        pnlAtas.add(pnlRingkasan, java.awt.BorderLayout.SOUTH);

        add(pnlAtas, java.awt.BorderLayout.NORTH);

        pnlRincian.setLayout(new java.awt.BorderLayout());

        pnlPencarian.setLayout(new java.awt.BorderLayout());

        lblRincian.setText("Rincian Jasa Modal Anggota");
        pnlPencarian.add(lblRincian, java.awt.BorderLayout.CENTER);
        pnlPencarian.add(txtCariAnggota, java.awt.BorderLayout.EAST);

        pnlRincian.add(pnlPencarian, java.awt.BorderLayout.NORTH);

        pnlTabel.setLayout(new java.awt.BorderLayout());

        tblSHU.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nama Anggota", "Pokok", "Wajib", "Total Simpanan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.math.BigDecimal.class, java.math.BigDecimal.class, java.math.BigDecimal.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollSHU.setViewportView(tblSHU);

        pnlTabel.add(scrollSHU, java.awt.BorderLayout.CENTER);

        tblTotal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nama Anggota", "Pokok", "Wajib", "Total Simpanan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.math.BigDecimal.class, java.math.BigDecimal.class, java.math.BigDecimal.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        pnlTabel.add(tblTotal, java.awt.BorderLayout.SOUTH);

        pnlRincian.add(pnlTabel, java.awt.BorderLayout.CENTER);

        add(pnlRincian, java.awt.BorderLayout.CENTER);

        pnlAction.setLayout(new java.awt.BorderLayout());

        lblCatatan.setText("Nominal dalam rupiah");
        pnlAction.add(lblCatatan, java.awt.BorderLayout.CENTER);

        pnlTombol.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        btnLihatLaporan.setText("Lihat Laporan SHU");
        pnlTombol.add(btnLihatLaporan);

        btnHitungSHU.setText("Hitung SHU");
        pnlTombol.add(btnHitungSHU);

        btnSimpanHasil.setText("Simpan Hasil");
        pnlTombol.add(btnSimpanHasil);

        pnlAction.add(pnlTombol, java.awt.BorderLayout.EAST);

        add(pnlAction, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHitungSHU;
    private javax.swing.JButton btnLihatLaporan;
    private javax.swing.JButton btnSimpanHasil;
    private javax.swing.JComboBox<Integer> cmbTahunBuku;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblJudulSHU;
    private javax.swing.JLabel lblJumlahAnggota;
    private javax.swing.JLabel lblNamaJumlahAnggota;
    private javax.swing.JLabel lblNamaTotalSimpanan;
    private javax.swing.JLabel lblRincian;
    private javax.swing.JLabel lblTahun;
    private javax.swing.JLabel lblTotalSimpanan;
    private javax.swing.JPanel pnlAction;
    private javax.swing.JPanel pnlAtas;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlJumlahAnggota;
    private javax.swing.JPanel pnlPencarian;
    private javax.swing.JPanel pnlRincian;
    private utils.RoundedPanel pnlRingkasan;
    private javax.swing.JPanel pnlTabel;
    private javax.swing.JPanel pnlTombol;
    private javax.swing.JPanel pnlTotalSimpanan;
    private javax.swing.JScrollPane scrollSHU;
    private javax.swing.JTable tblSHU;
    private javax.swing.JTable tblTotal;
    private javax.swing.JTextField txtCariAnggota;
    // End of variables declaration//GEN-END:variables
}
