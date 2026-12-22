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

public class AngsuranDAO {
    private final DatabaseMigrationDAO migrationDAO = new DatabaseMigrationDAO();

    public List<PinjamanPilihan> getPinjamanAktif() throws SQLException {
        String sql = """
                SELECT p.id_pinjaman, p.no_pinjaman, a.no_anggota, a.nama
                FROM pinjaman p
                JOIN anggota a ON a.id_anggota = p.id_anggota
                WHERE p.status = 'Aktif'
                ORDER BY p.id_pinjaman ASC
                """;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<PinjamanPilihan> data = new ArrayList<>();
            while (result.next()) {
                data.add(new PinjamanPilihan(
                        result.getInt("id_pinjaman"),
                        result.getString("no_pinjaman"),
                        result.getString("no_anggota"),
                        result.getString("nama")
                ));
            }
            return data;
        }
    }

    public PinjamanInfo getPinjamanInfo(int idPinjaman) throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            return getPinjamanInfo(connection, idPinjaman);
        }
    }

    private static final String[] ANGKA = {"", "satu", "dua", "tiga", "empat", "lima",
            "enam", "tujuh", "delapan", "sembilan", "sepuluh", "sebelas"};

    public static String labelPembayaran(int nomor) {
        if (nomor <= 0) throw new IllegalArgumentException("Nomor pembayaran tidak valid.");
        if (nomor == 1) return "Pembayaran pertama";
        if (nomor >= 100) return "Pembayaran ke-" + nomor;
        int unit = nomor % 10;
        String angka = nomor < 12 ? ANGKA[nomor]
                : nomor < 20 ? ANGKA[unit] + " belas"
                : ANGKA[nomor / 10] + " puluh" + (unit == 0 ? "" : " " + ANGKA[unit]);
        return "Pembayaran ke" + angka;
    }

    private static String keteranganPembayaran(int nomor, String tambahan, boolean lunas) {
        String label = labelPembayaran(nomor);
        String isi = tambahan == null ? "" : tambahan.strip();
        if (isi.equals(label) || isi.startsWith(label + " ") || isi.startsWith(label + "-"))
            isi = isi.substring(label.length()).strip().replaceFirst("^[-:] *", "");
        String hasil = (lunas ? "Pembayaran terakhir berhasil (ke-" + nomor + ")" : label + " berhasil") + (isi.isEmpty() ? "" : " - " + isi);
        if (hasil.length() > 255) throw new IllegalArgumentException("Keterangan terlalu panjang. Maksimal 255 karakter termasuk nomor pembayaran.");
        return hasil;
    }

    public int getAngsuranBerikutnya(int idPinjaman) throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            return getAngsuranBerikutnya(connection, idPinjaman);
        }
    }

    public void insertAngsuran(int idPinjaman, int angsuranKe,
            java.util.Date tanggalBayar, BigDecimal jumlahBayar, String keterangan) throws SQLException {
        try (Connection connection = Koneksi.getConnection()) {
            migrationDAO.pastikanKolomPetugasTransaksi(connection);
            connection.setAutoCommit(false);

            try {
                try (var lock=connection.prepareStatement("SELECT status,tanggal_pinjaman,CURDATE() FROM pinjaman WHERE id_pinjaman=? FOR UPDATE")) {
                    lock.setInt(1,idPinjaman);
                    try(var r=lock.executeQuery()) {
                        if (!r.next() || !"Aktif".equals(r.getString(1))) throw new SQLException("Pinjaman tidak aktif.");
                        if (tanggalBayar == null) throw new SQLException("Pilih tanggal pembayaran.");
                        var hari = new Date(tanggalBayar.getTime()).toLocalDate();
                        if (hari.isBefore(r.getDate(2).toLocalDate()) || hari.isAfter(r.getDate(3).toLocalDate()))
                            throw new SQLException("Tanggal bayar harus antara tanggal pencairan dan hari ini.");
                    }
                }
                PinjamanInfo pinjaman = getPinjamanInfo(connection, idPinjaman);
                if (angsuranKe!=getAngsuranBerikutnya(connection,idPinjaman))
                    throw new SQLException("Nomor pembayaran berubah. Muat ulang data.");
                if (jumlahBayar.signum()<=0 || jumlahBayar.scale()>2 || jumlahBayar.compareTo(pinjaman.sisaPinjaman())>0)
                    throw new SQLException("Pembayaran harus positif dan maksimal sebesar sisa kewajiban.");
                keterangan = keteranganPembayaran(angsuranKe, keterangan,
                        jumlahBayar.compareTo(pinjaman.sisaPinjaman()) == 0);
                int idAngsuran = insertAngsuran(connection, idPinjaman, angsuranKe, tanggalBayar, jumlahBayar, keterangan);
                insertTransaksiAngsuran(connection, pinjaman.idAnggota(), idAngsuran, jumlahBayar, keterangan, tanggalBayar);

                BigDecimal sisaSetelahBayar = pinjaman.sisaPinjaman().subtract(jumlahBayar);
                if (sisaSetelahBayar.compareTo(BigDecimal.ZERO) <= 0) {
                    updateStatusPinjaman(connection, idPinjaman, "Lunas");
                }
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<AngsuranRow> getRiwayatAngsuran(int idPinjaman) throws SQLException {
        String sql = """
                SELECT angsuran_ke, tanggal_bayar, jumlah_bayar, status, keterangan
                FROM angsuran
                WHERE id_pinjaman = ?
                ORDER BY angsuran_ke ASC
                """;

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPinjaman);
            try (ResultSet result = statement.executeQuery()) {
                List<AngsuranRow> data = new ArrayList<>();
                while (result.next()) {
                    data.add(new AngsuranRow(
                            result.getInt("angsuran_ke"),
                            result.getDate("tanggal_bayar"),
                            result.getBigDecimal("jumlah_bayar"),
                            result.getString("status")
                    ));
                }
                return data;
            }
        }
    }

    private PinjamanInfo getPinjamanInfo(Connection connection, int idPinjaman) throws SQLException {
        String sql = """
                SELECT p.id_anggota,p.kewajiban,p.angsuran_per_bulan,p.tenor_bulan,v.total_dibayar
                FROM v_akad p JOIN v_sisa_pinjaman v USING(id_pinjaman)
                WHERE p.id_pinjaman=?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPinjaman);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new PinjamanInfo(
                            result.getInt("id_anggota"),
                            result.getBigDecimal("kewajiban"), result.getInt("tenor_bulan"),
                            result.getBigDecimal("angsuran_per_bulan"),
                            result.getBigDecimal("total_dibayar")
                    );
                }
            }
        }
        throw new SQLException("Data pinjaman tidak ditemukan.");
    }

    private int getAngsuranBerikutnya(Connection connection, int idPinjaman) throws SQLException {
        String sql = "SELECT COALESCE(MAX(angsuran_ke), 0) + 1 AS berikutnya FROM angsuran WHERE id_pinjaman = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPinjaman);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("berikutnya") : 1;
            }
        }
    }

    private int insertAngsuran(Connection connection, int idPinjaman, int angsuranKe,
            java.util.Date tanggalBayar, BigDecimal jumlahBayar, String keterangan) throws SQLException {
        String sql = """
                INSERT INTO angsuran (
                  id_pinjaman, angsuran_ke, tanggal_jatuh_tempo, tanggal_bayar,
                  jumlah_bayar, status, keterangan
                ) VALUES (?, ?, NULL, ?, ?, 'Dibayar', ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, idPinjaman);
            statement.setInt(2, angsuranKe);
            statement.setDate(3, new java.sql.Date(tanggalBayar.getTime()));
            statement.setBigDecimal(4, jumlahBayar);
            statement.setString(5, keterangan);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("ID angsuran gagal dibuat.");
    }

    private void insertTransaksiAngsuran(Connection connection, int idAnggota, int idAngsuran,
            BigDecimal jumlahBayar, String keterangan, java.util.Date tanggalBayar) throws SQLException {
        String sql = """
                INSERT INTO transaksi (
                  jenis_transaksi, id_anggota, id_user, referensi_tabel, referensi_id, debet, kredit, keterangan, tanggal
                ) VALUES ('Angsuran', ?, ?, 'angsuran', ?, ?, 0, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnggota);
            statement.setObject(2, SesiLogin.getIdUser());
            statement.setInt(3, idAngsuran);
            statement.setBigDecimal(4, jumlahBayar);
            statement.setString(5, keterangan);
            statement.setDate(6, new Date(tanggalBayar.getTime()));
            statement.executeUpdate();
        }
    }

    private void updateStatusPinjaman(Connection connection, int idPinjaman, String status) throws SQLException {
        String sql = "UPDATE pinjaman SET status = ? WHERE id_pinjaman = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, idPinjaman);
            statement.executeUpdate();
        }
    }

    public record PinjamanPilihan(int idPinjaman, String noPinjaman, String noAnggota, String nama) {
        public String pilihan() {
            return noPinjaman + " - " + noAnggota + " - " + nama;
        }
    }

    public record PinjamanInfo(int idAnggota, BigDecimal jumlahPinjaman, int tenor,
                               BigDecimal angsuranPerBulan, BigDecimal totalDibayar) {
        public PinjamanInfo {
            jumlahPinjaman = jumlahPinjaman == null ? BigDecimal.ZERO : jumlahPinjaman;
            angsuranPerBulan = angsuranPerBulan == null ? BigDecimal.ZERO : angsuranPerBulan;
            totalDibayar = totalDibayar == null ? BigDecimal.ZERO : totalDibayar;
        }

        public int perkiraanSisaAngsuran() {
            if (sisaPinjaman().signum() == 0) return 0;
            if (angsuranPerBulan.signum() <= 0) return 1;
            var dibayar = totalDibayar.divideAndRemainder(angsuranPerBulan);
            if (dibayar[1].signum() == 0 && dibayar[0].intValue() < tenor)
                return tenor - dibayar[0].intValue();
            return sisaPinjaman().divide(angsuranPerBulan, 0, java.math.RoundingMode.CEILING).intValue();
        }

        public BigDecimal tagihanBerikutnya() {
            return perkiraanSisaAngsuran() <= 1 ? sisaPinjaman() : angsuranPerBulan.min(sisaPinjaman());
        }

        public BigDecimal sisaPinjaman() {
            return jumlahPinjaman.subtract(totalDibayar).max(BigDecimal.ZERO);
        }
    }

    public record AngsuranRow(int angsuranKe, Date tanggalBayar, BigDecimal jumlahBayar, String status) {
    }
}
