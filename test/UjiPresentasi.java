package view;

import dao.*;
import koneksi.Koneksi;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class UjiPresentasi {
    static void cek(boolean ok,String label) {
        if (!ok) throw new AssertionError(label);
    }

    static BigDecimal angka(Connection c,String sql) throws Exception {
        try(var s=c.createStatement(); var r=s.executeQuery(sql)){
            r.next();
            return r.getBigDecimal(1);
        }
    }

    public static void main(String[] args) throws Exception {
        cek(System.getenv("KKP_URL").matches("jdbc:mysql://127.0.0.1:[0-9]+/audit[?].*"),"Hanya demo lokal");
        var user=new UserDAO();
        cek(user.login("Admin Uji","lokal-uji").group().equals("Admin"),"Admin");
        var nadia=user.login("nadia@example.invalid","anggota-uji");
        cek(nadia.group().equals("Pengguna") && nadia.idAnggota()==1,"Login anggota");
        utils.SesiLogin.masuk(1,null,"Admin Uji","Admin");
        int tahun=LocalDate.now().getYear();
        try(var c=Koneksi.getConnection()){
            cek(angka(c,"""
                    SELECT COUNT(*) FROM anggota
                    WHERE nik REGEXP '^[0-9]{16}$' AND no_hp REGEXP '^08[0-9]{9,11}$'
                      AND SUBSTRING(nik,7,6)=CONCAT(LPAD(DAY(tanggal_lahir)+IF(jenis_kelamin='Perempuan',40,0),2,'0'),
                          DATE_FORMAT(tanggal_lahir,'%m%y'))
                      AND alamat LIKE CONCAT('%',kota_kabupaten,'%') AND alamat NOT LIKE '%Contoh%'
                    """).intValueExact()==16,"Format identitas dan kota");
            for(String kolom:new String[]{"nik","no_hp","alamat"})
                cek(angka(c,"SELECT COUNT(DISTINCT "+kolom+") FROM anggota").intValueExact()==16,"Keunikan "+kolom);
            System.out.println("16 identitas fiktif unik dan sesuai profil OK");
            for(String t:new String[]{"anggota","simpanan","pinjaman","agunan","angsuran","transaksi"})
                System.out.println(t+" "+angka(c,"SELECT COUNT(*) FROM "+t));
            cek(angka(c,"SELECT COUNT(*) FROM transaksi").intValueExact()==226,"Jumlah transaksi");
            cek(angka(c,"SELECT COUNT(*) FROM angsuran").intValueExact()==36,"Jumlah pembayaran");
            cek(angka(c,"SELECT COUNT(*) FROM simpanan").intValueExact()==179,"Jumlah setoran");
            cek(angka(c,"SELECT COUNT(*) FROM agunan").intValueExact()==3,"Jaminan");
            cek(angka(c,"SELECT SUM(debet-kredit) FROM transaksi").compareTo(new BigDecimal("51192666.66"))==0,"Arus kas");
            System.out.println("Kas neto "+angka(c,"SELECT SUM(debet-kredit) FROM transaksi"));
            cek(angka(c,"SELECT COUNT(*) FROM v_rincian WHERE catatan<>''").signum()==0,"Referensi");
            cek(angka(c,"SELECT MIN(kas) FROM (SELECT SUM(debet-kredit) OVER(ORDER BY tanggal,id_transaksi) kas FROM transaksi) m").signum()>=0,"Kas negatif");
            cek(angka(c,"SELECT COUNT(*) FROM (SELECT saldo,SUM(nominal) OVER(PARTITION BY id_anggota ORDER BY tanggal,id_simpanan) jumlah FROM simpanan) s WHERE saldo<>jumlah").signum()==0,"Saldo");
            cek(angka(c,"SELECT COUNT(*) FROM transaksi WHERE DATE(tanggal)>CURDATE()").signum()==0,"Tanggal");
            cek(angka(c,"SELECT COUNT(*) FROM (SELECT referensi_tabel,referensi_id FROM transaksi WHERE referensi_id IS NOT NULL GROUP BY referensi_tabel,referensi_id HAVING COUNT(*)<>1) t").signum()==0,"Duplikasi");
            cek(angka(c,"SELECT COUNT(*) FROM v_sisa_pinjaman v JOIN pinjaman p USING(id_pinjaman) WHERE (p.status='Lunas')<>(v.sisa_pinjaman=0) OR total_dibayar>kewajiban").signum()==0,"Status");
            try(var s=c.createStatement();var r=s.executeQuery("SELECT * FROM pinjaman")){
                while(r.next()){
                    var akad=Akad.hitung(r.getBigDecimal("jumlah_pinjaman"),r.getInt("tenor_bulan"),r.getBigDecimal("bunga_persen"));
                    cek(akad.angsuran().compareTo(r.getBigDecimal("angsuran_per_bulan"))==0,"Tarif dan cicilan");
                }
            }
        }
        var dash=new DashboardDAO();
        System.out.println(dash.getRingkasan());
        System.out.println(dash.getGrafikSimpananEnamBulan());
        cek(dash.getRingkasan().totalPinjamanAktif().intValueExact()==45400000,"Pokok aktif");
        cek(dash.getGrafikSimpananEnamBulan().values().stream().filter(x -> x.signum()>0).count()==6,"Grafik enam bulan");
        var a=new AngsuranDAO();
        cek(a.getPinjamanAktif().size()==5,"Pinjaman aktif");
        cek(a.getPinjamanInfo(1).sisaPinjaman().compareTo(new BigDecimal("13373333.34"))==0,"Sisa Nadia");
        cek(a.getPinjamanInfo(2).tagihanBerikutnya().intValueExact()==212000,"Pelunasan");
        cek(a.getPinjamanInfo(3).sisaPinjaman().intValueExact()==5800000,"Parsial");
        cek(new AnggotaDAO().peekNoAnggotaBerikutnya().equals("A_017"),"Nomor anggota");
        cek(new DashboardAnggotaDAO().getRiwayatAngsuran(1).size()==2,"Riwayat anggota");
        var shu=new SHUDAO();
        System.out.println(shu.estimasi(tahun)+" neto "+shu.estimasi(tahun).neto());
        cek(shu.estimasi(tahun).neto().signum()>0 && shu.estimasi(tahun).bermasalah()==0,"Estimasi SHU");
        var h=shu.proses(tahun,false).hasil();
        System.out.println("Modal "+h.total());
        cek(h.total().intValueExact()==90150000 && h.saldo().size()==16 && h.totalPorsi().intValueExact()==100 && h.alokasi()==null,"Draf SHU");
        var pdf=net.sf.jasperreports.engine.JasperExportManager.exportReportToPdf(LaporanSHU.buat(h,false));
        cek(pdf.length>0,"PDF SHU");
        for(String laporan:new String[]{"Transaksi","Pinjaman","Angsuran","Anggota","Simpanan"}){
            var params=new java.util.HashMap<String,Object>();
            for(String k:new String[]{"ANGGOTA","SIMPANAN","PINJAMAN","ANGSURAN","TRANSAKSI"}) params.put("ORDER_"+k,"1 ASC");
            var print=new JasperReportDAO().buatLaporan(UjiPresentasi.class.getResourceAsStream("/resources/reports/Report"+laporan+".jrxml"),params);
            cek(net.sf.jasperreports.engine.JasperExportManager.exportReportToPdf((net.sf.jasperreports.engine.JasperPrint)print).length>0,laporan);
        }
        a.insertAngsuran(2,12,new java.util.Date(),a.getPinjamanInfo(2).tagihanBerikutnya(),"");
        cek(a.getPinjamanInfo(2).sisaPinjaman().signum()==0 && a.getPinjamanAktif().size()==4,"Pelunasan Dimas");
        var simpanan=new SimpananDAO();
        cek(!simpanan.tagihan("A_001","Simpanan Wajib").bisaDisimpan(),"Nadia sudah membayar");
        cek(simpanan.tagihan("A_016","Simpanan Wajib").bisaDisimpan(),"Yoga belum membayar");
        cek(simpanan.tagihan("A_016","Simpanan Wajib").nominal().intValueExact()==10000,"Minimal wajib");
        simpanan.insert("A_016","Simpanan Wajib",new BigDecimal("10000"),"uji");
        cek(!simpanan.tagihan("A_016","Simpanan Wajib").bisaDisimpan(),"Yoga sudah membayar");
        try(var c=Koneksi.getConnection();var s=c.createStatement()){
            s.executeUpdate("INSERT INTO anggota(no_anggota,nama,tanggal_daftar,status) VALUES ('A_017','Uji Simpanan',CURDATE() - INTERVAL 1 MONTH,'Aktif')");
        }
        cek(!simpanan.tagihan("A_017","Simpanan Wajib").bisaDisimpan(),"Pokok dulu");
        try{simpanan.insert("A_017","Simpanan Pokok",new BigDecimal("999999"),"");throw new AssertionError();}
        catch(SQLException e){cek(e.getMessage().contains("tarif"),"Nominal pokok");}
        simpanan.insert("A_017","Simpanan Pokok",new BigDecimal("1000000"),"");
        try(var c=Koneksi.getConnection();var s=c.createStatement()){
            s.executeUpdate("INSERT INTO simpanan(id_anggota,id_jenis_simpanan,tanggal,nominal,saldo) SELECT id_anggota,1,CURDATE() - INTERVAL 1 MONTH,500000,1500000 FROM anggota WHERE no_anggota='A_017'");
        }
        cek(simpanan.tagihan("A_017","Simpanan Wajib").bisaDisimpan(),"Bulan sebelumnya tidak memblokir");
        var gate=new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.Callable<Integer> setor=()->{
            gate.await();
            try{simpanan.insert("A_017","Simpanan Wajib",new BigDecimal("10000"),"");return 1;}
            catch(SQLException e){if(!e.getMessage().contains("sudah dibayar")) throw e;return 0;}
        };
        try(var pool=java.util.concurrent.Executors.newFixedThreadPool(2)){
            var a1=pool.submit(setor);
            var a2=pool.submit(setor);
            gate.countDown();
            cek(a1.get()+a2.get()==1,"Dua pembayaran bersamaan");
        }
        System.out.println("Pokok, wajib, bulan lalu, setoran bersamaan OK");
        cek(new PinjamanDAO().simpan("A_016",new BigDecimal("1200000"),12,"uji",null).equals("PJ0008"),"Nomor pinjaman");
        System.out.println("PRESENTASI OK");
    }
}
