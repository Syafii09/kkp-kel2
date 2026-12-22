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
    public record Estimasi(BigDecimal bunga, BigDecimal pendapatan, BigDecimal biaya, int bermasalah) {
        public BigDecimal neto() { return bunga.add(pendapatan).subtract(biaya); }

    }

    public Estimasi estimasi(int tahun) throws SQLException {
        try (var db=Koneksi.getConnection()) { return estimasi(db,tahun); }
    }

    private Estimasi estimasi(Connection db, int tahun) throws SQLException {
        try (var ps=db.prepareStatement("""
                SELECT COALESCE(SUM(bunga),0), COALESCE(SUM(pendapatan),0), COALESCE(SUM(biaya),0),
                       (SELECT COUNT(*) FROM v_rincian WHERE YEAR(tanggal)=? AND catatan <> '')
                FROM v_shu WHERE YEAR(tanggal)=?
                """)) {
            ps.setInt(1,tahun);
            ps.setInt(2,tahun);
            try(var rs=ps.executeQuery()) {
                rs.next();
                return new Estimasi(rs.getBigDecimal(1),rs.getBigDecimal(2),rs.getBigDecimal(3),rs.getInt(4));
            }
        }
    }

    public record Hasil(int tahun, List<Modal> saldo, BigDecimal pokok, BigDecimal wajib,
            List<BigDecimal> porsi, BigDecimal alokasi, List<BigDecimal> jasa, LocalDateTime waktu) {
        public BigDecimal total() { return pokok.add(wajib); }
        public BigDecimal totalPorsi() { return porsi.stream().reduce(ZERO, BigDecimal::add); }
        public BigDecimal dibagikan() { return jasa.stream().reduce(ZERO, BigDecimal::add); }
    }

    private static Hasil draf(int tahun, List<Modal> saldo) {
        BigDecimal pokok = ZERO, wajib = ZERO;
        for (Modal m : saldo) {
            if (m.pokok().signum() < 0 || m.wajib().signum() < 0)
                throw new IllegalArgumentException("Saldo negatif untuk " + m.nomor());
            pokok = pokok.add(m.pokok());
            wajib = wajib.add(m.wajib());
        }
        // Bagikan 10.000 satuan 0,01% agar jumlah persentase yang tampil tepat 100%.
        List<BigDecimal> porsi = bagi(saldo, BigDecimal.valueOf(10000)).stream()
                .map(n -> n.movePointLeft(2)).toList();
        return new Hasil(tahun,List.copyOf(saldo),pokok,wajib,porsi,null,List.of(),LocalDateTime.now());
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
            hasil.add(bagian[0].setScale(0));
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

    public Ringkasan proses(int tahun, boolean simpan) throws SQLException {
        try (Connection db = Koneksi.getConnection()) {
            db.setTransactionIsolation(simpan ? Connection.TRANSACTION_SERIALIZABLE
                    : Connection.TRANSACTION_REPEATABLE_READ);
            db.setAutoCommit(false);
            try {
                Hasil lama = bacaArsip(db,tahun);
                if (lama != null && lama.alokasi() != null) {
                    if (simpan) throw new SQLException("Hasil SHU lama hanya dapat dilihat. Draf tidak dapat menimpanya.");
                    db.commit();
                    return new Ringkasan(lama,true);
                }
                Hasil hasil = draf(tahun,new SimpananDAO().getModal(db,tahun));
                boolean cocok = lama!=null && lama.saldo().equals(hasil.saldo()) && lama.porsi().equals(hasil.porsi());
                if (simpan) {
                    if (hasil.saldo().isEmpty()) throw new SQLException("Tidak ada simpanan pada tahun "+tahun+".");
                    if (!cocok) tulis(db,hasil);
                }
                db.commit();
                return new Ringkasan(hasil,simpan || cocok);
            } catch (SQLException | RuntimeException ex) {
                db.rollback();
                throw ex;
            }
        }
    }

    // Laporan tersimpan memakai nilai historis, termasuk pembulatan jasa per anggota.
    private Hasil bacaArsip(Connection db, int tahun) throws SQLException {
        var saldo = new ArrayList<Modal>();
        var porsi = new ArrayList<BigDecimal>();
        var jasa = new ArrayList<BigDecimal>();
        BigDecimal dana = null, pokok = ZERO, wajib = ZERO;
        LocalDateTime waktu = null;
        try (var ps = db.prepareStatement("""
                SELECT s.*,a.no_anggota,a.nama FROM shu_anggota s JOIN anggota a USING(id_anggota)
                WHERE s.tahun_buku=? AND s.aktif=1 ORDER BY a.no_anggota
                """)) {
            ps.setInt(1,tahun);
            try (var rs=ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal alokasi = rs.getBigDecimal("alokasi");
                    if (!saldo.isEmpty() && !java.util.Objects.equals(dana,alokasi))
                        throw new SQLException("Alokasi tahun buku tidak konsisten.");
                    dana = alokasi;
                    waktu = rs.getTimestamp("tanggal_hitung").toLocalDateTime();
                    var m = new Modal(rs.getInt("id_anggota"),rs.getString("no_anggota"),rs.getString("nama"),
                            rs.getBigDecimal("pokok"),rs.getBigDecimal("wajib"));
                    saldo.add(m);
                    pokok = pokok.add(m.pokok());
                    wajib = wajib.add(m.wajib());
                    porsi.add(rs.getBigDecimal("porsi"));
                    if (dana != null) jasa.add(rs.getBigDecimal("jasa_modal"));
                }
            }
        }
        return saldo.isEmpty() ? null : new Hasil(tahun,List.copyOf(saldo),pokok,wajib,
                List.copyOf(porsi),dana,List.copyOf(jasa),waktu);
    }

    // Anggota yang saldonya menjadi nol tidak lagi termasuk hasil periode ini.
    private static void tulis(Connection db, Hasil h) throws SQLException {
        if (h.alokasi()!=null) throw new SQLException("Hanya draf yang bisa disimpan.");
        {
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
                ps.setNull(7, Types.DECIMAL);
                ps.setNull(8, Types.DECIMAL);
                ps.setTimestamp(9,Timestamp.valueOf(h.waktu()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
