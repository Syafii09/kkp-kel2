# Teks Presentasi Aplikasi Koperasi Raya Abadi Saudara

Dokumen ini berisi naskah presentasi yang lebih detail, teknis, dan tetap mudah dipahami oleh audience. Penjelasan disusun per halaman agar alur presentasi lebih runtut, mulai dari login, dashboard, manajemen data, laporan, sampai pengaturan sistem.

## 1. Gambaran Umum Aplikasi

Aplikasi ini adalah sistem koperasi simpan pinjam berbasis Java Swing. Tujuan utamanya adalah membantu pengelolaan data anggota, simpanan, pinjaman, agunan, angsuran, transaksi, laporan, dan pengaturan koperasi dalam satu aplikasi desktop.

Secara umum, aplikasi ini memakai pola kerja berikut:
- `View` untuk tampilan antarmuka.
- `DAO` untuk mengambil dan menyimpan data ke database.
- `Koneksi` untuk menghubungkan aplikasi ke MySQL.
- `Utilitas` untuk fungsi pendukung seperti format uang, session login, dan konfigurasi sistem.

Dengan struktur seperti ini, aplikasi menjadi lebih rapi karena tampilan dan logika database dipisahkan.

## 2. Halaman Login

### Fungsi utama
Halaman Login adalah pintu masuk aplikasi. Di sini pengguna memasukkan akun dan password untuk diverifikasi sebelum bisa mengakses menu utama.

### Komponen yang digunakan
- `JTextField` untuk akun atau email.
- `JPasswordField` untuk password.
- Tombol login untuk memproses autentikasi.
- Tab login dan sign up untuk berpindah antara masuk dan daftar akun.
- Label dan elemen pendukung untuk tampilan awal.

### Cara kerja teknis
Saat tombol login ditekan, aplikasi mengirimkan input akun dan password ke `UserDAO`. DAO akan melakukan query ke tabel `users`, lalu mencocokkannya dengan data yang tersimpan di database. Jika data cocok dan akun aktif, sistem membuat session login.

Setelah itu, aplikasi akan membaca role pengguna. Jika role adalah admin atau super admin, pengguna diarahkan ke dashboard utama. Jika role adalah anggota atau pengguna, sistem akan membuka dashboard anggota.

### Kenapa halaman ini penting
Login adalah lapisan keamanan pertama. Halaman ini memastikan hanya pengguna yang valid yang bisa masuk ke sistem. Selain itu, halaman login juga menjadi titik awal untuk menentukan hak akses setiap user.

### Penjelasan untuk audience
Jadi, halaman login bukan hanya untuk masuk, tetapi juga untuk mengenali siapa yang masuk. Dari sini sistem tahu apakah pengguna termasuk admin atau anggota, lalu menampilkan halaman yang sesuai.

### Sifat CRUD
- `Read`: membaca data akun dari database untuk validasi login.
- `Create`, `Update`, `Delete`: tidak dilakukan langsung di halaman login.

### Read only
Form login bersifat read only terhadap data akun. Pengguna hanya memasukkan kredensial, sedangkan perubahan data dilakukan di halaman pengaturan atau form lain yang memang disediakan.

## 3. Halaman Sign Up

### Fungsi utama
Halaman Sign Up digunakan untuk membuat akun baru bagi calon pengguna koperasi.

### Komponen yang digunakan
- Field nama.
- Field email.
- Field password.
- Field konfirmasi password.
- Tombol pendaftaran.
- Tab terpisah dari login.

### Cara kerja teknis
Data yang diisi pada form sign up akan divalidasi terlebih dahulu. Sistem memeriksa apakah email valid, apakah password dan konfirmasi password sama, dan apakah semua field penting sudah terisi. Setelah validasi berhasil, data disimpan ke database melalui DAO.

Pada alur aplikasi sekarang, akun yang berhasil dibuat juga dapat dihubungkan dengan data anggota dasar. Artinya, user baru langsung punya identitas di sistem, walaupun data lengkapnya tetap perlu dilengkapi setelah login.

