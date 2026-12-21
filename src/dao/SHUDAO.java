package dao;

import dao.SimpananDAO.Modal;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import koneksi.Koneksi;
import static java.math.BigDecimal.ZERO;

public class SHUDAO {
    public record Hasil(int tahun, List<Modal> saldo, BigDecimal pokok, BigDecimal wajib,
            List<BigDecimal> porsi, BigDecimal alokasi, List<BigDecimal> jasa, LocalDateTime waktu) {
        public BigDecimal total() { return pokok.add(wajib); }
        public BigDecimal totalPorsi() { return porsi.stream().reduce(ZERO, BigDecimal::add); }
        public BigDecimal dibagikan() { return jasa.stream().reduce(ZERO, BigDecimal::add); }
    }

    public static Hasil hitung(int tahun, List<Modal> saldo, BigDecimal dana) {
        BigDecimal pokok = ZERO, wajib = ZERO;
        for (Modal m : saldo) {
            if (m.pokok().signum() < 0 || m.wajib().signum() < 0)
                throw new IllegalArgumentException("Saldo negatif untuk " + m.nomor());
            pokok = pokok.add(m.pokok());
            wajib = wajib.add(m.wajib());
        }
        if (dana != null) {
            dana = dana.setScale(0);
            if (dana.signum() < 0 || dana.precision() > 20 || pokok.add(wajib).signum() == 0)
                throw new IllegalArgumentException("Periksa alokasi dan total simpanan.");
        }
        // Bagikan 10.000 satuan 0,01% agar jumlah persentase yang tampil tepat 100%.
        List<BigDecimal> porsi = bagi(saldo, BigDecimal.valueOf(10000)).stream()
                .map(n -> n.movePointLeft(2)).toList();
        List<BigDecimal> jasa = dana == null ? List.of() : List.copyOf(bagi(saldo, dana));
        return new Hasil(tahun, List.copyOf(saldo), pokok, wajib, porsi, dana, jasa, LocalDateTime.now());
    }

    // Metode sisa terbesar. Jika sama, urutan nomor anggota menentukan penerima sisa rupiah.
    private static List<BigDecimal> bagi(List<Modal> data, BigDecimal dana) {
        BigDecimal total = data.stream().map(Modal::total).reduce(ZERO, BigDecimal::add);
        if (total.signum() == 0) return java.util.Collections.nCopies(data.size(), ZERO);
        List<BigDecimal> hasil = new ArrayList<>();
        List<BigDecimal> sisa = new ArrayList<>();
        List<Integer> urutan = new ArrayList<>();
        BigDecimal kurang = dana;
        for (Modal m : data) {
            BigDecimal[] bagian = m.total().multiply(dana).divideAndRemainder(total);
            urutan.add(hasil.size());
            hasil.add(bagian[0]);
            sisa.add(bagian[1]);
            kurang = kurang.subtract(bagian[0]);
        }
        urutan.sort(Comparator.comparing(sisa::get,Comparator.reverseOrder()));
        int n = kurang.intValueExact();
        for (int i=0; i<n; i++) {
            int k = urutan.get(i);
            hasil.set(k,hasil.get(k).add(BigDecimal.ONE));
        }
        return hasil;
    }


    public record Ringkasan(Hasil hasil, boolean tersimpan) {}

    public Ringkasan proses(int tahun, BigDecimal manual, boolean simpan) throws SQLException {
        try (Connection db = Koneksi.getConnection()) {
            db.setTransactionIsolation(simpan ? Connection.TRANSACTION_SERIALIZABLE
                    : Connection.TRANSACTION_REPEATABLE_READ);
            db.setAutoCommit(false);
            try {
                Ringkasan data = proses(db, tahun, manual, simpan);
                db.commit();
                return data;
            } catch (SQLException | RuntimeException ex) {
                db.rollback();
                throw ex;
            }
        }
    }

    Ringkasan proses(Connection db, int tahun, BigDecimal manual, boolean simpan) throws SQLException {
        List<Modal> saldo = new SimpananDAO().getModal(db, tahun);
        BigDecimal dana = manual;
        int jumlah = 0;
        boolean cocok = true;
        String sql = """
                SELECT s.id_anggota, s.pokok, s.wajib, s.alokasi
                FROM shu_anggota s JOIN anggota a ON a.id_anggota=s.id_anggota
                WHERE s.tahun_buku=? AND s.aktif=1 ORDER BY a.no_anggota
                """;
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, tahun);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal lama = rs.getBigDecimal("alokasi");
                    if (manual == null && lama != null) {
                        if (dana != null && dana.compareTo(lama) != 0)
                            throw new SQLException("Alokasi tahun buku tidak konsisten.");
                        dana = lama;
                    }
                    cocok &= jumlah < saldo.size() && saldo.get(jumlah).id() == rs.getInt(1)
                            && saldo.get(jumlah).pokok().compareTo(rs.getBigDecimal(2)) == 0
                            && saldo.get(jumlah).wajib().compareTo(rs.getBigDecimal(3)) == 0
                            && java.util.Objects.equals(dana, lama);
                    jumlah++;
                }
            }
        }
        Hasil hasil = hitung(tahun, saldo, saldo.isEmpty() ? null : dana);
        if (!simpan) return new Ringkasan(hasil, cocok && jumlah == saldo.size() && jumlah > 0);
        if (saldo.isEmpty()) throw new SQLException("Tidak ada saldo simpanan untuk tahun " + tahun + ".");
        tulis(db, hasil);
        return new Ringkasan(hasil, true);
    }

    // Anggota yang saldonya menjadi nol tidak lagi termasuk hasil periode ini.
    static void tulis(Connection db, Hasil h) throws SQLException {
        if (h.alokasi() == null) {
            try (PreparedStatement cek = db.prepareStatement(
                    "SELECT 1 FROM shu_anggota WHERE tahun_buku=? AND alokasi IS NOT NULL LIMIT 1 FOR UPDATE")) {
                cek.setInt(1, h.tahun());
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) throw new SQLException("Draft tidak dapat menggantikan hasil yang sudah dihitung.");
                }
            }
        }
        try (PreparedStatement ps = db.prepareStatement("UPDATE shu_anggota SET aktif=0 WHERE tahun_buku=?")) {
            ps.setInt(1, h.tahun());
            ps.executeUpdate();
        }
        String sql = """
                INSERT INTO shu_anggota
                (tahun_buku,id_anggota,pokok,wajib,total_simpanan,porsi,alokasi,jasa_modal,tanggal_hitung)
                VALUES (?,?,?,?,?,?,?,?,?)
                ON DUPLICATE KEY UPDATE pokok=VALUES(pokok), wajib=VALUES(wajib),
                total_simpanan=VALUES(total_simpanan), porsi=VALUES(porsi), alokasi=VALUES(alokasi),
                jasa_modal=VALUES(jasa_modal), tanggal_hitung=VALUES(tanggal_hitung), aktif=1
                """;
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            for (int i=0; i<h.saldo().size(); i++) {
                Modal m = h.saldo().get(i);
                ps.setInt(1,h.tahun());
                ps.setInt(2,m.id());
                ps.setBigDecimal(3,m.pokok());
                ps.setBigDecimal(4,m.wajib());
                ps.setBigDecimal(5,m.total());
                ps.setBigDecimal(6,h.porsi().get(i));
                ps.setBigDecimal(7,h.alokasi());
                ps.setBigDecimal(8,h.alokasi() == null ? null : h.jasa().get(i));
                ps.setTimestamp(9,Timestamp.valueOf(h.waktu()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
