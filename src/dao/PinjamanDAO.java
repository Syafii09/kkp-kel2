package dao;

import koneksi.Koneksi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import utils.SesiLogin;

public class PinjamanDAO {
    private final DatabaseMigrationDAO migrationDAO = new DatabaseMigrationDAO();

    public List<AnggotaPilihan> getAnggotaAktif() throws SQLException {
        String sql = """
                SELECT no_anggota, nama
                FROM anggota
                WHERE status = 'Aktif'
                ORDER BY id_anggota ASC
                """;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<AnggotaPilihan> data = new ArrayList<>();
            while (result.next()) {
                data.add(new AnggotaPilihan(result.getString("no_anggota"), result.getString("nama")));
            }
            return data;
        }
    }

    public String simpan(String noAnggota, BigDecimal jumlah, int bulan,
                         String tujuan, String jaminan) throws SQLException {
        BigDecimal tarif = BigDecimal.valueOf(Akad.tarif(bulan));
        Akad akad = Akad.hitung(jumlah, bulan, tarif);
        boolean wajib = jumlah.compareTo(BigDecimal.valueOf(10_000_000)) >= 0;
        if (wajib && (jaminan == null || jaminan.isBlank()))
            throw new IllegalArgumentException("Jaminan wajib mulai Rp10 juta.");

        try (Connection c = Koneksi.getConnection()) {
            migrationDAO.pastikanKolomPetugasTransaksi(c);
            c.setAutoCommit(false);
            try {
                int anggota = getIdAnggota(c, noAnggota);
                String nomor = buatNoPinjaman(c);
                int pinjaman = insertPinjaman(c, nomor, anggota, jumlah, bulan, tarif, akad.angsuran(), tujuan);
                if (wajib) {
                    try (PreparedStatement agunan = c.prepareStatement("""
                            INSERT INTO agunan (id_pinjaman, jenis_agunan, tanggal, deskripsi)
                            VALUES (?, ?, CURDATE(), ?)
                            """)) {
                        agunan.setInt(1, pinjaman);
                        agunan.setString(2, jaminan);
                        agunan.setString(3, tujuan);
                        agunan.executeUpdate();
                    }
                }
                insertTransaksiPinjaman(c, anggota, pinjaman, jumlah, tujuan);
                c.commit();
                return nomor;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    // Pengajuan versi lama hanya ditampilkan sebagai riwayat, tanpa pencairan otomatis.
    public List<PinjamanRow> searchByAnggota(String noAnggota, String keyword) throws SQLException {
        String sql = """
                SELECT p.no_pinjaman, a.no_anggota, a.nama, p.tanggal_pinjaman,
                       p.diajukan,p.jumlah_pinjaman, p.tenor_bulan, p.angsuran_per_bulan, p.status
                FROM (
                    SELECT id_anggota, no_pinjaman, tanggal_pinjaman, diajukan,
                           jumlah_pinjaman, tenor_bulan, angsuran_per_bulan, status, id_pinjaman urut
                    FROM v_akad
                    UNION ALL
                    SELECT id_anggota, CONCAT('#',id_pengajuan), DATE(diajukan), nominal,
                           NULL, tenor, NULL, keputusan, id_pengajuan
                    FROM pengajuan_tenor
                    WHERE id_pinjaman IS NULL AND keputusan IN ('Pengajuan','Ditolak')
                ) p JOIN anggota a ON a.id_anggota = p.id_anggota
                WHERE a.no_anggota = COALESCE(NULLIF(?,''),a.no_anggota)
                  AND (? = ''
                       OR p.no_pinjaman LIKE ?
                       OR a.no_anggota LIKE ?
                       OR a.nama LIKE ?
                       OR p.status LIKE ?
                       OR CAST(p.tanggal_pinjaman AS CHAR) LIKE ?)
                ORDER BY p.tanggal_pinjaman, p.urut, p.no_pinjaman
                """;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String search = keyword == null ? "" : keyword.trim();
            String likeSearch = "%" + search + "%";
            statement.setString(1, noAnggota);
            statement.setString(2, search);
            statement.setString(3, likeSearch);
            statement.setString(4, likeSearch);
            statement.setString(5, likeSearch);
            statement.setString(6, likeSearch);
            statement.setString(7, likeSearch);

            try (ResultSet result = statement.executeQuery()) {
                List<PinjamanRow> data = new ArrayList<>();
                while (result.next()) {
                    data.add(new PinjamanRow(
                            result.getString("no_pinjaman"),
                            result.getString("nama"),
                            result.getDate("tanggal_pinjaman"),
                            result.getBigDecimal("diajukan"), result.getBigDecimal("jumlah_pinjaman"),
                            result.getInt("tenor_bulan"),
                            result.getBigDecimal("angsuran_per_bulan"),
                            result.getString("status")
                    ));
                }
                return data;
            }
        }
    }

    private int getIdAnggota(Connection connection, String noAnggota) throws SQLException {
        String sql = "SELECT id_anggota FROM anggota WHERE no_anggota = ? AND status = 'Aktif' LIMIT 1 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noAnggota);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("id_anggota");
                }
            }
        }
        throw new SQLException("Anggota tidak ditemukan atau tidak aktif.");
    }

    private String buatNoPinjaman(Connection connection) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(no_pinjaman,3) AS UNSIGNED)),0)+1 AS nomor FROM pinjaman WHERE no_pinjaman REGEXP '^PJ[0-9]+$'";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return String.format("PJ%04d", result.getInt("nomor"));
            }
        }
        return "PJ0001";
    }

    private int insertPinjaman(Connection connection, String noPinjaman, int idAnggota,
            BigDecimal jumlahPinjaman, int tenor, BigDecimal bungaPersen,
            BigDecimal angsuranPerBulan, String tujuan) throws SQLException {
        String sql = """
                INSERT INTO pinjaman (
                  no_pinjaman, id_anggota, tanggal_pinjaman, jumlah_pinjaman,
                  tenor_bulan, bunga_persen, angsuran_per_bulan, tujuan, status
                ) VALUES (?, ?, CURDATE(), ?, ?, ?, ?, ?, 'Aktif')
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, noPinjaman);
            statement.setInt(2, idAnggota);
            statement.setBigDecimal(3, jumlahPinjaman);
            statement.setInt(4, tenor);
            statement.setBigDecimal(5, bungaPersen);
            statement.setBigDecimal(6, angsuranPerBulan);
            statement.setString(7, tujuan);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("ID pinjaman gagal dibuat.");
    }

    private void insertTransaksiPinjaman(Connection connection, int idAnggota, int idPinjaman,
            BigDecimal jumlahPinjaman, String tujuan) throws SQLException {
        String sql = """
                INSERT INTO transaksi (
                  jenis_transaksi, id_anggota, id_user, referensi_tabel, referensi_id, debet, kredit, keterangan
                ) VALUES ('Pinjaman', ?, ?, 'pinjaman', ?, 0, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnggota);
            statement.setObject(2, SesiLogin.getIdUser());
            statement.setInt(3, idPinjaman);
            statement.setBigDecimal(4, jumlahPinjaman);
            statement.setString(5, tujuan);
            statement.executeUpdate();
        }
    }

    public record AnggotaPilihan(String noAnggota, String nama) {
        public String pilihan() {
            return noAnggota + " - " + nama;
        }
    }

    public record PinjamanRow(String nomor, String nama, Date tanggalPinjaman, BigDecimal diajukan, BigDecimal jumlah,
                              int tenor, BigDecimal angsuranPerBulan, String status) {
    }
}
