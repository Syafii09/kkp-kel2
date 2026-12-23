-- Data fiktif khusus presentasi. Impor hanya ke database MariaDB baru dan kosong.
-- Akun demo tidak boleh digunakan pada server publik. Jangan impor ke database operasional.
SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+07:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `kkp_presentasi`
--

-- --------------------------------------------------------

--
-- Table structure for table `agunan`
--

CREATE TABLE `agunan` (
  `id_agunan` int(11) NOT NULL,
  `id_pinjaman` int(11) NOT NULL,
  `jenis_agunan` varchar(100) NOT NULL,
  `nilai_taksir` decimal(15,2) NOT NULL DEFAULT 0.00,
  `tanggal` date NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'Aktif',
  `deskripsi` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `agunan`
--



-- --------------------------------------------------------

--
-- Table structure for table `aktivitas`
--

CREATE TABLE `aktivitas` (
  `id_aktivitas` int(11) NOT NULL,
  `waktu` datetime NOT NULL DEFAULT current_timestamp(),
  `id_user` int(11) DEFAULT NULL,
  `aktivitas` varchar(150) NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `anggota`
--

CREATE TABLE `anggota` (
  `id_anggota` int(11) NOT NULL,
  `no_anggota` varchar(30) NOT NULL,
  `nik` varchar(30) DEFAULT NULL,
  `nama` varchar(100) NOT NULL,
  `tempat_lahir` varchar(80) DEFAULT NULL,
  `tanggal_lahir` date DEFAULT NULL,
  `jenis_kelamin` enum('Laki-laki','Perempuan') DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `kota_kabupaten` varchar(100) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `divisi` varchar(100) DEFAULT NULL,
  `tanggal_daftar` date NOT NULL,
  `status` enum('Calon','Aktif','Nonaktif') NOT NULL DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `anggota`
--



-- --------------------------------------------------------

--
-- Table structure for table `angsuran`
--

CREATE TABLE `angsuran` (
  `id_angsuran` int(11) NOT NULL,
  `id_pinjaman` int(11) NOT NULL,
  `angsuran_ke` int(11) NOT NULL,
  `tanggal_jatuh_tempo` date DEFAULT NULL,
  `tanggal_bayar` date NOT NULL,
  `jumlah_bayar` decimal(15,2) NOT NULL,
  `status` enum('Belum Bayar','Dibayar','Terlambat') NOT NULL DEFAULT 'Dibayar',
  `keterangan` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `angsuran`
--



-- --------------------------------------------------------

--
-- Table structure for table `jenis_simpanan`
--

CREATE TABLE `jenis_simpanan` (
  `id_jenis_simpanan` int(11) NOT NULL,
  `nama_jenis` varchar(50) NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `jenis_simpanan`
--



-- --------------------------------------------------------

--
-- Table structure for table `nomor_anggota_sequence`
--

CREATE TABLE `nomor_anggota_sequence` (
  `nama_sequence` varchar(50) NOT NULL,
  `nomor_terakhir` int(11) NOT NULL DEFAULT 0,
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `nomor_anggota_sequence`
--



-- --------------------------------------------------------

--
-- Table structure for table `pengaturan_koperasi`
--

CREATE TABLE `pengaturan_koperasi` (
  `id_pengaturan` int(11) NOT NULL,
  `nama_koperasi` varchar(150) NOT NULL,
  `alamat` text DEFAULT NULL,
  `no_telepon` varchar(30) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `mata_uang` varchar(30) NOT NULL DEFAULT 'Rupiah(Rp)',
  `persen_bunga` decimal(5,2) NOT NULL DEFAULT 0.00,
  `simpanan_wajib` decimal(15,2) NOT NULL DEFAULT 0.00,
  `tahun_buku` year(4) NOT NULL,
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pengaturan_koperasi`
--



-- --------------------------------------------------------

--
-- Table structure for table `pinjaman`
--

CREATE TABLE `pinjaman` (
  `id_pinjaman` int(11) NOT NULL,
  `no_pinjaman` varchar(30) NOT NULL,
  `id_anggota` int(11) NOT NULL,
  `tanggal_pinjaman` date NOT NULL,
  `jumlah_pinjaman` decimal(15,2) NOT NULL,
  `tenor_bulan` int(11) NOT NULL,
  `bunga_persen` decimal(5,2) NOT NULL DEFAULT 0.00,
  `angsuran_per_bulan` decimal(15,2) NOT NULL,
  `tujuan` varchar(255) DEFAULT NULL,
  `status` enum('Pengajuan','Aktif','Lunas','Ditolak') NOT NULL DEFAULT 'Pengajuan',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pinjaman`
--



-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

CREATE TABLE `roles` (
  `id_role` int(11) NOT NULL,
  `nama_role` varchar(50) NOT NULL,
  `deskripsi` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `roles`
--



-- --------------------------------------------------------

--
-- Table structure for table `simpanan`
--

CREATE TABLE `simpanan` (
  `id_simpanan` int(11) NOT NULL,
  `id_anggota` int(11) NOT NULL,
  `id_jenis_simpanan` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `nominal` decimal(15,2) NOT NULL,
  `saldo` decimal(15,2) NOT NULL DEFAULT 0.00,
  `keterangan` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `simpanan`
--



-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `id_transaksi` int(11) NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT current_timestamp(),
  `jenis_transaksi` enum('Simpanan','Pinjaman','Angsuran','Lainnya') NOT NULL,
  `id_anggota` int(11) DEFAULT NULL,
  `id_user` int(11) DEFAULT NULL,
  `referensi_tabel` varchar(50) DEFAULT NULL,
  `referensi_id` int(11) DEFAULT NULL,
  `debet` decimal(15,2) NOT NULL DEFAULT 0.00,
  `kredit` decimal(15,2) NOT NULL DEFAULT 0.00,
  `keterangan` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transaksi`
--



-- --------------------------------------------------------

--
-- Table structure for table `upload`
--

CREATE TABLE `upload` (
  `id_upload` int(11) NOT NULL,
  `nama_file` varchar(255) NOT NULL,
  `nama_asli` varchar(255) NOT NULL,
  `deskripsi` text NOT NULL,
  `tgl_upload` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `id_role` int(11) NOT NULL,
  `id_anggota` int(11) DEFAULT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `jabatan` varchar(100) DEFAULT NULL,
  `password_hash` varchar(255) NOT NULL,
  `status` enum('Aktif','Nonaktif') NOT NULL DEFAULT 'Aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--



-- --------------------------------------------------------

--
-- Stand-in structure for view `v_sisa_pinjaman`
-- (See below for the actual view)
--


-- --------------------------------------------------------

--
-- Stand-in structure for view `v_total_pinjaman_anggota`
-- (See below for the actual view)
--


-- --------------------------------------------------------

--
-- Stand-in structure for view `v_total_simpanan_anggota`
-- (See below for the actual view)
--


-- --------------------------------------------------------

--
-- Structure for view `v_sisa_pinjaman`
--


CREATE ALGORITHM=UNDEFINED SQL SECURITY INVOKER VIEW `v_sisa_pinjaman`  AS SELECT `p`.`id_pinjaman` AS `id_pinjaman`, `p`.`no_pinjaman` AS `no_pinjaman`, `p`.`id_anggota` AS `id_anggota`, `p`.`jumlah_pinjaman` AS `jumlah_pinjaman`, coalesce(sum(`ang`.`jumlah_bayar`),0) AS `total_dibayar`, `p`.`jumlah_pinjaman`- coalesce(sum(`ang`.`jumlah_bayar`),0) AS `sisa_pinjaman` FROM (`pinjaman` `p` left join `angsuran` `ang` on(`ang`.`id_pinjaman` = `p`.`id_pinjaman`)) GROUP BY `p`.`id_pinjaman`, `p`.`no_pinjaman`, `p`.`id_anggota`, `p`.`jumlah_pinjaman` ;

-- --------------------------------------------------------

--
-- Structure for view `v_total_pinjaman_anggota`
--


CREATE ALGORITHM=UNDEFINED SQL SECURITY INVOKER VIEW `v_total_pinjaman_anggota`  AS SELECT `a`.`id_anggota` AS `id_anggota`, `a`.`no_anggota` AS `no_anggota`, `a`.`nama` AS `nama`, coalesce(sum(case when `p`.`status` = 'Aktif' then `p`.`jumlah_pinjaman` else 0 end),0) AS `total_pinjaman_aktif` FROM (`anggota` `a` left join `pinjaman` `p` on(`p`.`id_anggota` = `a`.`id_anggota`)) GROUP BY `a`.`id_anggota`, `a`.`no_anggota`, `a`.`nama` ;

-- --------------------------------------------------------

--
-- Structure for view `v_total_simpanan_anggota`
--


CREATE ALGORITHM=UNDEFINED SQL SECURITY INVOKER VIEW `v_total_simpanan_anggota`  AS SELECT `a`.`id_anggota` AS `id_anggota`, `a`.`no_anggota` AS `no_anggota`, `a`.`nama` AS `nama`, coalesce(sum(`s`.`nominal`),0) AS `total_simpanan` FROM (`anggota` `a` left join `simpanan` `s` on(`s`.`id_anggota` = `a`.`id_anggota`)) GROUP BY `a`.`id_anggota`, `a`.`no_anggota`, `a`.`nama` ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `agunan`
--
ALTER TABLE `agunan`
  ADD PRIMARY KEY (`id_agunan`),
  ADD KEY `fk_agunan_pinjaman` (`id_pinjaman`);

--
-- Indexes for table `aktivitas`
--
ALTER TABLE `aktivitas`
  ADD PRIMARY KEY (`id_aktivitas`),
  ADD KEY `fk_aktivitas_user` (`id_user`);

--
-- Indexes for table `anggota`
--
ALTER TABLE `anggota`
  ADD PRIMARY KEY (`id_anggota`),
  ADD UNIQUE KEY `no_anggota` (`no_anggota`),
  ADD UNIQUE KEY `nik` (`nik`);

--
-- Indexes for table `angsuran`
--
ALTER TABLE `angsuran`
  ADD PRIMARY KEY (`id_angsuran`),
  ADD UNIQUE KEY `uq_angsuran_pinjaman_ke` (`id_pinjaman`,`angsuran_ke`);

--
-- Indexes for table `jenis_simpanan`
--
ALTER TABLE `jenis_simpanan`
  ADD PRIMARY KEY (`id_jenis_simpanan`),
  ADD UNIQUE KEY `nama_jenis` (`nama_jenis`);

--
-- Indexes for table `nomor_anggota_sequence`
--
ALTER TABLE `nomor_anggota_sequence`
  ADD PRIMARY KEY (`nama_sequence`);

--
-- Indexes for table `pengaturan_koperasi`
--
ALTER TABLE `pengaturan_koperasi`
  ADD PRIMARY KEY (`id_pengaturan`);

--
-- Indexes for table `pinjaman`
--
ALTER TABLE `pinjaman`
  ADD PRIMARY KEY (`id_pinjaman`),
  ADD UNIQUE KEY `no_pinjaman` (`no_pinjaman`),
  ADD KEY `fk_pinjaman_anggota` (`id_anggota`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id_role`),
  ADD UNIQUE KEY `nama_group` (`nama_role`);

--
-- Indexes for table `simpanan`
--
ALTER TABLE `simpanan`
  ADD PRIMARY KEY (`id_simpanan`),
  ADD KEY `fk_simpanan_anggota` (`id_anggota`),
  ADD KEY `fk_simpanan_jenis` (`id_jenis_simpanan`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD KEY `fk_transaksi_anggota` (`id_anggota`),
  ADD KEY `fk_transaksi_user` (`id_user`);

--
-- Indexes for table `upload`
--
ALTER TABLE `upload`
  ADD PRIMARY KEY (`id_upload`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `fk_users_group` (`id_role`),
  ADD KEY `fk_users_anggota` (`id_anggota`),
  ADD KEY `fk_users_role` (`id_role`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `agunan`
--
ALTER TABLE `agunan`
  MODIFY `id_agunan` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `aktivitas`
--
ALTER TABLE `aktivitas`
  MODIFY `id_aktivitas` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `anggota`
--
ALTER TABLE `anggota`
  MODIFY `id_anggota` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `angsuran`
--
ALTER TABLE `angsuran`
  MODIFY `id_angsuran` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `jenis_simpanan`
--
ALTER TABLE `jenis_simpanan`
  MODIFY `id_jenis_simpanan` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pengaturan_koperasi`
--
ALTER TABLE `pengaturan_koperasi`
  MODIFY `id_pengaturan` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pinjaman`
--
ALTER TABLE `pinjaman`
  MODIFY `id_pinjaman` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `id_role` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `simpanan`
--
ALTER TABLE `simpanan`
  MODIFY `id_simpanan` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `transaksi`
--
ALTER TABLE `transaksi`
  MODIFY `id_transaksi` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `upload`
--
ALTER TABLE `upload`
  MODIFY `id_upload` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `agunan`
--
ALTER TABLE `agunan`
  ADD CONSTRAINT `fk_agunan_pinjaman` FOREIGN KEY (`id_pinjaman`) REFERENCES `pinjaman` (`id_pinjaman`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `aktivitas`
--
ALTER TABLE `aktivitas`
  ADD CONSTRAINT `fk_aktivitas_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `angsuran`
--
ALTER TABLE `angsuran`
  ADD CONSTRAINT `fk_angsuran_pinjaman` FOREIGN KEY (`id_pinjaman`) REFERENCES `pinjaman` (`id_pinjaman`) ON UPDATE CASCADE;

--
-- Constraints for table `pinjaman`
--
ALTER TABLE `pinjaman`
  ADD CONSTRAINT `fk_pinjaman_anggota` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON UPDATE CASCADE;

--
-- Constraints for table `simpanan`
--
ALTER TABLE `simpanan`
  ADD CONSTRAINT `fk_simpanan_anggota` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_simpanan_jenis` FOREIGN KEY (`id_jenis_simpanan`) REFERENCES `jenis_simpanan` (`id_jenis_simpanan`) ON UPDATE CASCADE;

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `fk_transaksi_anggota` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_anggota` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_users_role` FOREIGN KEY (`id_role`) REFERENCES `roles` (`id_role`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

-- Jalankan pada database koperasi yang dipilih. Tidak mengubah baris pinjaman lama.
CREATE TABLE IF NOT EXISTS pengajuan_tenor (
 id_pengajuan INT AUTO_INCREMENT PRIMARY KEY,
 id_anggota INT NOT NULL,
 nominal DECIMAL(15,2) NOT NULL,
 tenor INT NOT NULL,
 jaminan VARCHAR(100),
 tarif DECIMAL(5,2) NOT NULL,
 tujuan VARCHAR(255),
 diajukan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 keputusan ENUM('Pengajuan','Aktif','Ditolak') NOT NULL DEFAULT 'Pengajuan',
 diputus DATETIME NULL,
 id_pinjaman INT UNIQUE,
 FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota),
 FOREIGN KEY (id_pinjaman) REFERENCES pinjaman(id_pinjaman),
 CHECK (nominal>0 AND tenor IN (12,24,36,48,60) AND tarif IN (6,12,18,24))
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW v_akad AS
 SELECT p.*, q.nominal AS diajukan,
 'sekali' AS basis,
 ROUND(p.jumlah_pinjaman*p.bunga_persen/100,2) AS bunga,
 p.jumlah_pinjaman+ROUND(p.jumlah_pinjaman*p.bunga_persen/100,2) AS kewajiban
 FROM pinjaman p LEFT JOIN pengajuan_tenor q ON q.id_pinjaman=p.id_pinjaman;

CREATE OR REPLACE VIEW v_sisa_pinjaman AS
 SELECT p.id_pinjaman,p.no_pinjaman,p.id_anggota,p.jumlah_pinjaman,
 COALESCE(a.dibayar,0) total_dibayar, GREATEST(0,p.kewajiban-COALESCE(a.dibayar,0)) sisa_pinjaman,
 p.kewajiban,p.bunga
 FROM v_akad p LEFT JOIN (SELECT id_pinjaman,SUM(jumlah_bayar) dibayar FROM angsuran
 WHERE status='Dibayar' GROUP BY id_pinjaman) a ON a.id_pinjaman=p.id_pinjaman;

-- Alokasi proporsional kumulatif agar pembulatan tidak menumpuk.
CREATE OR REPLACE VIEW v_bayar AS
 SELECT a.*,SUM(jumlah_bayar) OVER(PARTITION BY id_pinjaman ORDER BY tanggal_bayar,id_angsuran) kumulatif
 FROM angsuran a WHERE status='Dibayar';

CREATE OR REPLACE VIEW v_rincian AS
 SELECT t.*,s.saldo saldo_simpanan,p.bunga_persen,p.basis,p.bunga,p.angsuran_per_bulan,
 GREATEST(0,p.kewajiban-COALESCE(b.kumulatif,0)) sisa,
 CASE WHEN b.id_angsuran IS NOT NULL THEN
 ROUND(LEAST(b.kumulatif,p.kewajiban)*p.bunga/NULLIF(p.kewajiban,0),2)-
 ROUND(LEAST(b.kumulatif-b.jumlah_bayar,p.kewajiban)*p.bunga/NULLIF(p.kewajiban,0),2) END bunga_diterima,
 CASE WHEN t.jenis_transaksi='Simpanan' AND s.id_simpanan IS NULL
 OR t.jenis_transaksi IN ('Pinjaman','Angsuran') AND p.id_pinjaman IS NULL
 THEN 'Periksa referensi' ELSE '' END catatan
 FROM transaksi t
 LEFT JOIN simpanan s ON t.referensi_tabel='simpanan' AND t.jenis_transaksi='Simpanan' AND s.id_simpanan=t.referensi_id AND s.id_anggota=t.id_anggota
 LEFT JOIN v_bayar b ON t.referensi_tabel='angsuran' AND t.jenis_transaksi='Angsuran' AND b.id_angsuran=t.referensi_id
 LEFT JOIN v_akad p ON p.id_anggota=t.id_anggota AND p.id_pinjaman=CASE
 WHEN t.jenis_transaksi='Pinjaman' AND t.referensi_tabel='pinjaman' THEN t.referensi_id WHEN t.jenis_transaksi='Angsuran' THEN b.id_pinjaman END;

CREATE OR REPLACE VIEW v_shu AS
 SELECT DATE(tanggal) tanggal,COALESCE(bunga_diterima,0) bunga,
 IF(referensi_tabel='biaya_shu',kredit,0) biaya,
 IF(referensi_tabel='pendapatan_shu',debet,0) pendapatan
 FROM v_rincian WHERE bunga_diterima IS NOT NULL OR referensi_tabel IN ('biaya_shu','pendapatan_shu');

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

-- Jalankan sesudah 2026_12_shu.sql. Hasil lama dengan alokasi tetap berstatus Dihitung.
ALTER TABLE shu_anggota
    MODIFY alokasi DECIMAL(20,0) NULL,
    MODIFY jasa_modal DECIMAL(20,0) NULL,
    ADD COLUMN status_hitung VARCHAR(20) GENERATED ALWAYS AS
        (CASE WHEN alokasi IS NULL THEN 'Belum Dihitung' ELSE 'Dihitung' END) STORED;

-- Khusus skema demo kosong. Seluruh identitas dan transaksi adalah fiktif.
-- Tanggal mengikuti hari demo agar grafik dan laporan dapat digunakan lintas tahun.
START TRANSACTION;
SET @hari = CURDATE();
SET @awal = DATE_SUB(@hari, INTERVAL (DAY(@hari)-1) DAY);
INSERT INTO roles(id_role,nama_role) VALUES(1,'Admin'),(2,'Pengguna');
INSERT INTO jenis_simpanan(id_jenis_simpanan,nama_jenis) VALUES(1,'Simpanan Wajib'),(2,'Simpanan Pokok');
INSERT INTO pengaturan_koperasi(id_pengaturan,nama_koperasi,persen_bunga,simpanan_wajib,tahun_buku)
VALUES(1,'Koperasi Raya Abadi Saudara',6,10000,YEAR(@hari));

-- Nomor dan alamat sintetis tetap untuk demo. Jangan dipakai untuk verifikasi identitas atau dihubungi.
CREATE TEMPORARY TABLE peserta (
 id INT PRIMARY KEY, nama VARCHAR(100), gender CHAR(1), kota VARCHAR(50), divisi VARCHAR(50), lama INT,
 nik CHAR(16), hp VARCHAR(13), alamat VARCHAR(150)
);
INSERT INTO peserta VALUES
 (1,'Nadia Prameswari','P','Bekasi','Administrasi',14,'3275967012870029','081299283874','Jl. Taman Seroja III No. 18, Jatiasih, Bekasi'),
 (2,'Dimas Saputra','L','Bogor','Produksi',15,'3271832210880173','085770067855','Gg. Kenari No. 7 RT 03/06, Tanah Sareal, Bogor'),
 (3,'Ayu Lestari','P','Depok','Keuangan',13,'3276935508890154','082155715490','Perum Griya Cempaka Blok B4/12, Sukmajaya, Depok'),
 (4,'Fajar Nugraha','L','Bandung','Logistik',16,'3273920806900148','08964028084','Jl. Cibiru Asri II No. 26, Cibiru, Bandung'),
 (5,'Rina Maharani','P','Jakarta','Pemasaran',12,'3175934104910100','081395932180','Jl. Nusa Indah IV No. 9A, Duren Sawit, Jakarta Timur'),
 (6,'Bayu Pratama','L','Bogor','Produksi',15,'3271902301920046','087892455813','Kp. Pasir Wangi RT 02/08, Bogor Barat, Bogor'),
 (7,'Salsa Ramadhani','P','Bekasi','Administrasi',10,'3275895511920196','085281739704','Jl. Kemuning Raya No. 31, Rawalumbu, Bekasi'),
 (8,'Arif Wicaksono','L','Depok','Logistik',14,'3276910809930100','082254188575','Puri Cendana Blok F2 No. 8, Cimanggis, Depok'),
 (9,'Citra Anggraini','P','Bandung','Pemasaran',11,'3273834207940109','08191228677','Jl. Puspa Mekar No. 14B, Antapani, Bandung'),
 (10,'Raka Wijaya','L','Jakarta','Produksi',8,'3171892504950023','083889962242','Gg. Sawo II No. 21, Jagakarsa, Jakarta Selatan'),
 (11,'Dewi Kartika','P','Bekasi','Keuangan',6,'3275855602960035','085685845083','Komplek Bumi Kirana Blok D6/3, Medan Satria, Bekasi'),
 (12,'Rizky Putra','L','Bogor','Logistik',5,'3271900912960096','08172774278','Jl. Taman Salak No. 42, Bogor Utara, Bogor'),
 (13,'Intan Permata','P','Depok','Administrasi',4,'3276994210970184','089525158628','Jl. Anggrek Putih VI No. 5, Beji, Depok'),
 (14,'Aditya Firmansyah','L','Bekasi','Produksi',3,'3275912607980055','085398671545','Gg. Melati No. 11 RT 04/03, Bekasi Timur, Bekasi'),
 (15,'Putri Ananda','P','Jakarta','Pemasaran',2,'3173915905990114','081549219757','Jl. Kebun Jati No. 23, Palmerah, Jakarta Barat'),
 (16,'Yoga Kurniawan','L','Bandung','Logistik',0,'3273821103000214','087783705245','Perum Bukit Laras Blok A7/9, Arcamanik, Bandung');
INSERT INTO anggota(id_anggota,no_anggota,nik,nama,tempat_lahir,tanggal_lahir,jenis_kelamin,
 alamat,kota_kabupaten,no_hp,divisi,tanggal_daftar,status)
SELECT id,CONCAT('A_',LPAD(id,3,'0')),nik,nama,kota,
 DATE_ADD('1987-03-08',INTERVAL (id*297) DAY),IF(gender='P','Perempuan','Laki-laki'),
 alamat,kota,hp,divisi,
 IF(lama=0,@hari,DATE_SUB(@awal,INTERVAL lama MONTH)),'Aktif' FROM peserta ORDER BY id;
INSERT INTO nomor_anggota_sequence VALUES ('anggota',16,NULL);
INSERT INTO users(id_user,id_role,id_anggota,nama,email,password_hash,status) VALUES
 (1,1,NULL,'Admin Uji','uji@example.invalid',SHA2('lokal-uji',256),'Aktif'),
 (2,2,1,'Nadia Prameswari','nadia@example.invalid',SHA2('anggota-uji',256),'Aktif');

-- Pokok sekali saat bergabung. Wajib bulanan kecuali A_016 yang siap untuk praktik setoran.
CREATE TEMPORARY TABLE urutan(n INT PRIMARY KEY);
INSERT INTO urutan VALUES (0),(1),(2),(3),(4),(5),(6),(7),(8),(9),(10),(11),(12),(13),(14),(15),(16);
INSERT INTO simpanan(id_anggota,id_jenis_simpanan,tanggal,nominal,saldo,keterangan)
SELECT id,jenis,tgl,nominal,SUM(nominal) OVER(PARTITION BY id ORDER BY tgl,jenis DESC),
 IF(jenis=2,'Setoran pokok saat bergabung','Setoran wajib bulanan')
FROM (
 SELECT id_anggota id,2 jenis,tanggal_daftar tgl,1000000 nominal FROM anggota
 UNION ALL
 SELECT id,1,LEAST(@hari,DATE_ADD(DATE_SUB(@awal,INTERVAL n MONTH),INTERVAL (id MOD 5 + 1) DAY)),
        IF(n=0,10000,500000) -- tarif baru mulai bulan berjalan
 FROM peserta JOIN urutan ON n<=lama WHERE lama>0
) x ORDER BY tgl,id,jenis DESC;

-- Satu contoh untuk setiap tenor. Nominal, tarif dan cicilan sama dengan Akad.hitung.
INSERT INTO pinjaman(id_pinjaman,no_pinjaman,id_anggota,tanggal_pinjaman,jumlah_pinjaman,
 tenor_bulan,bunga_persen,angsuran_per_bulan,tujuan,status) VALUES
 (1,'PJ0001',1,DATE_SUB(@awal,INTERVAL 2 MONTH),12000000,36,18,393333.33,'Modal usaha katering','Aktif'),
 (2,'PJ0002',2,DATE_SUB(@awal,INTERVAL 11 MONTH),2400000,12,6,212000,'Biaya pendidikan','Aktif'),
 (3,'PJ0003',3,DATE_SUB(@awal,INTERVAL 4 MONTH),6000000,24,12,280000,'Peralatan menjahit','Aktif'),
 (4,'PJ0004',4,DATE_SUB(@awal,INTERVAL 12 MONTH),4800000,12,6,424000,'Perbaikan rumah','Lunas'),
 (5,'PJ0005',5,@hari,10000000,48,24,258333.33,'Pembelian mesin produksi','Aktif'),
 (6,'PJ0006',6,DATE_SUB(@awal,INTERVAL 5 MONTH),15000000,60,24,310000,'Pengembangan usaha','Aktif'),
 (7,'PJ0007',7,DATE_SUB(@awal,INTERVAL 3 MONTH),3600000,12,6,318000,'Biaya pendidikan','Lunas');
INSERT INTO agunan(id_pinjaman,jenis_agunan,nilai_taksir,tanggal,deskripsi)
SELECT id_pinjaman,IF(id_pinjaman=6,'BPKB Mobil','BPKB Motor'),
 CASE id_pinjaman WHEN 1 THEN 18000000 WHEN 5 THEN 14000000 ELSE 65000000 END,
 tanggal_pinjaman,tujuan FROM pinjaman WHERE jumlah_pinjaman>=10000000;

-- PJ0003 membayar sebagian. PJ0007 lunas lebih awal pada pembayaran kedua.
INSERT INTO angsuran(id_pinjaman,angsuran_ke,tanggal_jatuh_tempo,tanggal_bayar,jumlah_bayar,status,keterangan)
SELECT id_pinjaman,n,jatuh,LEAST(@hari,DATE_ADD(jatuh,INTERVAL (id_pinjaman MOD 5) DAY)),
 CASE WHEN id_pinjaman=3 AND n=4 THEN 80000 WHEN id_pinjaman=7 AND n=2 THEN 3498000
 ELSE angsuran_per_bulan END,'Dibayar',
 CASE WHEN status='Lunas' AND n=terakhir THEN CONCAT('Pembayaran terakhir berhasil (ke-',n,')')
 ELSE CONCAT('Pembayaran ',ELT(n,'pertama','kedua','ketiga','keempat','kelima','keenam','ketujuh',
 'kedelapan','kesembilan','kesepuluh','kesebelas','kedua belas'),' berhasil',
 IF(id_pinjaman=3 AND n=4,' - Sebagian','')) END
FROM (
 SELECT p.*,n,DATE_ADD(tanggal_pinjaman,INTERVAL n MONTH) jatuh,
 CASE WHEN id_pinjaman=7 THEN 2 ELSE TIMESTAMPDIFF(MONTH,tanggal_pinjaman,@hari) END terakhir
 FROM pinjaman p CROSS JOIN urutan
) a WHERE n BETWEEN 1 AND terakhir ORDER BY jatuh,id_pinjaman;

-- Setiap mutasi memakai ID sumber sesungguhnya. Arus terurut untuk laporan kas.
INSERT INTO transaksi(tanggal,jenis_transaksi,id_anggota,id_user,referensi_tabel,referensi_id,debet,kredit,keterangan)
SELECT tgl,jenis,anggota,1,sumber,ref,masuk,keluar,ket FROM (
 SELECT tanggal tgl,'Simpanan' jenis,id_anggota anggota,'simpanan' sumber,id_simpanan ref,
 nominal masuk,0 keluar,keterangan ket FROM simpanan
 UNION ALL
 SELECT tanggal_pinjaman,'Pinjaman',id_anggota,'pinjaman',id_pinjaman,0,jumlah_pinjaman,
 CONCAT('Pencairan ',no_pinjaman,' - ',tujuan) FROM pinjaman
 UNION ALL
 SELECT a.tanggal_bayar,'Angsuran',p.id_anggota,'angsuran',a.id_angsuran,a.jumlah_bayar,0,a.keterangan
 FROM angsuran a JOIN pinjaman p USING(id_pinjaman)
 UNION ALL SELECT @hari,'Lainnya',NULL,'pendapatan_shu',NULL,350000,0,'Pendapatan jasa fotokopi'
 UNION ALL SELECT @hari,'Lainnya',NULL,'biaya_shu',NULL,0,125000,'Biaya alat tulis kantor'
 UNION ALL SELECT DATE_SUB(@hari,INTERVAL 1 MONTH),'Lainnya',NULL,'pendapatan_shu',NULL,275000,0,'Pendapatan sewa peralatan'
 UNION ALL SELECT DATE_SUB(@hari,INTERVAL 1 MONTH),'Lainnya',NULL,'biaya_shu',NULL,0,150000,'Biaya listrik kantor'
) mutasi ORDER BY tgl,FIELD(jenis,'Simpanan','Pinjaman','Angsuran','Lainnya'),ref,ket;
COMMIT;
