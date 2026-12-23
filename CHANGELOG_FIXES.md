# Catatan perbaikan versi Sabil
### Fix #14 — Simpanan wajib memakai minimum Rp10.000

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-23 |
| File | SimpananDAO, ManajemenSimpanan, PengaturanDAO, Pengaturan, contoh.sql, presentasi.sql, Uji, UjiForm, UjiPresentasi, CARA-JALANKAN.md |
| Masalah | Setoran wajib Rp500.000 terlalu besar dan form mengunci nominal. |
| Akar | Fix #13 menetapkan nominal wajib persis sebesar tarif, bukan batas bawah. |
| Fix | Minimum demo Rp10.000. Nominal wajib bisa dinaikkan sebelum disimpan. Tampilkan nominal aktual setelah dibayar. Pertahankan satu setoran bulanan dan pokok tetap. |
| Verifikasi | Rp9.999 ditolak, Rp10.000 dan Rp25.000 diterima pada pengujian terpisah. Setoran bersamaan tetap hanya 1. Total simpanan awal 16 anggota Rp90.150.000. Uji impor SQL, formulir dan 6 PDF lolos. |
| Pelajaran | Bedakan minimum dengan nominal yang benar-benar dibayarkan. |
| Log Keyword | MINIMAL_WAJIB tagihan Rp10.000 |
| Deploy | Demo lokal. Pengaturan basis data lama tidak diubah otomatis. |

### Fix #13 — Setoran pokok dan wajib dapat tercatat berulang

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-23 |
| File | SimpananDAO.java, ManajemenSimpanan.java dan .form, database/contoh.sql, test/Uji.java, test/UjiForm.java, test/UjiPresentasi.java, CARA-JALANKAN.md |
| Masalah | Nominal pokok bebas diisi dan setoran wajib bulan yang sama bisa masuk berulang. |
| Akar | Fix #3 membatasi jenis tetapi belum memeriksa riwayat anggota dan tarif ketika menyimpan. |
| Fix | Otomatis isi nominal dan tampilkan status. Periksa ulang setelah kunci baris anggota. Pokok sekali Rp1.000.000, wajib sesuai Pengaturan sekali per bulan kalender sesudah pokok. |
| Verifikasi | Dua permintaan bersamaan menghasilkan satu setoran wajib. Bulan sebelumnya tidak memblokir. Setoran ganda dan nominal salah ditolak, dua setoran sah menghasilkan saldo dan debet Rp1.500.000. Tes Swing dan presentasi lolos. |
| Pelajaran | Pisahkan aturan koperasi dari validasi jenis dan periksa lagi dalam transaksi database. |
| Log Keyword | Tagihan simpanan pokok wajib setoran bulanan ganda |
| Deploy | Demo lokal, tanpa perubahan catatan historis atau migrasi database. |

### Fix #12 — Identitas anggota presentasi terlalu seragam

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-23 |
| File | database/presentasi.sql, test/UjiPresentasi.java |
| Masalah | NIK dan telepon berisi nol diikuti ID. Semua alamat memakai nama jalan yang sama. |
| Akar | Data awal Fix #11 menggunakan nomor urut untuk tiga kolom profil. |
| Fix | Gunakan identitas sintetis bervariasi yang tetap sama di setiap sesi. Sesuaikan bagian tanggal NIK dan kota pada alamat. |
| Verifikasi | Impor SQL lengkap dan uji 16 profil dengan 16 NIK, 16 nomor HP, 16 alamat unik. Total tetap 226 transaksi dan simpanan Rp97.500.000. |
| Pelajaran | Periksa format, keunikan dan kesesuaian antarbidang sebelum presentasi. |
| Log Keyword | NIK no_hp alamat peserta UjiPresentasi |
| Deploy | Demo lokal. Tidak mengubah database operasional. |

### Fix #11 — Data presentasi belum memperlihatkan riwayat transaksi dan variasi pinjaman

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-23 |
| File | Demo.ps1, database/presentasi.sql, test/UjiPresentasi.java, README.md, CARA-JALANKAN.md |
| Masalah | Data uji 1 anggota dan 1 setoran membuat grafik dan laporan hampir kosong. |
| Akar | Data minimal dipakai juga untuk presentasi. |
| Fix | Pisahkan data minimal dan presentasi. Gunakan tanggal relatif, saldo berjalan dan ID sumber transaksi asli dari data fiktif. |
| Verifikasi | Uji data presentasi dan impor SQL terpisah menghasilkan 16 anggota, 179 setoran, 7 pinjaman, 36 angsuran, 3 agunan dan 226 transaksi. Referensi bermasalah 0. Dua akun, pelunasan, input baru, dan 6 PDF lolos. |
| Pelajaran | Pertahankan data minimal untuk pengujian formulir dan uji konsistensi data lengkap secara terpisah. |
| Log Keyword | presentasi.sql UjiPresentasi Minimal grafik enam bulan |
| Deploy | Demo lokal sementara, tanpa perubahan database operasional. |