### Kenapa halaman ini penting
Halaman ini membuat proses pendaftaran menjadi lebih cepat dan terstruktur. User tidak perlu dibuat manual satu per satu oleh admin kalau memang sistem sudah mendukung pendaftaran otomatis.

### Penjelasan untuk audience
Intinya, sign up adalah tahap awal pembuatan akses. Setelah user daftar, sistem sudah mengenali user tersebut sebagai bagian dari koperasi dan tinggal melengkapi detail data bila diperlukan.

### Sifat CRUD
- `Create`: membuat akun baru.
- `Read`: mengecek apakah email atau data sudah terdaftar.
- `Update` dan `Delete`: bukan fungsi utama pada halaman ini.

### Read only
Setelah data berhasil disimpan, halaman ini tidak dipakai untuk menampilkan data operasional yang bisa diubah langsung.

## 4. Dashboard Admin

### Fungsi utama
Dashboard Admin adalah halaman ringkasan utama untuk pengelola koperasi.

### Komponen yang digunakan
- Ringkasan total anggota.
- Ringkasan kas masuk hari ini.
- Ringkasan total dana pinjaman.
- Grafik perkembangan data.
- Tabel aktivitas terbaru.
- Navigasi ke modul lain.

### Cara kerja teknis
Saat dashboard dibuka, panel ringkasan membaca data dari database melalui DAO. Data tersebut kemudian diolah menjadi angka ringkasan, grafik, dan tabel aktivitas. Jadi yang tampil di dashboard bukan data mentah, tetapi hasil olahan dari beberapa tabel.

### Kenapa halaman ini penting
Dashboard membantu admin melihat kondisi koperasi secara cepat. Admin bisa langsung tahu berapa jumlah anggota, bagaimana arus kas, dan aktivitas apa saja yang baru terjadi tanpa harus membuka satu per satu modul lainnya.

### Penjelasan untuk audience
Dashboard bisa dianggap sebagai “beranda kerja” untuk admin. Semua informasi penting dikumpulkan di satu tempat agar keputusan bisa diambil dengan cepat.

### Sifat CRUD
- `Read`: membaca dan menampilkan data ringkasan.
- `Create`, `Update`, `Delete`: tidak dilakukan langsung di dashboard.

### Read only
Seluruh isi dashboard bersifat read only. Nilai yang tampil adalah hasil baca dari database.

## 5. Tab Manajemen Anggota

### Fungsi utama
Tab ini dipakai untuk mengelola seluruh data anggota koperasi.

### Komponen yang digunakan
- Kotak search untuk pencarian data.
- Tombol tambah, edit, hapus, cetak, dan export.
- Tabel daftar anggota.
- Panel detail anggota.
- Field detail seperti NIK, nama, tempat lahir, tanggal lahir, alamat, no HP, divisi, status, tanggal daftar, total simpanan, dan total pinjaman.

### Cara kerja teknis
Ketika user memilih satu baris pada tabel, sistem menampilkan detail lengkap anggota di panel sebelah kanan atau bagian detail. Dari sini admin bisa langsung melihat identitas anggota, status aktif, dan akumulasi transaksi yang terkait.

Tombol tambah membuka form input anggota baru. Tombol edit membuka form dengan data yang sudah terisi. Tombol hapus digunakan untuk menghapus data anggota jika tidak ada konflik data keuangan. Tombol cetak dan export dipakai untuk laporan atau backup data.

### Kenapa halaman ini penting
Data anggota adalah basis dari banyak modul lain. Simpanan, pinjaman, agunan, dan angsuran semuanya mengacu pada data anggota. Kalau data anggota salah, modul lain juga ikut terdampak.

### Penjelasan untuk audience
Jadi halaman ini adalah pusat data identitas anggota. Dari sini admin bisa menambah, melihat, memperbarui, sampai menghapus data anggota sesuai kebutuhan.

