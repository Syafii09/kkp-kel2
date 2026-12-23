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

public class SimpananDAO {
    private final DatabaseMigrationDAO migrationDAO = new DatabaseMigrationDAO();

    public record Modal(int id, String nomor, String nama, BigDecimal pokok, BigDecimal wajib) {
        public BigDecimal total() {
            return pokok.add(wajib);
        }
    }

    // Seperti getSaldoSimpananAnggota, nominal adalah mutasi, saldo adalah saldo berjalan.
    public List<Modal> getModal(int tahun) throws SQLException {
        try (Connection db = Koneksi.getConnection()) {
            return getModal(db, tahun);
        }
    }

    List<Modal> getModal(Connection db, int tahun) throws SQLException {
        String sql = """
                SELECT a.id_anggota, a.no_anggota, a.nama,
                    SUM(CASE WHEN j.nama_jenis = 'Simpanan Pokok' THEN s.nominal ELSE 0 END) AS pokok,
                    SUM(CASE WHEN j.nama_jenis = 'Simpanan Wajib' THEN s.nominal ELSE 0 END) AS wajib
                FROM anggota a
                LEFT JOIN simpanan s ON a.id_anggota = s.id_anggota AND s.tanggal <= ?
                LEFT JOIN jenis_simpanan j ON j.id_jenis_simpanan = s.id_jenis_simpanan
                GROUP BY a.id_anggota, a.no_anggota, a.nama
                HAVING pokok <> 0 OR wajib <> 0
                ORDER BY a.no_anggota
                """;
        Date akhir = Date.valueOf(java.time.LocalDate.of(tahun, 12, 31));
        List<Modal> data = new ArrayList<>();
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setDate(1, akhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(new Modal(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getBigDecimal(4), rs.getBigDecimal(5)));
                }
            }
        }
        return data;
    }

    public List<String> getJenisSimpanan() throws SQLException {
        String sql = "SELECT nama_jenis FROM jenis_simpanan WHERE nama_jenis IN ('Simpanan Pokok','Simpanan Wajib') ORDER BY nama_jenis";

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<String> data = new ArrayList<>();
            while (result.next()) {
                data.add(result.getString("nama_jenis"));
            }
            return data;
        }
    }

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

    // Kebijakan demo koperasi: satu setoran pokok penuh, wajib per bulan kalender.
    public static final BigDecimal MINIMAL_WAJIB = BigDecimal.valueOf(10_000);
    private static final BigDecimal TARIF_POKOK = BigDecimal.valueOf(1_000_000);

    public record Tagihan(BigDecimal nominal, String judul, String kendala) {
        public boolean bisaDisimpan() { return kendala == null; }
    }

    public Tagihan tagihan(String nomor, String jenis) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return tagihan(c, nomor, jenis);
        }
    }

    private Tagihan tagihan(Connection c, String nomor, String jenis) throws SQLException {
        boolean pokok = "Simpanan Pokok".equals(jenis);
        if (!pokok && !"Simpanan Wajib".equals(jenis))
            throw new SQLException("Pilih Simpanan Pokok atau Simpanan Wajib.");
        String sql = """
                SELECT CURDATE() hari,
                    (SELECT simpanan_wajib FROM pengaturan_koperasi ORDER BY id_pengaturan LIMIT 1) wajib,
                    COALESCE(MAX(j.nama_jenis='Simpanan Pokok'),0) sudah_pokok,
                    SUM(CASE WHEN j.nama_jenis='Simpanan Wajib' AND EXTRACT(YEAR_MONTH FROM s.tanggal)
                        = EXTRACT(YEAR_MONTH FROM CURDATE()) THEN s.nominal END) dibayar_wajib
                FROM anggota a LEFT JOIN simpanan s ON s.id_anggota=a.id_anggota
                LEFT JOIN jenis_simpanan j ON j.id_jenis_simpanan=s.id_jenis_simpanan
                WHERE a.no_anggota=? AND a.status='Aktif'
                GROUP BY a.id_anggota
                """;
        try (var ps = c.prepareStatement(sql)) {
            ps.setString(1,nomor);
            try (var rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Anggota tidak ditemukan atau tidak aktif.");
                boolean terdaftar = rs.getBoolean("sudah_pokok");
                if (pokok) return new Tagihan(TARIF_POKOK,"Pokok",
                        terdaftar ? "Simpanan pokok sudah dibayar." : null);
                var bulan = rs.getDate("hari").toLocalDate().format(
                        java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.forLanguageTag("id-ID")));
                BigDecimal tarif = rs.getBigDecimal("wajib");
                tarif = tarif == null ? MINIMAL_WAJIB : tarif.max(MINIMAL_WAJIB);
                BigDecimal dibayar = rs.getBigDecimal("dibayar_wajib");
                String masalah = null;
                if (!terdaftar) masalah = "Bayar simpanan pokok dahulu.";
                else if (dibayar != null)
                    return new Tagihan(dibayar, "Wajib " + bulan, "Wajib " + bulan + " sudah dibayar.");
                return new Tagihan(tarif,"Wajib " + bulan,masalah);
            }
        }
    }

    public void insert(String noAnggota, String jenisSimpanan, BigDecimal nominal, String keterangan) throws SQLException {
        if (nominal == null || nominal.signum() <= 0 || nominal.scale() > 2)
            throw new SQLException("Nominal harus positif dengan maksimal dua angka desimal.");
        if (!"Simpanan Pokok".equals(jenisSimpanan) && !"Simpanan Wajib".equals(jenisSimpanan)) {
            throw new SQLException("Pilih Simpanan Pokok atau Simpanan Wajib.");
        }
        try (Connection connection = Koneksi.getConnection()) {
            migrationDAO.pastikanKolomPetugasTransaksi(connection);
            connection.setAutoCommit(false);

            try {
                // Kunci baris anggota sebelum membaca setoran agar dua klik tidak lolos bersamaan.
                int idAnggota = getIdAnggota(connection, noAnggota);
                var tagihan = tagihan(connection, noAnggota, jenisSimpanan);
                if (!tagihan.bisaDisimpan()) throw new SQLException(tagihan.kendala());
                if ("Simpanan Wajib".equals(jenisSimpanan) && nominal.compareTo(tagihan.nominal()) < 0)
                    throw new SQLException("Simpanan wajib minimal Rp" + tagihan.nominal().stripTrailingZeros().toPlainString() + ".");
                if ("Simpanan Pokok".equals(jenisSimpanan) && nominal.compareTo(tagihan.nominal()) != 0)
                    throw new SQLException("Nominal tidak sesuai tarif. Pilih ulang jenis simpanan.");
                if (keterangan == null || keterangan.isBlank())
                    keterangan = "Setoran simpanan " + tagihan.judul();
                int idJenisSimpanan = getIdJenisSimpanan(connection, jenisSimpanan);
                BigDecimal saldoBaru = getSaldoSimpananAnggota(connection, idAnggota).add(nominal);
                int idSimpanan = insertSimpanan(connection, idAnggota, idJenisSimpanan, nominal, saldoBaru, keterangan);
                insertTransaksiSimpanan(connection, idAnggota, idSimpanan, nominal, keterangan);
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public List<SimpananRow> searchByAnggota(String noAnggota, String keyword) throws SQLException {
        String sql = """
                SELECT s.tanggal, a.no_anggota, a.nama, js.nama_jenis, s.nominal, s.saldo, s.keterangan
                FROM simpanan s
                JOIN anggota a ON a.id_anggota = s.id_anggota
                JOIN jenis_simpanan js ON js.id_jenis_simpanan = s.id_jenis_simpanan
                WHERE a.no_anggota = ?
                  AND (? = ''
                       OR a.no_anggota LIKE ?
                       OR a.nama LIKE ?
                       OR js.nama_jenis LIKE ?
                       OR COALESCE(s.keterangan, '') LIKE ?
                       OR CAST(s.tanggal AS CHAR) LIKE ?)
                ORDER BY s.id_simpanan ASC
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
                List<SimpananRow> data = new ArrayList<>();
                while (result.next()) {
                    data.add(new SimpananRow(
                            result.getDate("tanggal"),
                            result.getString("nama_jenis"),
                            result.getBigDecimal("nominal"),
                            result.getBigDecimal("saldo")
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

    private int getIdJenisSimpanan(Connection connection, String namaJenis) throws SQLException {
        String sql = "SELECT id_jenis_simpanan FROM jenis_simpanan WHERE nama_jenis = ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, namaJenis);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("id_jenis_simpanan");
                }
            }
        }
        throw new SQLException("Jenis simpanan tidak ditemukan.");
    }

    private BigDecimal getSaldoSimpananAnggota(Connection connection, int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(nominal), 0) AS saldo FROM simpanan WHERE id_anggota = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnggota);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBigDecimal("saldo") : BigDecimal.ZERO;
            }
        }
    }

    private int insertSimpanan(Connection connection, int idAnggota, int idJenisSimpanan,
            BigDecimal nominal, BigDecimal saldoBaru, String keterangan) throws SQLException {
        String sql = """
                INSERT INTO simpanan (id_anggota, id_jenis_simpanan, tanggal, nominal, saldo, keterangan)
                VALUES (?, ?, CURDATE(), ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, idAnggota);
            statement.setInt(2, idJenisSimpanan);
            statement.setBigDecimal(3, nominal);
            statement.setBigDecimal(4, saldoBaru);
            statement.setString(5, keterangan);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("ID simpanan gagal dibuat.");
    }

    private void insertTransaksiSimpanan(Connection connection, int idAnggota, int idSimpanan,
            BigDecimal nominal, String keterangan) throws SQLException {
        String sql = """
                INSERT INTO transaksi (
                  jenis_transaksi, id_anggota, id_user, referensi_tabel, referensi_id, debet, kredit, keterangan
                ) VALUES ('Simpanan', ?, ?, 'simpanan', ?, ?, 0, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnggota);
            statement.setObject(2, SesiLogin.getIdUser());
            statement.setInt(3, idSimpanan);
            statement.setBigDecimal(4, nominal);
            statement.setString(5, keterangan);
            statement.executeUpdate();
        }
    }

    public record AnggotaPilihan(String noAnggota, String nama) {
        public String pilihan() {
            return noAnggota + " - " + nama;
        }
    }

    public record SimpananRow(Date tanggal, String namaJenis, BigDecimal nominal, BigDecimal saldo) {
    }
}