### Fix #10 — Pinjaman langsung aktif saat disimpan

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-23 |
| File | PinjamanDAO.java, ManajemenPinjaman.java dan .form, Uji.java, UjiForm.java, CARA-JALANKAN.md |
| Masalah | Admin perlu membuka daftar pengajuan dan memasukkan kembali nominal pencairan. |
| Akar | Alur dua tahap pada Fix #4 sudah tidak diperlukan untuk pinjaman baru. |
| Fix | Simpan pinjaman aktif, agunan bila wajib dan transaksi kredit dalam satu transaksi database. Data pengajuan lama tetap sebagai arsip. |
| Verifikasi | Uji Swing 1 klik Simpan menghasilkan 1 pinjaman aktif Rp12.000.000 dan 1 transaksi kredit. Uji 36 angsuran sampai lunas, batas jaminan Rp10 juta, dan 6 PDF lolos. Kegagalan pencatatan kas buatan tidak menambah pinjaman atau agunan. Satu pengajuan lama tetap belum cair. |
| Pelajaran | Uji dampak ke kas dan jaminan saat penyimpanan berhasil maupun gagal. |
| Log Keyword | Simpan pinjaman langsung aktif pencairan pengajuan_tenor |
| Deploy | Demo lokal. Tanpa migrasi atau perubahan database operasional. |

### Fix #9 — Logo dashboard gepeng dan huruf kecil pada tangkapan layar

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | Logo.java, Dashboard.java, DashboardPanel.java, DashboardPanel.form |
| Masalah | Logo 270 × 269 piksel ditampilkan sepanjang panel 186 × 448 pada jendela 1280 × 720. |
| Akar | Lebar dan tinggi gambar mengikuti panel secara terpisah, sehingga rasio berubah saat jendela membesar. |
| Fix | Pertahankan rasio, pusatkan logo dengan interpolasi bikubik dan beri ruang lebih lebar. Besarkan huruf kartu dari 14/18 ke 16/20 poin serta perbesar teks navigasi dan grafik. |
| Verifikasi | Kompilasi 45 sumber berhasil. Tangkapan layar sebelum dan sesudah pada 1000 × 610, 1280 × 720 dan 1600 × 900 memperlihatkan proporsi logo konsisten dan label terbaca utuh. |
| Pelajaran | Gunakan satu faktor skala untuk kedua dimensi dan periksa ukuran jendela berbeda. |
| Log Keyword | Logo paintComponent DashboardPanel aturTampilanChart |
| Deploy | Teruji pada demo lokal dengan data contoh. |

### Fix #8 — Kembali ke tampilan SHU lima kolom tanpa Hitung SHU

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | SHU.java, SHU.form, SHUDAO.java, Uji.java, UjiForm.java, CARA-JALANKAN.md |
| Masalah | Pemilik proyek meminta pembatalan tampilan Fix #7 dan penghapusan fitur Hitung SHU. |
| Akar | Perubahan kebutuhan setelah uji fitur alokasi. |
| Fix | Gunakan tabel Fix #6, hilangkan tombol dan alur pembagian. Simpan Hasil hanya menyimpan draf simpanan. Hasil pembagian lama hanya dapat dibaca. |
| Verifikasi | Kompilasi 45 sumber. Uji Swing memeriksa 5 kolom, 0 tombol Hitung SHU, estimasi Rp120.000 dan draf tanpa alokasi. Arsip Rp45.000 tetap sama saat penyimpanan ditolak. PDF draf dan arsip berhasil dibuat. |
| Pelajaran | Pisahkan estimasi transaksi, draf simpanan, dan arsip pembagian. |
| Log Keyword | SHU draf simpanan arsip Hitung SHU |
| Deploy | JAR demo lokal. Tidak ada migrasi atau pengubahan data operasional. |