### Sifat CRUD
- `Create`: menambah anggota baru.
- `Read`: menampilkan daftar dan detail anggota.
- `Update`: mengubah data anggota.
- `Delete`: menghapus data anggota jika aman.

### Read only
Panel detail anggota bersifat read only. Field seperti total simpanan, total pinjaman, dan status hanya untuk melihat kondisi anggota, bukan diedit langsung di panel.

## 6. Tab Manajemen Simpanan

### Fungsi utama
Tab ini digunakan untuk mencatat simpanan anggota.

### Komponen yang digunakan
- Combo box nomor anggota.
- Field nama anggota otomatis.
- Combo box jenis simpanan.
- Field nominal.
- Field keterangan.
- Tombol simpan dan reset.
- Tabel daftar simpanan.
- Search dan total saldo simpanan.

### Cara kerja teknis
Admin memilih nomor anggota terlebih dahulu. Setelah itu nama anggota ditampilkan otomatis supaya tidak perlu diketik manual. Selanjutnya admin memilih jenis simpanan dan mengisi nominal. Ketika data disimpan, aplikasi mengirim data tersebut ke database dan menghitung saldo total simpanan anggota.

Pada sistem ini, nominal simpanan wajib bisa mengikuti pengaturan koperasi yang sudah ada di menu konfigurasi sistem. Jadi input tidak selalu harus manual.

### Kenapa halaman ini penting
Simpanan adalah salah satu data keuangan inti koperasi. Semua pergerakan simpanan perlu tercatat agar saldo anggota dan laporan keuangan tetap akurat.

### Penjelasan untuk audience
Halaman ini memudahkan koperasi mencatat simpanan anggota secara cepat dan rapi. Nomor anggota dipilih, nama muncul otomatis, lalu nominal disimpan dan langsung masuk ke riwayat.

### Sifat CRUD
- `Create`: menambah data simpanan.
- `Read`: menampilkan daftar dan total saldo.
- `Update`: dipakai jika ada koreksi data.
- `Delete`: biasanya dibatasi agar histori keuangan tetap utuh.

### Read only
Daftar simpanan dan total saldo pada tabel bersifat read only. Nilai saldo tidak diedit langsung, karena harus melalui proses pencatatan transaksi.

## 7. Tab Manajemen Pinjaman

### Fungsi utama
Tab ini digunakan untuk mencatat pinjaman anggota koperasi.

### Komponen yang digunakan
- Combo box anggota.
- Field nomor anggota dan nama.
- Field jumlah pinjaman.
- Field tenor bulan.
- Field bunga.
- Field tujuan pinjaman.
- Tombol simpan dan reset.
- Tabel daftar pinjaman anggota.
- Search dan total pinjaman aktif.

### Cara kerja teknis
Admin memilih anggota, lalu mengisi jumlah pinjaman, tenor, bunga, dan tujuan pinjaman. Sistem menyimpan data ke database dan menghitung informasi pinjaman sesuai konfigurasi yang sudah ditetapkan. Jika bunga sudah diatur di menu sistem, maka nilai bunga bisa langsung mengikuti aturan tersebut.

### Kenapa halaman ini penting
Pinjaman adalah inti dari aplikasi simpan pinjam. Dari pinjaman inilah muncul angsuran, agunan, dan laporan keuangan yang terkait.

### Penjelasan untuk audience
Halaman ini digunakan untuk mendokumentasikan permohonan pinjaman anggota. Semua data penting, seperti jumlah, jangka waktu, dan tujuan pinjaman, dicatat supaya transparan.

### Sifat CRUD
- `Create`: membuat data pinjaman.
- `Read`: menampilkan daftar pinjaman dan total pinjaman aktif.
- `Update`: dipakai untuk perbaikan data pinjaman.
- `Delete`: biasanya dibatasi karena pinjaman adalah data penting.

### Read only
Daftar pinjaman yang tampil adalah informasi baca dari database. Admin tidak mengedit pinjaman langsung di tabel.

## 8. Tab Manajemen Agunan

### Fungsi utama
Tab ini dipakai untuk mendata agunan atau jaminan dari pinjaman anggota.

