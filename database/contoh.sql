-- Data sintetis khusus skema kosong demo.
INSERT INTO roles(id_role,nama_role) VALUES(1,'Admin'),(2,'Pengguna');
INSERT INTO users(id_user,id_role,nama,email,password_hash,status) VALUES(1,1,'Admin Uji','uji@example.invalid',SHA2('lokal-uji',256),'Aktif');
INSERT INTO jenis_simpanan(id_jenis_simpanan,nama_jenis) VALUES(1,'Simpanan Wajib'),(2,'Simpanan Pokok');
INSERT INTO pengaturan_koperasi(id_pengaturan,nama_koperasi,persen_bunga,simpanan_wajib,tahun_buku) VALUES(1,'Koperasi Raya Abadi Saudara',5,10000,YEAR(CURDATE()));
INSERT INTO anggota(id_anggota,no_anggota,nik,nama,tanggal_daftar,status) VALUES(1,'AG0001','0000000000000001','Anggota Contoh',CURDATE(),'Aktif');
INSERT INTO simpanan(id_simpanan,id_anggota,id_jenis_simpanan,tanggal,nominal,saldo) VALUES(1,1,2,CURDATE(),1000000,1000000);
INSERT INTO transaksi(jenis_transaksi,id_anggota,referensi_tabel,referensi_id,debet,keterangan) VALUES('Simpanan',1,'simpanan',1,1000000,'Setoran pokok saat bergabung');
