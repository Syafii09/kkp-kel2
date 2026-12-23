# Demo koperasi versi Sabil dan revisi bimbingan

Basis aplikasi adalah main a327fc5 dari Syafii09/kkp-kel2. Folder aktif adalah kkp-kel2-github. Versi lama tetap terpisah.

Setoran baru hanya menerima Simpanan Pokok dan Simpanan Wajib. Riwayat dari jenis lama tetap masuk dalam saldo dan laporan historis.

## Jalankan demo di Windows

1. Buka PowerShell di folder yang memuat Demo.ps1. Jika menggunakan kode sumber dari GitHub, buat JAR revisi terlebih dahulu dengan perintah berikut. Gunakan JDK 25 bawaan NetBeans dan XAMPP. Sesuaikan lokasi instalasi di sini dan di Demo.ps1 bila berbeda. Jika paket sudah berisi dist-revisi/KKP_Kel2.jar, langsung ke langkah 2.

   ```powershell
   $env:JAVA_HOME='C:\Program Files\Apache NetBeans\jdk'
   & 'C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat' '-Dbuild.dir=build-revisi' '-Ddist.dir=dist-revisi' jar
   ```

2. Jalankan `.\Demo.ps1`. Masuk dengan **Admin Uji** dan sandi **lokal-uji**.
3. Buka Pinjaman. Pilih Arif Wicaksono (A_008), isi 12000000, pilih 3 tahun dan BPKB Motor. Periksa nominal, bunga, dan angsuran sebelum menekan Simpan. Jaminan wajib mulai Rp10.000.000.
4. Klik Simpan satu kali. Pinjaman langsung Aktif dan pencairan tercatat sebagai kredit di Transaksi. Pengajuan versi lama yang belum cair tetap sebagai arsip dan tidak dicairkan otomatis.
5. Buka Angsuran. Dengan bunga total 18%, kewajiban menjadi Rp14.160.000. Bayar Rp393.333,33. Sisa kewajiban Rp13.766.666,67. Selisih pembulatan masuk pembayaran terakhir.
6. Di Transaksi, cari anggota dan pilih bulan serta tahun. Kosongkan tanggal jika ingin melihat sebulan penuh. Geser tabel ke kanan untuk melihat bunga akad, angsuran bulanan, saldo setoran, sisa kewajiban saat itu, dan bunga masuk.
7. Gunakan Catat biaya / pendapatan untuk biaya atau pendapatan lain. Di SHU pilih tahun buku dan Estimasi dari transaksi. Bunga diterima secara proporsional ditambah pendapatan lain dan dikurangi biaya menghasilkan estimasi sebelum pajak.
8. Simpan Hasil menyimpan draf simpanan tanpa alokasi dana. Gunakan Lihat Laporan SHU untuk mencetak atau mengekspor laporan. Lima laporan lainnya tersedia di Laporan.
9. Tutup aplikasi dengan normal agar MariaDB uji berhenti. Setiap sesi menggunakan folder data baru di direktori sementara Windows. Data sesi sebelumnya tidak dimuat kembali.

Tarif versi Sabil untuk 1 sampai 5 tahun berturut-turut adalah 6%, 12%, 18%, 24%, dan 24% total sekali per akad. Kesepakatan akhir tarif perlu dikonfirmasi dengan pembimbing.

## Presentasi di depan dosen

Jalankan `.\Demo.ps1` untuk simulasi lengkap atau `.\Demo.ps1 -Minimal` untuk latihan dari satu setoran. Gunakan mode lengkap untuk urutan di bawah. Setiap sesi mulai dengan data fiktif baru. Tutup dan jalankan lagi untuk mengulang presentasi. Ekspor PDF yang diperlukan sebelum menutup aplikasi.

| Peran | Akun | Sandi khusus demo |
|---|---|---|
| Admin | Admin Uji | lokal-uji |
| Anggota | nadia@example.invalid | anggota-uji |

### Urutan demo 5 menit