### Komponen yang digunakan
- Filter jenis agunan.
- Filter status agunan.
- Tombol tambah, edit, hapus, dan export.
- Tabel data agunan.
- Form input agunan.

### Cara kerja teknis
Data agunan ditampilkan berdasarkan relasi antara tabel agunan, pinjaman, dan anggota. Saat menambah agunan, admin memilih pinjaman yang terkait, lalu mengisi jenis agunan, nilai taksir, tanggal, status, dan deskripsi. Data tersebut kemudian disimpan ke database dan bisa difilter atau diekspor.

### Kenapa halaman ini penting
Agunan adalah bukti jaminan atas pinjaman. Dengan adanya modul ini, koperasi dapat memantau jaminan yang dipakai pada setiap pinjaman secara jelas.

### Penjelasan untuk audience
Halaman ini membantu koperasi tahu jaminan apa yang diserahkan anggota ketika mengajukan pinjaman. Jadi, kalau ada pinjaman, jaminannya juga ikut tercatat.

### Sifat CRUD
- `Create`: menambah agunan baru.
- `Read`: menampilkan daftar dan filter agunan.
- `Update`: memperbarui data agunan.
- `Delete`: menghapus data agunan jika diperlukan.

### Read only
Tabel agunan dan filter hanya menampilkan data. Perubahan data dilakukan melalui form input agar relasi dengan pinjaman tetap konsisten.

## 9. Tab Angsuran

### Fungsi utama
Tab ini digunakan untuk mencatat pembayaran angsuran pinjaman.

### Komponen yang digunakan
- Combo box nomor pinjaman yang bisa dicari.
- Field nama anggota.
- Field angsuran ke berapa.
- Field jumlah bayar.
- Field tanggal bayar.
- Field keterangan.
- Tombol simpan dan reset.
- Tabel riwayat angsuran.
- Label sisa pinjaman atau informasi saldo terkait.

### Cara kerja teknis
Admin memilih nomor pinjaman. Sistem lalu menampilkan nama anggota dan angsuran berikutnya secara otomatis. Setelah jumlah bayar dan tanggal diisi, data disimpan ke database. Riwayat angsuran akan bertambah, dan sistem menghitung posisi pembayaran pinjaman.

### Kenapa halaman ini penting
Halaman angsuran menunjukkan progres pembayaran pinjaman anggota. Dari sini koperasi bisa tahu apakah pinjaman sudah lunas, masih berjalan, atau terlambat dibayar.

### Penjelasan untuk audience
Angsuran adalah cicilan dari pinjaman. Halaman ini membantu koperasi mencatat berapa kali anggota membayar, berapa jumlah bayar, dan berapa sisa kewajiban yang masih ada.

### Sifat CRUD
- `Create`: menambah pembayaran angsuran.
- `Read`: menampilkan riwayat angsuran.
- `Update`: dipakai jika ada koreksi.
- `Delete`: biasanya dibatasi untuk menjaga audit.

### Read only
Nomor angsuran berikutnya, sisa pinjaman, dan riwayat angsuran adalah hasil perhitungan sistem, sehingga sifatnya read only.

## 10. Tab Transaksi

### Fungsi utama
Tab ini dipakai untuk melihat riwayat transaksi keuangan koperasi.

### Komponen yang digunakan
- Filter jenis transaksi.
- Filter tanggal.
- Kotak pencarian.
- Tabel daftar transaksi.
- Ringkasan total debet dan total kredit.

### Cara kerja teknis
Saat filter berubah atau kata kunci search diisi, sistem memperbarui data transaksi secara otomatis. Data diambil dari database lalu ditampilkan dalam tabel. Total debet dan kredit dihitung untuk memberikan ringkasan arus kas koperasi.

### Kenapa halaman ini penting
Transaksi adalah jejak keuangan koperasi. Dari sini admin bisa memantau alur uang masuk dan keluar, termasuk dari simpanan, pinjaman, dan angsuran.

