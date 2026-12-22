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

    public void ajukan(String anggota, BigDecimal jumlah, int tenor, BigDecimal tarif, String tujuan, String jaminan) throws SQLException {
        if(jumlah.compareTo(BigDecimal.valueOf(10000000))>=0 && (jaminan==null || jaminan.isBlank()))
            throw new IllegalArgumentException("Jaminan wajib mulai Rp10 juta.");
        Akad.hitung(jumlah,tenor,tarif);
        try (var c=Koneksi.getConnection(); var s=c.prepareStatement(
                "INSERT INTO pengajuan_tenor(id_anggota,nominal,tenor,tarif,tujuan,jaminan) VALUES(?,?,?,?,?,?)")) {
            s.setInt(1,getIdAnggota(c,anggota));
            s.setBigDecimal(2,jumlah);
            s.setInt(3,tenor);
            s.setBigDecimal(4,tarif);
            s.setString(5,tujuan);
            s.setString(6,jaminan);
            s.executeUpdate();
        }
    }

    public record Permohonan(int id,String anggota,String nama,BigDecimal nominal,int bulan,BigDecimal tarif,String tujuan) {
        public String toString() {
            return "#"+id+" · "+nama+" · Rp"+nominal+" · "+bulan+" bln · "+tarif+"% total";
        }
    }

    public List<Permohonan> menunggu() throws SQLException {
        List<Permohonan> daftar=new ArrayList<>();
        try (var c=Koneksi.getConnection(); var s=c.prepareStatement("""
                SELECT q.id_pengajuan,CONCAT(a.no_anggota,' ',a.nama),q.nominal,q.tenor,q.tarif,q.tujuan,a.no_anggota
                FROM pengajuan_tenor q JOIN anggota a USING(id_anggota)
                WHERE keputusan='Pengajuan' ORDER BY id_pengajuan
                """); var r=s.executeQuery()) {
            while (r.next()) daftar.add(new Permohonan(r.getInt(1),r.getString(7),r.getString(2),r.getBigDecimal(3),
                    r.getInt(4),r.getBigDecimal(5),r.getString(6)));
        }
        return daftar;
    }

    // Nilai null berarti ditolak. Hanya persetujuan menghasilkan transaksi kas.
    public void putuskan(int id,BigDecimal nilai) throws SQLException {
        try(var c=Koneksi.getConnection()) {
            migrationDAO.pastikanKolomPetugasTransaksi(c);
            c.setAutoCommit(false);
            try(var s=c.prepareStatement("""
                    SELECT q.* FROM pengajuan_tenor q JOIN anggota a USING(id_anggota)
                    WHERE id_pengajuan=? AND keputusan='Pengajuan' AND a.status='Aktif' FOR UPDATE
                    """); var u=c.prepareStatement("""
                    UPDATE pengajuan_tenor SET keputusan=?,diputus=NOW(),id_pinjaman=? WHERE id_pengajuan=?
                    """)) {
                s.setInt(1,id);
                try(var r=s.executeQuery()) {
                    if(!r.next()) throw new SQLException("Periksa status anggota atau keputusan sebelumnya.");
                    Integer pinjaman=null;
                    if(nilai!=null) {
                        if(nilai.compareTo(r.getBigDecimal("nominal"))>0) throw new SQLException("Melebihi pengajuan.");
                        int anggota=r.getInt("id_anggota"), bulan=r.getInt("tenor");
                        var tarif=r.getBigDecimal("tarif");
                        var akad=Akad.hitung(nilai,bulan,tarif);
                        String tujuan=r.getString("tujuan");
                        pinjaman=insertPinjaman(c,buatNoPinjaman(c),anggota,nilai,bulan,tarif,akad.angsuran(),tujuan);
                        String jaminan = nilai.compareTo(BigDecimal.valueOf(10000000))>=0 ? r.getString("jaminan") : null;
                        if (nilai.compareTo(BigDecimal.valueOf(10000000))>=0 && (jaminan==null || jaminan.isBlank()))
                            throw new SQLException("Jaminan wajib mulai Rp10 juta.");
                        if (jaminan != null) {
                            try (PreparedStatement agunan = c.prepareStatement(
                                    "INSERT INTO agunan (id_pinjaman, jenis_agunan, tanggal, deskripsi) VALUES (?, ?, CURDATE(), ?)")) {
                                agunan.setInt(1, pinjaman);
                                agunan.setString(2, jaminan);
                                agunan.setString(3, tujuan);
                                agunan.executeUpdate();
                            }
                        }
                        insertTransaksiPinjaman(c,anggota,pinjaman,nilai,tujuan);
                    }
                    u.setString(1,nilai==null?"Ditolak":"Aktif");
                    u.setObject(2,pinjaman);
                    u.setInt(3,id);
                    u.executeUpdate();
                }
                c.commit();
            } catch(SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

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
        String sql = "SELECT id_anggota FROM anggota WHERE no_anggota = ? AND status = 'Aktif' LIMIT 1";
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
