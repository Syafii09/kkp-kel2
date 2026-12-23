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