### Penjelasan untuk audience
Halaman transaksi berfungsi sebagai buku besar digital sederhana. Semua aktivitas keuangan yang penting bisa dilihat dari satu tempat.

### Sifat CRUD
- `Create`: biasanya transaksi dibuat otomatis dari modul lain.
- `Read`: menampilkan daftar transaksi dan ringkasan total.
- `Update`: sangat terbatas.
- `Delete`: dibatasi agar histori keuangan tidak rusak.

### Read only
Tampilan transaksi bersifat read only karena fungsinya sebagai jejak audit, bukan tempat edit manual.

## 11. Tab Laporan

### Fungsi utama
Tab ini dipakai untuk menampilkan dan menyiapkan laporan koperasi.

### Komponen yang digunakan
- Pilihan jenis laporan.
- Filter tanggal awal dan akhir.
- Filter jenis simpanan untuk laporan tertentu.
- Pilihan urutkan berdasarkan tanggal atau nama.
- Tombol preview, cetak, dan export.
- Area preview laporan.

### Cara kerja teknis
Pengguna memilih jenis laporan lalu menentukan filter yang dibutuhkan. Setelah itu sistem membangun query sesuai parameter dan menampilkan hasilnya ke area preview. Jika diperlukan, laporan bisa dicetak atau diekspor ke file. Pada beberapa jenis laporan, preview memakai JasperReport agar hasilnya lebih formal.

### Kenapa halaman ini penting
Laporan adalah bentuk akhir dari semua data yang sudah dikumpulkan. Dari laporan inilah admin bisa melakukan evaluasi, presentasi, dan arsip administrasi.

### Penjelasan untuk audience
Halaman ini mengubah data operasional yang tadinya ada di tabel menjadi dokumen laporan yang siap digunakan.

### Sifat CRUD
- `Read`: membaca data untuk laporan.
- `Create`, `Update`, `Delete`: tidak dilakukan langsung pada halaman laporan.

### Read only
Laporan sepenuhnya read only karena isinya hanya untuk dibaca, dicetak, atau diekspor.

## 12. Tab Pengaturan - User & Hak Akses

### Fungsi utama
Bagian ini digunakan untuk mengatur akun pengguna dan hak akses aplikasi.

### Komponen yang digunakan
- Tree group pengguna.
- Tabel user.
- Tombol tambah, edit, dan hapus user.
- Kolom data user seperti nomor anggota, nama, email, jabatan, role, status, dan waktu dibuat.

### Cara kerja teknis
Tree di sisi kiri menampilkan role seperti Super Admin, Admin, dan User/Pengguna. Saat role dipilih, tabel user akan menampilkan data yang sesuai. Dari tabel ini admin bisa menambah akun baru, mengubah akun lama, atau menghapus user jika berwenang.

### Kenapa halaman ini penting
Hak akses penting supaya tiap pengguna hanya melihat dan mengakses menu yang sesuai dengan tugasnya. Dengan begitu sistem lebih aman dan tertata.

### Penjelasan untuk audience
Bagian ini memastikan orang yang login tidak bisa asal membuka semua menu. Role mengatur izin akses, sedangkan jabatan menjelaskan posisi orang tersebut di koperasi.

### Sifat CRUD
- `Create`: menambah user.
- `Read`: menampilkan daftar user.
- `Update`: mengubah user.
- `Delete`: menghapus user.

### Read only
Daftar role di tree bersifat informasi dan filter, sedangkan kolom tertentu di tabel hanya menampilkan hasil data.

## 13. Tab Pengaturan - Konfigurasi Sistem

### Fungsi utama
Bagian ini menyimpan pengaturan umum dan pengaturan keuangan koperasi.

### Komponen yang digunakan
- Nama koperasi.
- Alamat.
- Nomor telepon.
- Email.
- Mata uang.
- Persen bunga.
- Simpanan wajib.

### Cara kerja teknis
Saat admin mengubah nilai pada form, data disimpan ke database sebagai konfigurasi pusat. Nilai ini kemudian dipakai oleh modul lain, misalnya bunga pinjaman atau nominal simpanan wajib.

