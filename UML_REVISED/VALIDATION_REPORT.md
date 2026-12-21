# Validasi Setelah Revisi UML

## 1. Ringkasan Perubahan

Revisi dibuat berdasarkan temuan di `../UML_AUDIT_REPORT.md` dan divalidasi terhadap source Java di `../src/` serta SQL di `../database/`.

- Semua diagram berstatus `PERLU REVISI` telah dibuat ulang sebagai source PlantUML.
- ERD ditambahkan karena sebelumnya tidak tersedia.
- Diagram cetak laporan kini merepresentasikan `JasperViewer` atau `JEditorPane.print()`, bukan export PDF ke browser.
- Use case dan alur transaksi kini mencakup mutasi kas otomatis dari simpanan, pinjaman, dan angsuran.
- Nama API class/DAO diselaraskan dengan method aktual di source.
- File UML asal tetap dipertahankan dan tidak dimodifikasi.

## 2. Daftar Diagram yang Diperbaiki

| Diagram | File sumber | Status sebelum revisi | Status setelah revisi |
|---|---|---|---|
| Use Case | `source/01_USE_CASE_REVISED.puml` | PERLU REVISI | SESUAI secara fungsional dengan source yang diaudit |
| Class Diagram | `source/02_CLASS_DIAGRAM_REVISED.puml` | PERLU REVISI | SESUAI untuk class arsitektur utama dan API publik yang didokumentasikan |
| Activity Diagram | `source/03_ACTIVITY_DIAGRAMS_REVISED.puml` | PERLU REVISI | SESUAI untuk delapan alur proses utama |
| Sequence Diagram | `source/04_SEQUENCE_DIAGRAMS_REVISED.puml` | PERLU REVISI | SESUAI untuk tujuh interaksi utama |
| ERD | `source/05_ERD_REVISED.puml` | Tidak tersedia | Ditambahkan dari skema SQL dan migration |

## 3. Validasi Traceability

| Area | Validasi source | Hasil |
|---|---|---|
| Login | `Login` memanggil `UserDAO.login`; sesi dikelola `SesiLogin`; `Main` dan `Login` merutekan Admin/Pengguna. | Sesuai |
| Signup baru | `UserDAO.tambahPengguna` mengalokasikan nomor melalui `NomorAnggotaDAO`, menambah `anggota` status `Calon`, kemudian menambah `users`. | Sesuai |
| Signup taut anggota | `Login` menggunakan `cariAnggotaUntukSignup` dan `tambahPenggunaLinkAnggota`. | Sesuai |
| Anggota | `AnggotaDAO` menyediakan `insert`, `update`, `search`, `lengkapiDataDiri`, dan `deleteJikaSelesai`. | Sesuai |
| Simpanan | `SimpananDAO.insert` menambah `simpanan` dan `transaksi` dalam satu transaksi JDBC. | Sesuai |
| Pinjaman | `PinjamanDAO.insert` menambah `pinjaman` dan `transaksi` kredit dalam satu transaksi JDBC. | Sesuai |
| Agunan | `AgunanDAO` menyimpan `agunan` berdasarkan `id_pinjaman`. | Sesuai |
| Angsuran | `AngsuranDAO.insertAngsuran` menambah angsuran, jurnal transaksi, dan mengubah pinjaman menjadi `Lunas` bila sisa tidak lebih dari nol. | Sesuai |
| Laporan | `Laporan.previewLaporan` memakai Jasper bila tersedia dan fallback HTML bila gagal; `cetakLaporan` memakai viewer atau `previewHtml.print()`. | Sesuai |
| Database | Relasi `roles-users`, `users/anggota`, transaksi simpan pinjam, serta tabel sequence dimodelkan dari SQL/migration. | Sesuai dengan artefak yang tersedia |

## 4. Pemeriksaan Teknis

- Setiap file `.puml` memiliki pasangan `@startuml` dan `@enduml` yang seimbang.
- `01_USE_CASE_REVISED.puml`: 1 diagram.
- `02_CLASS_DIAGRAM_REVISED.puml`: 1 diagram.
- `03_ACTIVITY_DIAGRAMS_REVISED.puml`: 8 diagram.
- `04_SEQUENCE_DIAGRAMS_REVISED.puml`: 7 diagram.
- `05_ERD_REVISED.puml`: 1 diagram.
- Source Java berhasil dikompilasi setelah revisi dokumentasi. Peringatan yang tersisa adalah unchecked operation pada `src/view/FormPengisianUser.java`; tidak terkait dengan dokumen UML.

## 5. Masalah yang Masih Tidak Dapat Diselesaikan dari Artefak Saat Ini

1. Renderer PlantUML tidak tersedia di repository maupun PATH lingkungan kerja. Karena itu gambar PNG/SVG tidak diekspor dan folder `rendered/` tetap kosong. Source `.puml` sudah tersedia dan siap dirender di editor/CLI PlantUML.
2. Tidak tersedia koneksi database aktif atau hasil eksekusi migration saat validasi, sehingga validasi database dilakukan secara statis dari file SQL dan query DAO.
3. `database/migrations/2026_06_combined_migrations.sql` masih memuat referensi legacy ke tabel `groups`, sedangkan migration Oktober mengubahnya menjadi `roles`. Diagram memakai model akhir `roles`; urutan eksekusi migration perlu ditetapkan dan diuji pada prosedur instalasi database.
4. Tidak ada dokumen kebutuhan formal, ERD lama, component diagram, deployment diagram, atau use-case scenario terpisah untuk dibandingkan. ERD baru adalah representasi dari SQL, bukan revisi dari diagram visual yang sudah ada.

## 6. Kesimpulan

Dokumentasi revisi sekarang konsisten dengan source code yang tersedia pada area yang dimodelkan. Perbedaan paling penting dari dokumen lama, yaitu alur cetak laporan, mutasi kas pinjaman, hubungan Admin ke Agunan, method DAO, serta update profil anggota, sudah diperbaiki. Dokumentasi siap digunakan sebagai source UML yang dapat diedit untuk laporan/presentasi, dengan catatan visual PNG/SVG perlu dirender menggunakan PlantUML di mesin yang memiliki renderer.
