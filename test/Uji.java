package view;
import java.math.*;
import java.sql.*;
import dao.*;
import koneksi.Koneksi;
public class Uji {
    static void cek(boolean ok){if(!ok)throw new AssertionError();}
    static BigDecimal rp(String s){return new BigDecimal(s);}
    static BigDecimal angka(String sql)throws Exception{
        try(var c=Koneksi.getConnection();var s=c.createStatement();var r=s.executeQuery(sql)){
            r.next();return r.getBigDecimal(1);
        }
    }
    public static void main(String[] args)throws Exception{
        if(!System.getenv("KKP_URL").matches("jdbc:mysql://127.0.0.1:[0-9]+/audit[?].*")) throw new AssertionError();
        cek(angka("SELECT COUNT(*) FROM jenis_simpanan").intValueExact()==2);
        // Simulasikan basis lama yang masih memiliki jenis nonaktif.
        try(var c=Koneksi.getConnection();var stmt=c.createStatement()){
            stmt.executeUpdate("INSERT INTO jenis_simpanan(nama_jenis) VALUES ('Simpanan Sukarela')");
        }
        var simpanan=new SimpananDAO();
        var aktif=java.util.List.of("Simpanan Pokok","Simpanan Wajib");
        cek(simpanan.getJenisSimpanan().equals(aktif));
        cek(new LaporanDAO().getJenisSimpanan().equals(aktif));
        try {
            simpanan.insert("AG0001","Simpanan Sukarela",rp("10000"),"uji");
            throw new AssertionError("Jenis nonaktif diterima");
        } catch(SQLException ex) { cek(ex.getMessage().contains("Simpanan Pokok")); }
        cek(angka("SELECT COUNT(*) FROM simpanan").intValueExact()==1);
        cek(angka("SELECT COUNT(*) FROM transaksi").intValueExact()==1);
        javax.swing.SwingUtilities.invokeAndWait(()->{
            try {
                var panel=new ManajemenSimpanan();
                var field=ManajemenSimpanan.class.getDeclaredField("cbjenis");
                field.setAccessible(true);
                var box=(javax.swing.JComboBox<?>)field.get(panel);
                cek(!box.isEditable() && box.getItemCount()==3);
                var filter=Transaksi.class.getDeclaredField("cbJenTransaksi");
                filter.setAccessible(true);
                var pilihan=(javax.swing.JComboBox<?>)filter.get(new Transaksi());
                for(int i=0;i<pilihan.getItemCount();i++)
                    cek(!pilihan.getItemAt(i).toString().contains("Sukarela"));
            } catch(ReflectiveOperationException e){throw new AssertionError(e);}
        });
        System.out.println("Pokok + Wajib OK, jenis lama ditolak, saldo dan transaksi tetap");
        int[] tarif={6,12,18,24,24};
        for(int j=1;j<=5;j++){
            var akad=Akad.hitung(rp("12000000"),j*12,BigDecimal.valueOf(tarif[j-1]));
            cek(akad.total().intValueExact()==12000000+tarif[j-1]*120000);
        }
        try{Akad.hitung(rp("1000"),61,rp("1"));throw new AssertionError();}catch(IllegalArgumentException ok){}
        System.out.println("5 tenor OK");
        cek(new UserDAO().login("Admin Uji","lokal-uji")!=null);
        utils.SesiLogin.masuk(1,null,"Admin Uji","Admin");
        var t=new TransaksiDAO();
        var lama=t.search("- Semua -",null,"").rows();
        System.out.println("lama="+lama.size()+" referensi="+lama.stream().filter(x->"Periksa referensi".equals(x.catatan())).count());
        cek(angka("SELECT COUNT(*) FROM v_akad WHERE basis='sekali' AND abs(angsuran_per_bulan-round(kewajiban/tenor_bulan,2))>0.01").intValue()==0);
        var p=new PinjamanDAO();
        cek(view.PengaturanSistem.nominalTransaksi("Rp 15.000.000").compareTo(rp("15000000"))==0);
        for(String teks:new String[]{"393333.33","393.333,33","393333,33"})
            cek(view.PengaturanSistem.nominalTransaksi(teks).compareTo(rp("393333.33"))==0);
        for(String teks:new String[]{"-200","12.34.56","1,2300"})
            cek(view.PengaturanSistem.nominalTransaksi(teks).signum()==0);
        String no=p.getAnggotaAktif().getFirst().noAnggota();
        try { p.simpan(no,rp("10000000"),36,"uji",""); throw new AssertionError(); }
        catch (IllegalArgumentException ok) {}
        cek(angka("SELECT COUNT(*) FROM pinjaman").signum()==0);
        cek(t.search("- Semua -",null,"").rows().size()==lama.size());
        String nomor=p.simpan(no,rp("12000000"),36,"uji","BPKB");
        int id=angka("SELECT MAX(id_pinjaman) FROM pinjaman").intValueExact();
        var rincian=p.searchByAnggota(no,"").getLast();
        cek(rincian.nomor().equals(nomor) && "Aktif".equals(rincian.status()));
        cek(rincian.diajukan()==null && rincian.jumlah().intValueExact()==12000000);
        cek(angka("SELECT COUNT(*) FROM pengajuan_tenor").signum()==0);
        cek(t.search("Pinjaman",null,no).rows().size()==1);
        cek(t.search("Pinjaman",null,no).totalKredit().intValueExact()==12000000);
        var a=new AngsuranDAO();
        cek(a.getPinjamanInfo(id).sisaPinjaman().compareTo(rp("14160000"))==0);
        try{a.insertAngsuran(id,1,new java.util.Date(),rp("14160001"),"uji");throw new AssertionError();}catch(SQLException ok){}
        try{a.insertAngsuran(id,1,new java.util.Date(0),rp("100"),"uji");throw new AssertionError();}catch(SQLException ok){}
        for(int i=1;i<=36;i++){
            var inf=a.getPinjamanInfo(id);
            cek(inf.perkiraanSisaAngsuran()==37-i);
            cek(inf.tagihanBerikutnya().compareTo(rp(i==36?"393333.45":"393333.33"))==0);
            a.insertAngsuran(id,i,new java.util.Date(),inf.tagihanBerikutnya(),"uji");
        }
        cek(a.getPinjamanInfo(id).sisaPinjaman().signum()==0);
        var pembayaran=t.search("Angsuran",null,no).rows();
        cek(pembayaran.size()==36);
        cek(lama.getFirst().catatan().equals("Saldo bertambah"));
        cek(t.search("Pinjaman",null,no).rows().getFirst().catatan().equals("Pinjaman aktif"));
        for (int i=0;i<35;i++) cek(pembayaran.get(i).catatan().equals("Sisa "+(35-i)+" angsuran"));
        cek(pembayaran.getLast().catatan().equals("Lunas"));
        cek(t.search("Angsuran",null,"Sisa 35 angsuran").rows().size()==1);
        cek(pembayaran.get(11).keterangan().equals("Pembayaran kedua belas berhasil - uji"));
        cek(pembayaran.getLast().keterangan().equals("Pembayaran terakhir berhasil (ke-36) - uji"));
        cek(AngsuranDAO.labelPembayaran(60).equals("Pembayaran keenam puluh"));
        cek(angka("SELECT COUNT(*) FROM pinjaman WHERE id_pinjaman="+id+" AND status='Lunas'").intValue()==1);
        System.out.println("direct disbursement, collateral, overpayment, 36x, lunas OK");
        var now=java.time.LocalDate.now();
        var d=Date.valueOf(now);
        cek(t.search("Angsuran",d,no,now.getMonthValue(),now.getYear()).rows().size()>=36);
        var l=new LaporanDAO();
        var shu=new SHUDAO();
        int tahun=now.getYear();
        cek(shu.proses(tahun-1,false).hasil().saldo().isEmpty());
        var awal=shu.estimasi(now.getYear()).neto();
        t.catat(true,rp("40000"),"uji",d);
        t.catat(false,rp("45000"),"uji",d);
        cek(t.search("Lainnya",null,"Biaya operasional").rows().size()==1);
        cek(t.search("Lainnya",null,"Pendapatan tambahan").rows().size()==1);
        cek(shu.estimasi(now.getYear()).neto().subtract(awal).intValueExact()==5000);
        cek(new DashboardDAO().getRingkasan().kasMasukHariIni().compareTo(angka("SELECT SUM(debet) FROM transaksi WHERE DATE(tanggal)=CURDATE()"))==0);
        var estimasi=shu.estimasi(tahun);
        cek(estimasi.neto().compareTo(rp("2165000"))==0);
        var draft=shu.proses(tahun,true);
        cek(draft.tersimpan() && draft.hasil().alokasi()==null);
        var hasil=shu.proses(tahun,false).hasil();
        cek(hasil.jasa().isEmpty() && hasil.totalPorsi().compareTo(rp("100"))==0);
        cek(angka("SELECT COUNT(*) FROM shu_anggota WHERE alokasi IS NOT NULL OR jasa_modal IS NOT NULL").intValue()==0);
        cek(angka("SELECT COUNT(*) FROM agunan WHERE id_pinjaman="+id).intValue()==1);
        cek(angka("SELECT SUM(bunga_diterima) FROM v_rincian WHERE referensi_id IN (SELECT id_angsuran FROM angsuran WHERE id_pinjaman="+id+") AND jenis_transaksi='Angsuran'").intValueExact()==2160000);
        var pdfSHU=net.sf.jasperreports.engine.JasperExportManager.exportReportToPdf(LaporanSHU.buat(hasil,true));
        cek(pdfSHU.length>0);
        System.out.println("SHU OK PDF "+pdfSHU.length);
        cek(t.search("Simpanan Pokok",null,no).rows().size()==1);
        cek(t.search("Angsuran",null,no,null,now.getYear()-1).rows().isEmpty());
        cek(t.search("Angsuran",null,no,null,now.getYear()).rows().getLast().sisa().signum()==0);
        for(String jenis:new String[]{"anggota","simpanan","pinjaman","angsuran","transaksi"}){
            System.out.println(jenis+" "+l.getLaporan(new LaporanDAO.Filter(jenis,null,null,"-- semua --",false)).rows().size());
        }
        javax.swing.SwingUtilities.invokeAndWait(()->{new view.Transaksi();new view.ManajemenPinjaman();new view.Angsuran();new view.SHU();});
        System.out.println("4 panels OK");
        for(String laporan:new String[]{"Transaksi","Pinjaman","Angsuran","Anggota","Simpanan"}){
            try{
                var params = new java.util.HashMap<String,Object>();
                for(String k:new String[]{"ANGGOTA","SIMPANAN","PINJAMAN","ANGSURAN","TRANSAKSI"})params.put("ORDER_"+k,"1 ASC");
                var jasper=new JasperReportDAO().buatLaporan(Uji.class.getResourceAsStream("/resources/reports/Report"+laporan+".jrxml"),params);
                var pdf=net.sf.jasperreports.engine.JasperExportManager.exportReportToPdf((net.sf.jasperreports.engine.JasperPrint)jasper);
                System.out.println("PDF "+laporan+" "+pdf.length);
            }catch(Throwable e){throw new AssertionError(laporan,e);}
        }
        try {
            new AnggotaDAO().deleteJikaSelesai(no);
            throw new AssertionError();
        } catch(SQLException ex) { cek(ex.getMessage().contains("riwayat")); }
        long ref=angka("SELECT MAX(id_transaksi) FROM transaksi WHERE jenis_transaksi='Angsuran'").longValueExact();
        cek(!t.delete(ref));
        p.simpan(no,rp("1200000"),12,"parsial",null);
        cek(angka("SELECT COUNT(*) FROM agunan").intValueExact()==1);
        int baru=angka("SELECT MAX(id_pinjaman) FROM pinjaman").intValueExact();
        int anggota=a.getPinjamanInfo(baru).idAnggota();
        cek(a.getAngsuranBerikutnya(baru)==1);
        var dasbor=new DashboardAnggotaDAO();
        a.insertAngsuran(baru,1,new java.util.Date(),rp("1000"),"parsial");
        cek(dasbor.getRingkasan(anggota).progressAngsuran().equals("0/12 bulan"));
        a.insertAngsuran(baru,2,new java.util.Date(),rp("105000"),"parsial");
        cek(dasbor.getRingkasan(anggota).progressAngsuran().equals("1/12 bulan"));
        System.out.println("Proteksi riwayat dan angsuran parsial OK");
        a.insertAngsuran(baru,3,new java.util.Date(),a.getPinjamanInfo(baru).sisaPinjaman(),"");
        var parsial=t.search("Angsuran",null,no).rows();
        cek(parsial.get(36).catatan().equals("Sisa 12 angsuran"));
        cek(parsial.get(37).catatan().equals("Sisa 11 angsuran"));
        cek(parsial.getLast().catatan().equals("Lunas"));
        cek(parsial.getLast().keterangan().equals("Pembayaran terakhir berhasil (ke-3)"));
        try(var c=Koneksi.getConnection();var stmt=c.createStatement()){
            stmt.executeUpdate("INSERT INTO transaksi(jenis_transaksi,referensi_tabel,referensi_id,debet,kredit,tanggal) VALUES ('Angsuran','angsuran',999999,100,0,NOW())");
        }
        cek(t.search("Angsuran",null,"Periksa referensi").rows().size()==1);
        System.out.println("Catatan 36 angsuran, parsial, pelunasan awal, SHU, referensi OK");
        cek(shu.estimasi(tahun).bermasalah()==1);
        try {simpanan.insert(no,"Simpanan Pokok",rp("1000000"),"uji");throw new AssertionError();}
        catch(SQLException e){cek(e.getMessage().contains("sudah dibayar"));}
        try {simpanan.insert(no,"Simpanan Wajib",rp("9999"),"uji");throw new AssertionError();}
        catch(SQLException e){cek(e.getMessage().contains("minimal"));}
        simpanan.insert(no,"Simpanan Wajib",rp("10000"),"uji perubahan");
        try {simpanan.insert(no,"Simpanan Wajib",rp("20000"),"uji");throw new AssertionError();}
        catch(SQLException e){cek(e.getMessage().contains("sudah dibayar"));}
        cek(angka("SELECT COUNT(*) FROM simpanan").intValueExact()==2);
        cek(angka("SELECT SUM(debet) FROM transaksi WHERE jenis_transaksi='Simpanan'").intValueExact()==1010000);
        var revisi=shu.proses(tahun,false);
        cek(!revisi.tersimpan() && revisi.hasil().total().subtract(hasil.total()).intValueExact()==10000);
        // Contoh hasil lama hanya di database uji terisolasi.
        try(var c=Koneksi.getConnection();var ps=c.prepareStatement("""
                INSERT INTO shu_anggota(tahun_buku,id_anggota,pokok,wajib,total_simpanan,porsi,alokasi,jasa_modal,tanggal_hitung)
                VALUES(?,?,100000,200000,300000,100,45000,45000,NOW())
                """)){
            ps.setInt(1,tahun-1);
            ps.setInt(2,anggota);
            ps.executeUpdate();
        }
        var arsip=shu.proses(tahun-1,false);
        cek(arsip.tersimpan() && arsip.hasil().dibagikan().intValueExact()==45000);
        try {shu.proses(tahun-1,true);throw new AssertionError();}
        catch(SQLException ex){cek(ex.getMessage().contains("menimpanya"));}
        cek(shu.proses(tahun-1,false).hasil().equals(arsip.hasil()));
        cek(net.sf.jasperreports.engine.JasperExportManager.exportReportToPdf(LaporanSHU.buat(arsip.hasil(),true)).length>0);
        System.out.println("SHU estimasi, draf tanpa alokasi, arsip dilindungi, PDF lama OK");
        // Data lama dan kegagalan pencairan buatan hanya pada database demo sementara.
        try(var c=Koneksi.getConnection();var stmt=c.createStatement()){
            stmt.executeUpdate("INSERT INTO pengajuan_tenor(id_anggota,nominal,tenor,tarif) VALUES ("+anggota+",800000,12,6)");
            stmt.executeUpdate("CREATE TRIGGER uji_gagal BEFORE INSERT ON transaksi FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='uji batal cair'");
        }
        cek(p.searchByAnggota(no,"Pengajuan").size()==1);
        try {p.simpan(no,rp("10000000"),12,"uji gagal","BPKB");throw new AssertionError();}
        catch(SQLException ex){cek(ex.getMessage().contains("uji batal cair"));}
        cek(angka("SELECT COUNT(*) FROM pinjaman").intValueExact()==2);
        cek(angka("SELECT COUNT(*) FROM agunan").intValueExact()==1);
        cek(angka("SELECT COUNT(*) FROM pengajuan_tenor WHERE keputusan='Pengajuan' AND id_pinjaman IS NULL").intValueExact()==1);
        cek(t.search("Pinjaman",null,no).rows().size()==2);
        System.out.println("Arsip tetap, rollback pinjaman dan agunan OK");
        System.out.println("DONE");
    }
}