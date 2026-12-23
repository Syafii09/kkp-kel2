package dao;

import koneksi.Koneksi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PengaturanDAO {

    public Data getKonfigurasi() throws SQLException {
        pastikanKolomSimpananWajib();
        String sql = """
                SELECT nama_koperasi, alamat, no_telepon, email,
                       mata_uang, persen_bunga, simpanan_wajib
                FROM pengaturan_koperasi
                ORDER BY id_pengaturan
                LIMIT 1
                """;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return new Data(
                        result.getString("nama_koperasi"),
                        result.getString("alamat"),
                        result.getString("no_telepon"),
                        result.getString("email"),
                        result.getString("mata_uang"),
                        result.getBigDecimal("persen_bunga"),
                        result.getBigDecimal("simpanan_wajib")
                );
            }
            return Data.defaultData();
        }
    }

    public void simpanKonfigurasi(String mataUang, BigDecimal persenBunga, BigDecimal simpananWajib) throws SQLException {
        if (simpananWajib == null || simpananWajib.compareTo(SimpananDAO.MINIMAL_WAJIB) < 0)
            throw new SQLException("Minimum simpanan wajib tidak boleh di bawah Rp10.000.");
        simpanKonfigurasi(null, null, null, null, mataUang, persenBunga, simpananWajib);
    }

    public void simpanKonfigurasi(String namaKoperasi, String alamat, String noTelepon, String email,
            String mataUang, BigDecimal persenBunga, BigDecimal simpananWajib) throws SQLException {
        pastikanKolomSimpananWajib();
        String sql = """
                UPDATE pengaturan_koperasi
                SET nama_koperasi = COALESCE(?, nama_koperasi),
                    alamat        = COALESCE(?, alamat),
                    no_telepon    = COALESCE(?, no_telepon),
                    email         = COALESCE(?, email),
                    mata_uang     = ?,
                    persen_bunga  = ?,
                    simpanan_wajib = ?
                WHERE id_pengaturan = (
                    SELECT id_pengaturan FROM (
                        SELECT id_pengaturan FROM pengaturan_koperasi ORDER BY id_pengaturan LIMIT 1
                    ) AS target
                )
                """;

        String namaNorm = namaKoperasi == null || namaKoperasi.isBlank() ? null : namaKoperasi;
        String mataUangNorm = mataUang == null || mataUang.isBlank() ? "Rupiah(Rp)" : mataUang;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, namaNorm);
            statement.setString(2, alamat == null || alamat.isBlank() ? null : alamat);
            statement.setString(3, noTelepon == null || noTelepon.isBlank() ? null : noTelepon);
            statement.setString(4, email == null || email.isBlank() ? null : email);
            statement.setString(5, mataUangNorm);
            statement.setBigDecimal(6, persenBunga == null ? BigDecimal.ZERO : persenBunga);
            statement.setBigDecimal(7, simpananWajib == null ? BigDecimal.ZERO : simpananWajib);

            if (statement.executeUpdate() == 0) {
                insertDefault(connection, namaKoperasi, alamat, noTelepon, email, mataUang, persenBunga, simpananWajib);
            }
        }
    }

    private void insertDefault(Connection connection, String namaKoperasi, String alamat,
            String noTelepon, String email, String mataUang,
            BigDecimal persenBunga, BigDecimal simpananWajib) throws SQLException {
        String sql = """
                INSERT INTO pengaturan_koperasi (
                    nama_koperasi, alamat, no_telepon, email,
                    mata_uang, persen_bunga, simpanan_wajib, tahun_buku
                ) VALUES (?, ?, ?, ?, ?, ?, ?, YEAR(CURDATE()))
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, namaKoperasi == null || namaKoperasi.isBlank() ? "Koperasi Raya Abadi Saudara" : namaKoperasi);
            statement.setString(2, alamat);
            statement.setString(3, noTelepon);
            statement.setString(4, email);
            statement.setString(5, mataUang == null || mataUang.isBlank() ? "Rupiah(Rp)" : mataUang);
            statement.setBigDecimal(6, persenBunga == null ? BigDecimal.ZERO : persenBunga);
            statement.setBigDecimal(7, simpananWajib == null ? BigDecimal.ZERO : simpananWajib);
            statement.executeUpdate();
        }
    }

    private void pastikanKolomSimpananWajib() throws SQLException {
        String cekSql = """
                SELECT COUNT(*) AS total
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = 'pengaturan_koperasi'
                  AND COLUMN_NAME = 'simpanan_wajib'
                """;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement cek = connection.prepareStatement(cekSql);
             ResultSet result = cek.executeQuery()) {
            if (result.next() && result.getInt("total") > 0) {
                return;
            }

            try (PreparedStatement alter = connection.prepareStatement("""
                    ALTER TABLE pengaturan_koperasi
                    ADD COLUMN simpanan_wajib decimal(15,2) NOT NULL DEFAULT 0.00 AFTER persen_bunga
                    """)) {
                alter.executeUpdate();
            }
        }
    }

    public record Data(String namaKoperasi, String alamat, String noTelepon, String email,
                       String mataUang, BigDecimal persenBunga, BigDecimal simpananWajib) {
        public Data {
            namaKoperasi = namaKoperasi == null || namaKoperasi.isBlank() ? "Koperasi Raya Abadi Saudara" : namaKoperasi;
            mataUang     = mataUang == null || mataUang.isBlank() ? "Rupiah(Rp)" : mataUang;
            persenBunga  = persenBunga == null ? BigDecimal.ZERO : persenBunga;
            simpananWajib = simpananWajib == null ? BigDecimal.ZERO : simpananWajib;
        }

        public static Data defaultData() {
            return new Data("Koperasi Raya Abadi Saudara", null, null, null,
                            "Rupiah(Rp)", BigDecimal.ZERO, BigDecimal.ZERO);
        }
    }
}