### Kenapa halaman ini penting
Kalau ada perubahan kebijakan koperasi, admin cukup mengubahnya sekali di sini. Setelah itu modul lain akan mengikuti nilai baru tersebut.

### Penjelasan untuk audience
Halaman ini seperti panel kendali utama. Dari sini koperasi mengatur aturan keuangan yang dipakai di seluruh sistem.

### Sifat CRUD
- `Create`: membuat konfigurasi awal.
- `Read`: menampilkan konfigurasi aktif.
- `Update`: mengubah pengaturan koperasi.
- `Delete`: hampir tidak digunakan karena ini data dasar sistem.

### Read only
Informasi profil koperasi dan bagian tentang bersifat read only, sedangkan pengaturan keuangan bisa diedit oleh admin.

## 14. Tab Pengaturan - Tentang

### Fungsi utama
Bagian ini menampilkan informasi aplikasi dan tim pengembang.

### Komponen yang digunakan
- Nama aplikasi.
- Versi aplikasi.
- Nama tim pengembang.
- Teknologi utama.
- Nama universitas.
- Tahun pembuatan.

### Cara kerja teknis
Halaman ini tidak mengolah data transaksi, tetapi hanya menampilkan identitas proyek dan tim pembuat. Informasi ini berguna saat presentasi atau dokumentasi aplikasi.

### Kenapa halaman ini penting
Audience biasanya ingin tahu siapa pembuat sistem, apa teknologinya, dan untuk tujuan apa aplikasi dibuat.

### Penjelasan untuk audience
Bagian ini berfungsi sebagai kartu identitas aplikasi.

### Sifat CRUD
- `Read`: hanya menampilkan informasi.
- `Create`, `Update`, `Delete`: tidak digunakan.

### Read only
Halaman ini sepenuhnya read only.

## 15. Dashboard Anggota

### Fungsi utama
Dashboard Anggota adalah halaman khusus untuk user dengan role anggota.

### Komponen yang digunakan
- Ringkasan total simpanan, pinjaman, dan angsuran.
- Tab riwayat simpanan.
- Tab riwayat pinjaman.
- Tab riwayat angsuran.
- Menu user di kanan atas.
- Help dan informasi aplikasi.

### Cara kerja teknis
Setelah login sebagai anggota, sistem membuka dashboard anggota dan menampilkan data milik anggota tersebut saja. Riwayat dibuat agar anggota mudah membaca aktivitas keuangannya tanpa melihat data anggota lain.

### Kenapa halaman ini penting
Halaman ini menunjukkan bahwa aplikasi tidak hanya untuk admin, tetapi juga memberi akses yang sesuai untuk anggota.

### Penjelasan untuk audience
Jadi anggota bisa mengecek simpanan, pinjaman, dan angsuran miliknya sendiri langsung dari dashboard.

### Sifat CRUD
- `Read`: membaca ringkasan dan riwayat data anggota.
- `Create`, `Update`, `Delete`: tidak dilakukan langsung dari dashboard.

### Read only
Seluruh isi dashboard anggota bersifat read only.

## 16. Form Input Anggota

### Fungsi utama
Form ini dipakai untuk menambah atau memperbarui data anggota.

### Komponen yang digunakan
- Nomor anggota otomatis.
- NIK.
- Nama.
- Tempat lahir.
- Tanggal lahir.
- Jenis kelamin.
- Alamat.
- Kota atau kabupaten.
- Nomor HP.
- Divisi.
- Tanggal daftar.
- Status anggota.

### Cara kerja teknis
Data anggota diisi lalu divalidasi. Nomor anggota dibuat otomatis agar konsisten, misalnya `A_001`, `A_002`, dan seterusnya. Setelah disimpan, data anggota langsung bisa dipakai oleh modul lain.

### Kenapa form ini penting
Data anggota adalah data dasar seluruh transaksi koperasi. Dari sini semua proses lain bisa berjalan.

