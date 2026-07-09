package dao;

import koneksi.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class NomorAnggotaDAO {

    private static final String SEQUENCE_ANGGOTA = "anggota";

    /**
     * Baca nomor berikutnya TANPA mengubah sequence — aman untuk preview di form.
     * Gunakan ini hanya untuk menampilkan nomor di UI sebelum data benar-benar disimpan.
     */
    public String peekNoAnggotaBerikutnya() throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            pastikanTabelNomorAnggota(connection);
            int nomorTerakhir = getNomorTerakhir(connection);
            return String.format("A_%03d", nomorTerakhir + 1);
        }
    }

    /**
     * Ambil & increment sequence — panggil HANYA saat benar-benar menyimpan anggota baru.
     */
    public String ambilNoAnggotaBerikutnya() throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            boolean autoCommitLama = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                String noAnggota = ambilNoAnggotaBerikutnya(connection);
                connection.commit();
                return noAnggota;
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(autoCommitLama);
            }
        }
    }

    public String ambilNoAnggotaBerikutnya(Connection connection) throws SQLException {
        pastikanTabelNomorAnggota(connection);

        int nomorTerakhir = getNomorTerakhirForUpdate(connection);
        int nomorBerikutnya = nomorTerakhir + 1;
        updateNomorTerakhir(connection, nomorBerikutnya);

        return String.format("A_%03d", nomorBerikutnya);
    }

    private void pastikanTabelNomorAnggota(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS nomor_anggota_sequence (
                        nama_sequence varchar(50) NOT NULL,
                        nomor_terakhir int(11) NOT NULL DEFAULT 0,
                        updated_at timestamp NULL DEFAULT NULL ON UPDATE current_timestamp(),
                        PRIMARY KEY (nama_sequence)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
        }

        int nomorTerbesar = hitungNomorTerbesarAnggota(connection);
        String sql = """
                INSERT INTO nomor_anggota_sequence (nama_sequence, nomor_terakhir)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE nomor_terakhir = GREATEST(nomor_terakhir, VALUES(nomor_terakhir))
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, SEQUENCE_ANGGOTA);
            statement.setInt(2, nomorTerbesar);
            statement.executeUpdate();
        }
    }

    private int hitungNomorTerbesarAnggota(Connection connection) throws SQLException {
        String sql = """
                SELECT COALESCE(MAX(CAST(SUBSTRING(no_anggota, 3) AS UNSIGNED)), 0) AS nomor
                FROM anggota
                WHERE no_anggota REGEXP '^A_[0-9]+$'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return result.next() ? result.getInt("nomor") : 0;
        }
    }

    /** Baca nomor terakhir tanpa lock FOR UPDATE (hanya untuk peek). */
    private int getNomorTerakhir(Connection connection) throws SQLException {
        String sql = """
                SELECT nomor_terakhir
                FROM nomor_anggota_sequence
                WHERE nama_sequence = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, SEQUENCE_ANGGOTA);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("nomor_terakhir");
                }
            }
        }
        return 0;
    }

    /** Baca nomor terakhir dengan lock FOR UPDATE (untuk increment atomik). */
    private int getNomorTerakhirForUpdate(Connection connection) throws SQLException {
        String sql = """
                SELECT nomor_terakhir
                FROM nomor_anggota_sequence
                WHERE nama_sequence = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, SEQUENCE_ANGGOTA);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("nomor_terakhir");
                }
            }
        }

        throw new SQLException("Sequence nomor anggota belum tersedia.");
    }

    private void updateNomorTerakhir(Connection connection, int nomorTerakhir) throws SQLException {
        String sql = """
                UPDATE nomor_anggota_sequence
                SET nomor_terakhir = ?
                WHERE nama_sequence = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, nomorTerakhir);
            statement.setString(2, SEQUENCE_ANGGOTA);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Gagal memperbarui sequence nomor anggota.");
            }
        }
    }
}
