package view;
import java.awt.*;
import javax.swing.*;
import dao.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;

public class UjiForm {
    static SHU shu;
    static void tungguSHU() throws Exception {
        var idle=new java.util.concurrent.atomic.AtomicBoolean();
        do {
            Thread.sleep(100);
            EventQueue.invokeAndWait(()->idle.set(!(boolean)field(shu,"sibuk")));
        } while (!idle.get());
    }
    static ManajemenPinjaman panel;
    static JComboBox<?> anggota;
    static JTable tabel;
    static List<String> dialog=new ArrayList<>();
    static Object field(Object p,String n) {
        try {
            var f=p.getClass().getDeclaredField(n);
            f.setAccessible(true);
            return f.get(p);
        } catch(Exception e){throw new AssertionError(e);}
    }
    static void cek(boolean ok){if(!ok)throw new AssertionError("Uji form "+dialog);}
    static <T> T cari(Container c,Class<T> cl,String teks) {
        for(Component x:c.getComponents()){
            if(cl.isInstance(x) && (teks==null || x instanceof JButton b && teks.equals(b.getText())))return cl.cast(x);
            if(x instanceof Container k){var hasil=cari(k,cl,teks);if(hasil!=null)return hasil;}
        }
        return null;
    }
    static void handleDialogs(){
        for(Window w:Window.getWindows()){
            if(!(w instanceof JDialog d) || !w.isShowing())continue;
            var pane=cari(d,JOptionPane.class,null);
            if(pane==null)continue;
            dialog.add(d.getTitle());
            System.out.println("Form: "+pane.getMessage());
            pane.setValue(JOptionPane.OK_OPTION);
        }
    }
    static void isi(String nama,String teks){((JTextField)field(panel,nama)).setText(teks);}
    static void jalankan()throws Exception{
        cek(System.getenv("KKP_URL").matches("jdbc:mysql://127.0.0.1:[0-9]+/audit[?].*"));
        cek(new UserDAO().login("Admin Uji","lokal-uji")!=null);
        utils.SesiLogin.masuk(1,null,"Admin Uji","Admin");
        Login.applyLookAndFeel();
        EventQueue.invokeAndWait(()->{
            new javax.swing.Timer(150,e->handleDialogs()).start();
            var frame=new JFrame();
            frame.setLocation(-9000,-9000);
            frame.setSize(1250,650);
            panel=new ManajemenPinjaman();
            frame.add(panel);
            frame.setVisible(true);
            anggota=(JComboBox<?>)field(panel,"cbAnggotaPinjaman");
            tabel=(JTable)field(panel,"tabelDaftarpinjaman");
            anggota.setSelectedIndex(0);
        });
        EventQueue.invokeAndWait(()->{
            anggota.hidePopup();
            isi("tfJumlahPinjaman","12.000.000");
            ((JComboBox<?>)field(panel,"cmbTenor")).setSelectedIndex(3);
            ((JComboBox<?>)field(panel,"cmbJaminan")).setSelectedIndex(1);
            isi("tfStatusPinjaman","Modal usaha");
            ((JButton)field(panel,"btnSimpanPinjaman")).doClick();
        });
        EventQueue.invokeAndWait(()->{
            System.out.println("Setelah Simpan: "+tabel.getRowCount()+" baris, "+tabel.getValueAt(0,6));
            cek(tabel.getRowCount()==1 && "Aktif".equals(tabel.getValueAt(0,6)));
            cek(tabel.getValueAt(0,3).toString().contains("12.000.000"));
            cek(cari(panel,JButton.class,"Daftar pengajuan")==null);
            cek(((JButton)field(panel,"btnSimpanPinjaman")).getText().equals("Simpan"));
            cek(dialog.size()==1);
        });
        cek(new TransaksiDAO().search("Pinjaman",null,"").rows().size()==1);
        cek(new TransaksiDAO().search("Pinjaman",null,"").totalKredit().compareTo(new BigDecimal("12000000"))==0);
        EventQueue.invokeAndWait(()->{
            var a = new Angsuran();
            ((JComboBox<?>)field(a,"cbbnopinjaman")).setSelectedIndex(0);
            var nomor=(JTextField)field(a,"tang");
            var ket=(JTextField)field(a,"tketang");
            var simpan=(JButton)field(a,"btnsimpanang");
            cek(!nomor.isEditable() && nomor.getText().equals("1") && ket.getText().equals("Pembayaran pertama"));
            simpan.doClick();
            cek(((JTable)field(a,"tabelangsuran")).getRowCount()==1);
            cek(nomor.getText().equals("2") && ket.getText().equals("Pembayaran kedua"));
            ket.setText(ket.getText()+" - Transfer");
            simpan.doClick();
            cek(((JTable)field(a,"tabelangsuran")).getRowCount()==2);
            cek(nomor.getText().equals("3") && ket.getText().equals("Pembayaran ketiga"));
            var s = new ManajemenSimpanan();
            ((JComboBox<?>)field(s,"cbNoanggota")).setSelectedIndex(0);
            var simpanan=(JTable)field(s,"tbSimpanan");
            int awal=simpanan.getRowCount();
            var jenis=(JComboBox<?>)field(s,"cbjenis");
            var setoran=(JButton)field(s,"btSimpan");
            var nominal=(JTextField)field(s,"tfNominal");
            jenis.setSelectedItem("Simpanan Pokok");
            cek(!setoran.isEnabled() && !nominal.isEditable() && nominal.getText().contains("1.000.000"));
            jenis.setSelectedItem("Simpanan Wajib");
            cek(setoran.isEnabled() && nominal.isEditable() && nominal.getText().contains("10.000"));
            nominal.setText("9.999");
            setoran.doClick();
            cek(simpanan.getRowCount()==awal && setoran.isEnabled());
            nominal.setText("25.000");
            setoran.doClick();
            cek(!nominal.isEditable() && nominal.getText().contains("25.000"));
            cek(!setoran.isEnabled() && ((JLabel)field(s,"jLabel7")).getText().contains("sudah dibayar"));
            setoran.doClick();
            System.out.println("Setoran: "+awal+" -> "+simpanan.getRowCount());
            cek(awal==1 && simpanan.getRowCount()==awal+1);
        });
        var rows=new TransaksiDAO().search("Angsuran",null,"").rows();
        cek(rows.size()==2 && rows.getFirst().catatan().equals("Sisa 35 angsuran"));
        cek(rows.getFirst().keterangan().equals("Pembayaran pertama berhasil"));
        cek(rows.getLast().keterangan().equals("Pembayaran kedua berhasil - Transfer"));
        EventQueue.invokeAndWait(()->{
            var tabelKas=(JTable)field(new Transaksi(),"tabeltransaksi");
            cek(tabelKas.getColumnName(13).equals("Catatan"));
            var catatan=new ArrayList<String>();
            for(int i=0;i<tabelKas.getRowCount();i++) catatan.add(tabelKas.getValueAt(i,13).toString());
            System.out.println(catatan);
            cek(catatan.containsAll(List.of("Saldo bertambah","Pinjaman aktif","Sisa 35 angsuran","Sisa 34 angsuran")));
        });
        EventQueue.invokeAndWait(()->{
            var frame=new JFrame();
            frame.setLocation(-9000,-9000);
            frame.setSize(1050,600);
            shu=new SHU();
            frame.add(shu);
            frame.setVisible(true);
        });
        tungguSHU();
        int tahun=java.time.Year.now().getValue();
        var dao=new SHUDAO();
        cek(dao.estimasi(tahun).neto().intValueExact()==120000);
        EventQueue.invokeAndWait(()->{
            JTable tabel=(JTable)field(shu,"tblSHU");
            cek(tabel.getColumnCount()==5 && tabel.getRowCount()==1);
            cek(cari(shu,JButton.class,"Hitung SHU")==null);
            cek(cari(shu,JButton.class,"Lihat Laporan SHU").isEnabled());
            cari(shu,JButton.class,"Estimasi dari transaksi").doClick();
            cari(shu,JButton.class,"Simpan Hasil").doClick();
        });
        tungguSHU();
        var draf=dao.proses(tahun,false);
        cek(draf.tersimpan() && draf.hasil().alokasi()==null && draf.hasil().jasa().isEmpty());
        System.out.println("SHU 5 kolom, tanpa tombol hitung, estimasi 120000, draf OK");
        System.out.println("FORM OK");
    }
    public static void main(String[] a){
        var batas=new java.util.Timer(true);
        batas.schedule(new TimerTask(){public void run(){System.exit(2);}},45000);
        try{jalankan();System.exit(0);}catch(Throwable t){t.printStackTrace();System.exit(1);}
    }
}