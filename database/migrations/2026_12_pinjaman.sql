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
