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
                     "DELETE FROM transaksi WHERE id_transaksi = ?")) {
            statement.setLong(1, idTransaksi);
            return statement.executeUpdate() == 1;
        }
    }

    public HasilTransaksi search(String jenis, java.sql.Date tanggal, String search) throws SQLException {
        String sql = """
                SELECT t.id_transaksi, t.tanggal, t.jenis_transaksi, t.no_anggota, t.nama,
                       t.debet, t.kredit
                FROM (
                    SELECT tr.id_transaksi, tr.tanggal, a.no_anggota, a.nama, tr.debet, tr.kredit,
                           COALESCE(NULLIF(TRIM(js.nama_jenis), ''), tr.jenis_transaksi) AS jenis_transaksi,
                           tr.keterangan
                    FROM transaksi tr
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
                    OR CAST(t.tanggal AS CHAR) LIKE ?
                  )
                ORDER BY t.id_transaksi ASC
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
                            kredit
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
            BigDecimal kredit
    ) {
    }
}
