-- Jalankan pada database yang digunakan oleh koneksi.Koneksi.
CREATE TABLE IF NOT EXISTS shu_anggota (
    tahun_buku SMALLINT NOT NULL,
    id_anggota INT NOT NULL,
    pokok DECIMAL(24,2) NOT NULL,
    wajib DECIMAL(24,2) NOT NULL,
    total_simpanan DECIMAL(24,2) NOT NULL,
    porsi DECIMAL(5,2) NOT NULL,
    alokasi DECIMAL(20,0) NOT NULL,
    jasa_modal DECIMAL(20,0) NOT NULL,
    tanggal_hitung DATETIME(6) NOT NULL,
    aktif BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (tahun_buku, id_anggota),
    FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota)
) ENGINE=InnoDB;