1. **Dashboard** memperlihatkan 16 anggota dan grafik simpanan enam bulan. Total Dana Pinjaman Rp45.400.000 adalah jumlah pokok dari lima pinjaman aktif. Kas Masuk Hari Ini mengikuti tanggal presentasi.
2. **Simpanan** pilih A_016 Yoga Kurniawan. Setoran pokok sudah Rp1.000.000. Pilih Simpanan Wajib lalu Simpan untuk menambah Rp10.000. Periksa saldo Rp1.010.000.
3. **Pinjaman dan Agunan** buka PJ0005 milik Rina. Pinjaman tepat Rp10.000.000 memiliki BPKB Motor dan belum ada pembayaran. Untuk praktik input baru ikuti langkah 3–5 pada petunjuk Windows. A_008 belum memiliki pinjaman.
4. **Angsuran** pilih PJ0002 Dimas Saputra. Sebelas kali pembayaran sudah tercatat. Bayar Rp212.000 untuk pembayaran terakhir. Pinjaman menjadi Lunas dan keluar dari daftar pinjaman aktif. Buka Transaksi, kosongkan filter tanggal dan cari Dimas. Cocokkan Catatan Lunas dan sisa Rp0.
5. **Transaksi** cari Ayu Lestari untuk melihat pembayaran keempat sebesar Rp80.000 dari cicilan rutin Rp280.000. Sisa kewajiban Rp5.800.000. Cari Salsa Ramadhani untuk melihat pelunasan dipercepat pada pembayaran kedua.
6. **SHU dan Laporan** pilih tahun berjalan. Estimasi berasal dari bunga diterima ditambah pendapatan lain dan dikurangi biaya. Tunjukkan draf saldo pokok dan wajib. Tidak ada pembagian SHU. Ekspor laporan ke PDF.
7. **Akun anggota** masuk sebagai Nadia untuk menunjukkan riwayat pribadinya. PJ0001 memiliki dua pembayaran Rp393.333,33 dengan sisa Rp13.373.333,34.

### Angka pembanding sebelum latihan

Data awal meliputi 179 setoran, 7 pinjaman, 3 agunan, 36 pembayaran dan 4 transaksi biaya atau pendapatan. Total 226 transaksi. Saldo simpanan Rp90.150.000. Selisih kas masuk dan keluar seluruh periode Rp51.192.666,66. Tahun dan bulan bergerak mengikuti tanggal komputer. Pada 23 Desember 2026 estimasi SHU sebelum pajak Rp1.504.571,43. Angka tahunan dapat berubah saat berganti periode.

### Menjalankan pengujian

`.\Demo.ps1 -UjiPresentasi` memeriksa data lengkap, akun, saldo, nomor baru, pelunasan dan enam laporan PDF di sesi tersendiri. Hasil sukses ditandai PRESENTASI OK. Tes -Uji dan -UjiForm tetap memakai data minimal. File database/presentasi.sql hanya berisi data awal setelah skema dan migrasi. Jangan menggabungkannya dengan database lama atau contoh.sql.

## Aturan simpanan dalam demo

- Pilih anggota baru dan Simpanan Pokok. Tarif tetap Rp1.000.000 mengikuti data presentasi. Setoran penuh hanya sekali per anggota dan dicatat melalui menu Simpanan.
- Sesudah pokok tercatat, Simpanan Wajib mengikuti batas minimum di Pengaturan. Demo baru memakai Rp10.000. Nominal dapat dinaikkan sebelum disimpan. Riwayat simulasi sebelum bulan berjalan tetap Rp500.000. Untuk basis lama, cek Pengaturan → Min. Simpanan Wajib. Satu setoran per bulan kalender berjalan berdasarkan tanggal server. Pembayaran tunggakan atau bulan depan belum didukung.
- Coba A_001 Nadia yang sudah membayar dan A_016 Yoga yang baru membayar pokok. Tombol Simpan nonaktif untuk setoran yang sudah tercatat. Riwayat lama tidak diubah.

## Keterangan pembayaran dan Catatan

Saat memilih pinjaman di Angsuran, nomor dan keterangan mengikuti urutan pembayaran yang tersimpan untuk pinjaman itu. Tambahkan teks seperti Transfer jika perlu. Setelah disimpan, geser tabel Transaksi ke kanan untuk melihat Keterangan, misalnya Pembayaran kedua berhasil - Transfer. Setiap pembayaran sebagian ikut dihitung satu kali.

Catatan menggambarkan saat transaksi terjadi. Setoran menampilkan Saldo bertambah dan pencairan menampilkan Pinjaman aktif. Pembayaran menampilkan perkiraan sisa angsuran berdasarkan sisa kewajiban dan nominal cicilan rutin. Pembayaran sebagian bisa menyisakan jumlah angsuran yang sama. Saat kewajiban habis, Catatan menampilkan Lunas. Pelunasan baru juga mencantumkan nomor pembayaran terakhir di Keterangan.