### Penjelasan untuk audience
Form ini adalah tempat pertama kali identitas anggota dicatat ke sistem.

### Sifat CRUD
- `Create`: menambah anggota baru.
- `Update`: memperbarui anggota.
- `Read`: memuat data saat edit.
- `Delete`: tidak dilakukan dari form ini.

### Read only
Saat mode edit, sebagian data tampil hanya untuk dibaca dan kemudian disimpan ulang jika ada perubahan.

## 17. Form Input User

### Fungsi utama
Form ini digunakan untuk membuat atau mengubah akun pengguna sistem.

### Komponen yang digunakan
- Nama.
- Email.
- Password.
- Konfirmasi password.
- Role.
- Jabatan.
- Tombol simpan dan batal.

### Cara kerja teknis
User mengisi data lalu sistem memeriksa validitas input. Setelah valid, data disimpan ke tabel `users`. Role dipakai untuk hak akses, sedangkan jabatan dipakai untuk menampilkan posisi pengguna di struktur koperasi.

### Kenapa form ini penting
Form ini menjembatani akses sistem dan struktur organisasi koperasi. Jadi bukan hanya login yang diatur, tetapi juga posisi pengguna di koperasi.

### Penjelasan untuk audience
Di sini admin bisa membuat akun dan sekaligus menentukan user tersebut sebagai super admin, admin, atau user biasa.

### Sifat CRUD
- `Create`: membuat user baru.
- `Update`: mengubah user yang sudah ada.
- `Read`: memuat data saat mode edit.
- `Delete`: dilakukan dari halaman pengaturan user.

### Read only
Saat data tampil pada mode edit, beberapa field hanya berfungsi sebagai referensi sebelum disimpan ulang.

## 18. Form Input Agunan

### Fungsi utama
Form ini dipakai untuk memasukkan data jaminan pinjaman.

### Komponen yang digunakan
- Peminjam atau kode pinjaman.
- Jenis agunan.
- Nilai taksir.
- Tanggal.
- Status.
- Deskripsi.
- Tombol simpan dan batal.

### Cara kerja teknis
Admin memilih pinjaman yang terkait, kemudian mengisi detail agunan. Data disimpan ke database dan terhubung langsung dengan data pinjaman.

### Kenapa form ini penting
Agunan adalah bukti jaminan yang memperkuat keamanan pinjaman koperasi.

### Penjelasan untuk audience
Form ini digunakan supaya koperasi tahu jaminan apa yang diberikan anggota saat mengajukan pinjaman.

### Sifat CRUD
- `Create`: menambah data agunan.
- `Update`: mengubah data agunan.
- `Read`: memuat data saat edit.
- `Delete`: dilakukan dari menu manajemen agunan.

### Read only
Field yang sudah terisi saat edit menjadi referensi sebelum data diperbarui.

## 19. Alur Umum Aplikasi

### Alur penggunaan
1. Pengguna membuka aplikasi.
2. Halaman login muncul.
3. Sistem memverifikasi akun dan role.
4. Admin masuk ke dashboard utama.
5. Anggota masuk ke dashboard anggota.
6. Admin mengelola anggota, simpanan, pinjaman, agunan, angsuran, transaksi, laporan, dan pengaturan.
7. Anggota melihat riwayat dan melengkapi data diri.

### Penjelasan teknis
Semua data utama disimpan di MySQL dan diakses melalui DAO. Dengan pemisahan view, DAO, koneksi database, dan utilitas, aplikasi menjadi lebih mudah dirawat, lebih mudah dijelaskan, dan lebih siap untuk pengembangan lanjutan.

### Penutup untuk presentasi
Secara keseluruhan, aplikasi ini dirancang sebagai sistem koperasi yang tidak hanya menyimpan data, tetapi juga membantu proses operasional, monitoring, dan pelaporan. Karena setiap halaman memiliki fungsi yang jelas, aplikasi ini dapat digunakan untuk pengelolaan data koperasi secara lebih cepat, rapi, dan terstruktur.