### Fix #7 — Alokasi SHU melebihi estimasi dan pembagian tak terlihat setelah Hitung

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | SHUDAO.java, SHU.java, Uji.java, UjiForm.java, CARA-JALANKAN.md |
| Masalah | Rp3.000.000 bisa disimpan saat estimasi Rp2.237.000. Alokasi Rp100.000 juga lolos saat estimasi Rp0 atau rugi Rp2.763.000. Tabel 5 kolom tidak menampilkan pembagian. |
| Akar | Estimasi pada Fix #1 dibaca terpisah. Penyimpanan tidak memeriksa batas dan laporan menghitung ulang saldo terbaru. |
| Fix | Validasi alokasi dalam transaksi penyimpanan, cek perubahan saldo, estimasi dan hasil lama. Tampilkan ringkasan otomatis, status, peringatan dan 7 kolom. Konfirmasi sebelum mengganti dan baca nilai laporan tersimpan dari tabel SHU. |
| Verifikasi | Uji menolak 3 kondisi di atas dan perubahan data sebelum simpan. Estimasi Rp2.165.000 × 40% menghasilkan Rp866.000. Uji Swing Rp120.000 × 40% menghasilkan Rp48.000, batal tetap Rp48.000, konfirmasi ganti menjadi Rp10.000. Uji draf, referensi, rasio 1 banding 2 dan ekspor 6 PDF lolos. |
| Pelajaran | Bandingkan data sumber sebelum menyimpan. Pisahkan nilai simulasi, data terakhir yang disimpan, dan estimasi sebelum pajak. |
| Log Keyword | SHUDAO Hitung SHU alokasi Ringkasan jasa modal |
| Deploy | Demo lokal. Tidak ada migrasi baru atau perubahan database operasional. |

### Fix #6 — Catatan transaksi kosong saat data valid dan sulit dibaca untuk SHU

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | TransaksiDAO.java, AngsuranDAO.java, Transaksi.java, Uji.java, UjiForm.java, CARA-JALANKAN.md |
| Masalah | Kolom Catatan belum menjelaskan perubahan saldo dan sisa angsuran pada waktu pembayaran. |
| Akar | Tampilan lama hanya menampilkan peringatan referensi atau kode sumber SHU. |
| Fix | Utamakan peringatan, tampilkan dampak transaksi sesuai jenis, hitung sisa dari kewajiban historis dan jadwal dengan koreksi pembulatan. Teks Catatan dapat dicari. Keterangan pelunasan baru memuat nomor pembayaran terakhir. |
| Verifikasi | Uji Swing menampilkan Sisa 35 dan Sisa 34 angsuran, Pinjaman aktif dan Saldo bertambah. Uji 36 pembayaran sampai Lunas, 2 pembayaran sebagian, pelunasan awal ke-3, 2 jenis arus SHU dan 1 referensi hilang lolos. Enam PDF berhasil diekspor. |
| Pelajaran | Urutan pembayaran dapat berbeda dari jumlah cicilan yang dilunasi. Gunakan sisa pada saat transaksi. |
| Log Keyword | Catatan Sisa angsuran Periksa referensi Lunas |
| Deploy | Teruji pada demo lokal. Tidak ada perubahan skema atau penulisan ulang riwayat. |

### Fix #5 — Keterangan pembayaran angsuran kosong ketika petugas tidak mengetik pesan

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | Angsuran.java, AngsuranDAO.java, Transaksi.java, UjiForm.java, Uji.java, CARA-JALANKAN.md |
| Masalah | Nomor pembayaran otomatis belum muncul dalam keterangan transaksi. |
| Akar | Penyimpanan menyalin teks bebas tanpa memakai nomor pembayaran dari pinjaman. |
| Fix | Tampilkan urutan di form dan simpan pesan keberhasilan bersama detail tambahan dalam satu transaksi database. Pertahankan fungsi Catatan untuk pengecekan referensi dan sumber SHU. |
| Verifikasi | Uji Swing 2 pembayaran berhasil, form lanjut ke 3, tambahan Transfer tersimpan. Uji 36 pembayaran hingga lunas, teks ke-12 dan ke-36, label ke-60, pinjaman baru mulai 1, ekspor 6 PDF lolos. |
| Pelajaran | Gunakan nomor pembayaran yang divalidasi per pinjaman. Pembayaran sebagian tetap dihitung per transaksi. |
| Log Keyword | labelPembayaran keteranganPembayaran tketang UjiForm |
| Deploy | Teruji lokal pada demo. Berlaku untuk pembayaran baru setelah aplikasi dijalankan ulang. |

