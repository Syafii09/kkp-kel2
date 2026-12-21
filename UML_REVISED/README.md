# UML Revisi

Folder ini berisi hasil revisi dokumentasi UML berdasarkan audit pada `../UML_AUDIT_REPORT.md`. File asli di root repository tidak diubah.

## Isi folder

| File | Isi |
|---|---|
| `source/01_USE_CASE_REVISED.puml` | Use Case Diagram dengan aktor dan relasi fitur aktual. |
| `source/02_CLASS_DIAGRAM_REVISED.puml` | Class diagram arsitektur utama beserta API DAO aktual. |
| `source/03_ACTIVITY_DIAGRAMS_REVISED.puml` | Activity diagram login, signup, anggota, simpanan, pinjaman/agunan, angsuran, laporan, dan data diri. |
| `source/04_SEQUENCE_DIAGRAMS_REVISED.puml` | Sequence diagram interaksi utama aplikasi. |
| `source/05_ERD_REVISED.puml` | ERD dari tabel dan foreign key yang tersedia pada SQL/migration. |
| `VALIDATION_REPORT.md` | Validasi ulang terhadap source code dan daftar batasan yang masih ada. |

## Cara merender

Semua file `.puml` menggunakan sintaks PlantUML dan dapat dibuka melalui ekstensi PlantUML di VS Code/NetBeans, PlantText, atau PlantUML CLI. Satu file dapat memiliki beberapa blok `@startuml ... @enduml`; render setiap blok sebagai satu diagram terpisah.

Folder `rendered/` berisi seluruh file gambar diagram format PNG siap pakai untuk dimasukkan langsung ke dokumen laporan (Word / Docs / LaTeX / PDF).

### Daftar File Gambar Rendered:
1. **Use Case Diagram**: `rendered/use_case_diagram.png`
2. **Class Diagram**: `rendered/class_diagram.png`
3. **Activity Diagrams**:
   - `rendered/activity_01_login_dan_routing.png` (AD-01 Login dan Routing Role)
   - `rendered/activity_02_pendaftaran_akun.png` (AD-02 Pendaftaran Akun)
   - `rendered/activity_03_pengelolaan_anggota.png` (AD-03 Pengelolaan Data Anggota)
   - `rendered/activity_04_simpanan_mutasi_kas.png` (AD-04 Pencatatan Simpanan dan Mutasi Kas)
   - `rendered/activity_05_pinjaman_dan_agunan.png` (AD-05 Pencatatan Pinjaman dan Agunan)
   - `rendered/activity_06_angsuran_dan_pelunasan.png` (AD-06 Pembayaran Angsuran dan Pelunasan)
   - `rendered/activity_07_laporan_dan_export.png` (AD-07 Preview, Cetak, dan Export Laporan)
   - `rendered/activity_08_lengkapi_data_diri.png` (AD-08 Lengkapi atau Edit Data Diri Anggota)
4. **Sequence Diagrams**:
   - `rendered/sequence_01_login_dan_routing.png` (SD-01 Login dan Routing Role)
   - `rendered/sequence_02_pendaftaran_akun.png` (SD-02 Sign Up Anggota Baru atau Taut Anggota Lama)
   - `rendered/sequence_03_simpanan_dan_kas.png` (SD-03 Simpanan dan Mutasi Kas Otomatis)
   - `rendered/sequence_04_pinjaman_dan_agunan.png` (SD-04 Pinjaman, Mutasi Kas, dan Agunan)
   - `rendered/sequence_05_angsuran_dan_pelunasan.png` (SD-05 Angsuran dan Perubahan Status Lunas)
   - `rendered/sequence_06_laporan_dan_export.png` (SD-06 Preview, Cetak, dan Export Laporan)
   - `rendered/sequence_07_lengkapi_data_diri.png` (SD-07 Lengkapi Data Diri Anggota)
5. **ERD (Entity-Relationship Diagram)**: `rendered/erd_diagram.png`

Untuk merender ulang jika terdapat perubahan kode PlantUML di masa depan, cukup jalankan:
```bash
python render_all_diagrams.py
```

## Prinsip revisi

- Source code Java dan SQL adalah acuan utama.
- `roles`, `id_role`, dan `nama_role` dipakai sebagai istilah model database aktual.
- Operasi transaksi simpanan, pinjaman, dan angsuran masing-masing membuat jurnal `transaksi` dalam transaksi JDBC yang sama.
- Cetak laporan memakai `JasperViewer` ketika preview Jasper tersedia, atau `JEditorPane.print()` untuk fallback HTML; tidak ada alur export PDF ke browser.
- ERD mencakup `nomor_anggota_sequence`, yang tersedia melalui migration dan dipakai oleh `NomorAnggotaDAO`.
