-- Jalankan sesudah 2026_12_shu.sql. Hasil lama dengan alokasi tetap berstatus Dihitung.
ALTER TABLE shu_anggota
    MODIFY alokasi DECIMAL(20,0) NULL,
    MODIFY jasa_modal DECIMAL(20,0) NULL,
    ADD COLUMN status_hitung VARCHAR(20) GENERATED ALWAYS AS
        (CASE WHEN alokasi IS NULL THEN 'Belum Dihitung' ELSE 'Dihitung' END) STORED;