### Fix #4 — Ajukan berhasil tetapi tabel kosong karena hanya membaca pinjaman yang dicairkan

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | PinjamanDAO, ManajemenPinjaman, Angsuran, AngsuranDAO, ManajemenSimpanan, SimpananDAO, PengaturanSistem, DashboardPanel, DashboardDAO, DashboardAnggotaDAO, Transaksi, TransaksiDAO, AnggotaDAO, empat JRXML, Demo.ps1, Uji dan UjiForm |
| Masalah | Setelah pesan sukses, tabel berisi 0 baris. Nominal bertitik berisiko salah nilai. Kas masuk belum menjumlahkan pendapatan lain. Dua pembayaran sebagian dihitung dua bulan. Penghapusan dapat memutus hubungan transaksi dan data sumber. |
| Akar | Regresi integrasi Fix #1 memisahkan pengajuan dan akad tanpa menggabungkan keduanya di tabel. Form juga mengosongkan pilihan. Pemisah angka dibuang, angsuran terakhir memakai toleransi tetap, dan progres mengikuti nomor pembayaran. |
| Fix | Gabungkan pengajuan tanpa akad dengan akad, pertahankan pilihan dan segarkan tabel. Gunakan parser nominal bersama, tagihan terakhir dari sisa aktual, dan progres dari nominal. Lindungi riwayat anggota dan transaksi. Perbarui kas dan angka desimal laporan. Pulihkan direktori dan lingkungan PowerShell saat demo berakhir. |
| Verifikasi | Uji Swing sebelum perbaikan 0 baris, sesudahnya 1 Pengajuan lalu 1 Aktif. Setoran dari 1 menjadi 2 baris. Uji 5 tenor, penolakan, tanggal sebelum pencairan, bayar berlebih, 35 × Rp393.333,33 dan Rp393.333,45 terakhir hingga Rp0, dua pembayaran sebagian menjadi 1/12, dua pengaman riwayat, SHU dan 6 PDF berhasil. |
| Pelajaran | Uji tombol sampai isi tabel serta dampaknya pada kas. Siapkan pembanding jumlah baris sebelum simpan. |
| Log Keyword | Ajukan tabelDaftarpinjaman pengajuan_tenor UjiForm tagihanBerikutnya nominalTransaksi |
| Deploy | Teruji lokal pada database demo terpisah. Database operasional tidak diubah. |

### Fix #3 — Simpanan Sukarela masih muncul pada demo setelah integrasi Fix #1

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | ManajemenSimpanan.java dan .form, Transaksi.java, SimpananDAO.java, LaporanDAO.java, contoh.sql, koperasi_raya_abadi.sql, Uji.java |
| Masalah | Jenis Sukarela tetap muncul pada pilihan simpanan dan filter. |
| Akar | Saat integrasi, filter dan data contoh menyertakan Sukarela. Daftar jenis membaca semua baris dan kolom bisa diketik bebas. |
| Fix | Batasi setoran dan pilihan laporan pada Pokok serta Wajib. Hapus opsi Sukarela dan entri awalnya tanpa mengubah riwayat. |
| Verifikasi | 2 jenis pada demo baru. Setelah 1 jenis lama disisipkan dalam uji terisolasi, pilihan tetap 2. Setoran ditolak dan jumlah simpanan serta transaksi tetap masing-masing 1. Enam laporan berhasil diekspor ke PDF dalam memori. |
| Pelajaran | Uji daftar pilihan dan validasi simpan menggunakan skema baru serta data jenis lama. |
| Log Keyword | cbjenis cbJenTransaksi getJenisSimpanan Sukarela |
| Deploy | Teruji pada JAR demo lokal. Sesi yang sudah terbuka perlu diluncurkan ulang. |

### Fix #2 — Pengikatan tanggal pembayaran berlebih saat integrasi

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | src/dao/AngsuranDAO.java |
| Masalah | Uji setelah penyesuaian tanggal pada Fix #1 gagal dengan indeks 6 untuk 5 parameter. |
| Akar | Penambahan parameter tanggal untuk transaksi ikut diterapkan ke perintah penyimpanan angsuran. |
| Fix | Pertahankan tanggal parameter 3 di angsuran dan parameter 6 di transaksi. |
| Verifikasi | 36 pembayaran berhasil, saldo akhir 0, status Lunas, 6 ekspor PDF dalam memori. |
| Pelajaran | Uji kedua perintah penyimpanan dalam satu alur. |
| Log Keyword | Parameter index out of range, AngsuranDAO |
| Deploy | Lokal pada MariaDB uji. |

### Fix #1 — Sisa kewajiban belum mencakup bunga dan transaksi belum merinci saldo

| Aspek | Keterangan |
|---|---|
| Tanggal | 2026-12-22 |
| File | Akad.java, PinjamanDAO.java, AngsuranDAO.java, TransaksiDAO.java, SHUDAO.java, tampilan Swing, 2026_12_pinjaman.sql |
| Masalah | Pokok dikurangi pembayaran penuh termasuk bunga. Filter periode dan rincian arus kas belum lengkap. |
| Akar | Sumber kewajiban dan transaksi tidak disatukan. |
| Fix | Hubungkan keputusan, agunan, kewajiban dan pembayaran. Pisahkan estimasi hasil usaha dari alokasi jasa modal. |
| Verifikasi | 5 tenor valid, 61 bulan ditolak, 36 cicilan lunas. 11 pinjaman lama tanpa selisih. 36 transaksi lama terbaca, 5 perlu rekonsiliasi. Pembagian 1 banding 2 tepat Rp100.000. |
| Pelajaran | Tarif total per tenor Sabil berbeda dari eksperimen bulanan. |
| Log Keyword | v_akad v_rincian SHUDAO a327fc5 |
| Deploy | Teruji lokal. Basis operasional tidak diubah. |
