package view;

import dao.SHUDAO.Hasil;
import dao.SimpananDAO.Modal;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.swing.JRViewer;
import utils.LogoManager;

final class LaporanSHU {
    private LaporanSHU() {}

    static JasperPrint buat(Hasil h, boolean tersimpan) throws Exception {
        Locale id = Locale.forLanguageTag("id-ID");
        NumberFormat angka = NumberFormat.getNumberInstance(id);
        angka.setMaximumFractionDigits(2);
        Map<String,Object> params = new HashMap<>();
        params.put("LOGO_IMAGE", LogoManager.getUrl(LaporanSHU.class));
        params.put("TAHUN", String.valueOf(h.tahun()));
        boolean draft = h.alokasi() == null;
        params.put("STATUS", draft ? "Draft" : tersimpan ? "TERSIMPAN" : "SIMULASI");
        params.put("ANGGOTA", angka.format(h.saldo().size()));
        params.put("POKOK", angka.format(h.pokok()));
        params.put("WAJIB", angka.format(h.wajib()));
        params.put("TOTAL", angka.format(h.total()));
        params.put("PORSI", angka.format(h.totalPorsi()) + "%");
        params.put("ALOKASI", draft ? "-" : "Rp " + angka.format(h.alokasi()));
        params.put("DIBAGIKAN", draft ? "-" : angka.format(h.dibagikan()));
        params.put("CETAK", LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy",id)));
        Collection<Map<String,?>> rows = new ArrayList<>();
        for (int i=0; i<h.saldo().size(); i++) {
            Modal m = h.saldo().get(i);
            rows.add(Map.of("no", String.valueOf(i+1), "nomor", m.nomor(), "nama", m.nama(),
                    "pokok", angka.format(m.pokok()), "wajib", angka.format(m.wajib()),
                    "total", angka.format(m.total()), "porsi", angka.format(h.porsi().get(i))+"%",
                    "jasa", draft ? "-" : angka.format(h.jasa().get(i))));
        }
        try (InputStream template = LaporanSHU.class.getResourceAsStream("/resources/reports/ReportSHU.jasper")) {
            return JasperFillManager.fillReport(template, params, new JRMapCollectionDataSource(rows));
        }
    }

    static void preview(Component parent, JasperPrint print, int tahun) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Laporan SHU " + tahun, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JRViewer viewer = new JRViewer(print) {
            {
                JButton pdf = new JButton("Export PDF");
                pdf.addActionListener(e -> export(dialog, print, tahun));
                tlbToolBar.add(pdf);
            }
        };
        dialog.add(viewer);
        dialog.setResizable(true);
        dialog.setSize(Math.min(1150,owner.getWidth()),Math.min(830,owner.getHeight()));
        dialog.setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(viewer::setFitPageZoomRatio);
        dialog.setVisible(true);
        viewer.clear();
    }

    private static void export(JDialog dialog, JasperPrint print, int tahun) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("SHU-" + tahun + ".pdf"));
        if (chooser.showSaveDialog(dialog) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) file = new File(file + ".pdf");
        if (file.exists() && JOptionPane.showConfirmDialog(dialog, "Timpa file yang sudah ada?",
                "Export PDF", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            JasperExportManager.exportReportToPdfFile(print, file.getAbsolutePath());
        } catch (JRException ex) {
            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Export PDF", JOptionPane.ERROR_MESSAGE);
        }
    }
}