Biaya operasional dan Pendapatan tambahan menjelaskan transaksi SHU. Periksa referensi diutamakan bila data sumber tidak ditemukan atau tidak cocok. Gunakan kolom pencarian untuk menemukan teks Catatan. Keterangan lama tetap tersimpan.

## Uji SHU

1. Di sesi minimal baru (`.\Demo.ps1 -Minimal`), simpan pinjaman Rp12.000.000 dengan tenor 3 tahun dan jaminan. Bayar 2 angsuran dengan nominal bawaan pada tahun yang sama. Jika tidak ada transaksi lain, bunga diterima Rp120.000.
2. Buka SHU dan pilih tahun pembayaran. Cek estimasi sebelum pajak. Bunga diterima ditambah pendapatan lain dan dikurangi biaya operasional. Simpanan dan pengembalian pokok tidak masuk pendapatan.
3. Tabel menampilkan ID, nama, pokok, wajib dan total simpanan kumulatif sampai akhir tahun terpilih. Gunakan Estimasi dari transaksi untuk melihat hasil usaha sebelum pajak.
4. Simpan Hasil menyimpan draf simpanan tanpa membagikan dana. Bila tahun tersebut sudah memiliki pembagian lama, tabel dan laporan menampilkan arsip dan tombol simpan dinonaktifkan.

## Konfigurasi dan uji

Gunakan JDK 25 bawaan Apache NetBeans dan MariaDB dari XAMPP. Lokasi dapat disesuaikan di awal Demo.ps1. Jalankan .\Demo.ps1 -UjiForm untuk tes klik form sampai muncul FORM OK. Untuk tes otomatis jalankan `.\Demo.ps1 -Uji`. Tes hanya untuk basis sintetis dan menambahkan transaksi uji. Hasil akhir yang diharapkan adalah DONE dan test instance stopped=True.

Untuk mengubah kode, buka folder ini melalui File > Open Project di NetBeans. Bangun ulang JAR demo sesudah perubahan dengan PowerShell di folder ini.

```powershell
$env:JAVA_HOME='C:\Program Files\Apache NetBeans\jdk'
& 'C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat' '-Dbuild.dir=build-revisi' '-Ddist.dir=dist-revisi' jar
```

Peluncur memakai dist-revisi/KKP_Kel2.jar. JAR dalam dist dari GitHub adalah versi asli Sabil. Tombol Run Project biasa mengikuti konfigurasi KKP_URL, KKP_USER dan KKP_PASSWORD atau koneksi bawaan jika kosong. Gunakan Demo.ps1 untuk uji terisolasi.

## Ketentuan yang perlu dikonfirmasi

Pilihan 1, 2, 3, 4, dan 5 tahun memakai bunga total sekali masing-masing 6%, 12%, 18%, 24%, dan 24%. Ini mengikuti kode Sabil dan perlu diverifikasi dengan koperasi. Contoh pada dokumen BAB IV sebelumnya memakai skema bulanan dan perlu disesuaikan. Periksa pula kebijakan agunan. Diagram UML asli Sabil dalam repo merupakan referensi versi dasar.

## Database

Demo sudah membuat skema contoh sendiri. Jangan mengimpor data contoh ke database aktif. Untuk menilai data lama, gunakan salinan dump awal 13 tabel tanpa pengajuan_pinjaman. Jalankan migrasi 2026_12_pinjaman.sql pada salinan, lalu 2026_12_shu.sql dan 2026_12_shu_draft.sql bila tabel dan kolom status_hitung belum ada. Migrasi draft hanya dijalankan satu kali. Jangan gunakan migrasi ini pada database eksperimen bunga bulanan karena basis bunga berbeda. Tidak ada migrasi operasional otomatis dari peluncur.

Periksa transaksi yang kehilangan referensi dengan kueri baca-saja berikut.

```sql
SELECT id_transaksi, jenis_transaksi, referensi_tabel, referensi_id
FROM v_rincian WHERE catatan <> '';
```

Pada salinan awal terdapat 3 setoran dan 2 pencairan tanpa pasangan. Pertahankan barisnya sampai ada bukti yang dapat dicocokkan.
