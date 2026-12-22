package dao;

import koneksi.Koneksi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    public boolean delete(long idTransaksi) throws SQLException {
        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM transaksi WHERE id_transaksi = ? AND jenis_transaksi='Lainnya' AND referensi_id IS NULL AND referensi_tabel IN ('biaya_shu','pendapatan_shu')")) {
            statement.setLong(1, idTransaksi);
            return statement.executeUpdate() == 1;
        }
    }

    public HasilTransaksi search(String jenis, java.sql.Date tanggal, String search) throws SQLException {
        return search(jenis,tanggal,search,null,null);
    }

    public void catat(boolean biaya,BigDecimal nilai,String ket,java.sql.Date tanggal) throws SQLException {
        if(nilai.signum()<=0 || nilai.scale()>2 || ket.isBlank() || tanggal==null)
            throw new IllegalArgumentException("Periksa tanggal, nominal dan keterangan.");
        try(var c=Koneksi.getConnection();var s=c.prepareStatement("""
            INSERT INTO transaksi(tanggal,jenis_transaksi,referensi_tabel,debet,kredit,keterangan,id_user)
            VALUES(?,'Lainnya',?,?,?,?,?)
            """)){
            s.setDate(1,tanggal);
            s.setString(2,biaya?"biaya_shu":"pendapatan_shu");
            s.setBigDecimal(3,biaya?BigDecimal.ZERO:nilai);
            s.setBigDecimal(4,biaya?nilai:BigDecimal.ZERO);
            s.setString(5,ket);
            s.setObject(6,utils.SesiLogin.getIdUser());
            s.executeUpdate();
        }
    }

    public HasilTransaksi search(String jenis, java.sql.Date tanggal, String search,Integer bulan,Integer tahun) throws SQLException {
        String sql = """
                SELECT t.id_transaksi, t.tanggal, t.jenis_transaksi, t.no_anggota, t.nama,
                       t.debet, t.kredit,t.keterangan,t.catatan,t.saldo_simpanan,t.bunga_persen,t.basis,
                       t.bunga,t.angsuran_per_bulan,t.sisa,t.bunga_diterima,t.referensi_tabel
                FROM (
                    SELECT tr.id_transaksi, tr.tanggal, a.no_anggota, a.nama, tr.debet, tr.kredit,
                           COALESCE(NULLIF(TRIM(js.nama_jenis), ''), tr.jenis_transaksi) AS jenis_transaksi,
                           tr.keterangan,
                           CASE
                             WHEN tr.catatan <> '' THEN tr.catatan
                             WHEN tr.jenis_transaksi='Simpanan' AND tr.debet>0 THEN 'Saldo bertambah'
                             WHEN tr.jenis_transaksi='Simpanan' AND tr.kredit>0 THEN 'Saldo berkurang'
                             WHEN tr.jenis_transaksi='Pinjaman' THEN 'Pinjaman aktif'
                             WHEN tr.jenis_transaksi='Angsuran' THEN
                               CASE
                                 WHEN tr.sisa=0 THEN 'Lunas'
                                 WHEN tr.sisa IS NULL OR COALESCE(tr.angsuran_per_bulan,0)<=0
                                      OR p.tenor_bulan IS NULL THEN 'Periksa referensi'
                                 ELSE CONCAT('Sisa ',
                                   CASE
                                     -- Jadwal reguler menyerap selisih pembulatan pada tagihan terakhir.
                                     WHEN MOD(p.kewajiban-tr.sisa,tr.angsuran_per_bulan)=0
                                       AND p.kewajiban-tr.sisa < p.tenor_bulan*tr.angsuran_per_bulan
                                     THEN p.tenor_bulan - ((p.kewajiban-tr.sisa) DIV tr.angsuran_per_bulan)
                                     ELSE ((tr.sisa*100-1) DIV (tr.angsuran_per_bulan*100))+1
                                   END, ' angsuran')
                               END
                             WHEN tr.referensi_tabel='biaya_shu' THEN 'Biaya operasional'
                             WHEN tr.referensi_tabel='pendapatan_shu' THEN 'Pendapatan tambahan'
                             ELSE COALESCE(tr.referensi_tabel,'')
                           END AS catatan,tr.saldo_simpanan,tr.bunga_persen,tr.basis,
                           tr.bunga,tr.angsuran_per_bulan,tr.sisa,tr.bunga_diterima,tr.referensi_tabel
                    FROM v_rincian tr
                    LEFT JOIN angsuran ang ON tr.jenis_transaksi='Angsuran'
                        AND tr.referensi_tabel='angsuran' AND ang.id_angsuran=tr.referensi_id
                    LEFT JOIN v_akad p ON p.id_pinjaman=ang.id_pinjaman AND p.id_anggota=tr.id_anggota
                    LEFT JOIN anggota a ON a.id_anggota = tr.id_anggota
                    LEFT JOIN simpanan s ON tr.jenis_transaksi = 'Simpanan'
                        AND tr.referensi_tabel = 'simpanan' AND s.id_simpanan = tr.referensi_id
                    LEFT JOIN jenis_simpanan js ON js.id_jenis_simpanan = s.id_jenis_simpanan
                ) t
                WHERE (? = '- Semua -' OR t.jenis_transaksi = ?)
                  AND (? IS NULL OR DATE(t.tanggal) = ?)
                  AND (
                    ? = ''
                    OR t.jenis_transaksi LIKE ?
                    OR COALESCE(t.no_anggota, '') LIKE ?
                    OR COALESCE(t.nama, '') LIKE ?
                    OR COALESCE(t.keterangan, '') LIKE ?
                    OR t.catatan LIKE ?
                    OR CAST(t.tanggal AS CHAR) LIKE ?
                  )
                AND (? IS NULL OR MONTH(t.tanggal)=?) AND (? IS NULL OR YEAR(t.tanggal)=?)
                ORDER BY t.tanggal,t.id_transaksi
                """;

        List<TransaksiRow> rows = new ArrayList<>();
        BigDecimal totalDebet = BigDecimal.ZERO;
        BigDecimal totalKredit = BigDecimal.ZERO;
        String keyword = search == null ? "" : search.trim();
        String likeSearch = "%" + keyword + "%";

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, jenis);
            statement.setString(2, jenis);
            statement.setDate(3, tanggal);
            statement.setDate(4, tanggal);
            statement.setString(5, keyword);
            statement.setString(6, likeSearch);
            statement.setString(7, likeSearch);
            statement.setString(8, likeSearch);
            statement.setString(9, likeSearch);
            statement.setString(10, likeSearch);
            statement.setString(11, likeSearch);
            statement.setObject(12,bulan);
            statement.setObject(13,bulan);
            statement.setObject(14,tahun);
            statement.setObject(15,tahun);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    BigDecimal debet = nolJikaNull(result.getBigDecimal("debet"));
                    BigDecimal kredit = nolJikaNull(result.getBigDecimal("kredit"));
                    totalDebet = totalDebet.add(debet);
                    totalKredit = totalKredit.add(kredit);

                    rows.add(new TransaksiRow(
                            result.getLong("id_transaksi"),
                            result.getTimestamp("tanggal"),
                            result.getString("jenis_transaksi"),
                            result.getString("no_anggota"),
                            result.getString("nama"),
                            debet,
                            kredit,
                            result.getString("keterangan"),result.getString("catatan"),
                            result.getBigDecimal("saldo_simpanan"),result.getBigDecimal("bunga_persen"),
                            result.getString("basis"),result.getBigDecimal("bunga"),
                            result.getBigDecimal("angsuran_per_bulan"),result.getBigDecimal("sisa"),
                            result.getBigDecimal("bunga_diterima"),result.getString("referensi_tabel")
                    ));
                }
            }
        }

        return new HasilTransaksi(rows, totalDebet, totalKredit);
    }

    private BigDecimal nolJikaNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public record HasilTransaksi(List<TransaksiRow> rows, BigDecimal totalDebet, BigDecimal totalKredit) {
    }

    public record TransaksiRow(
            long idTransaksi,
            java.sql.Timestamp tanggal,
            String jenisTransaksi,
            String noAnggota,
            String nama,
            BigDecimal debet,
            BigDecimal kredit,
            String keterangan,String catatan,BigDecimal saldo,BigDecimal tarif,String basis,
            BigDecimal bunga,BigDecimal cicilan,BigDecimal sisa,BigDecimal diterima,String sumber
    ) {
    }
}
