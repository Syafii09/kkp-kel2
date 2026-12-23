/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import dao.UserDAO;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import utils.LogoManager;

/**
 *
 * @author Rangga
 */
public class Pengaturan extends javax.swing.JPanel {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Pengaturan.class.getName());
    private final UserDAO userDAO = new UserDAO();
    private final String groupUserLogin;
    private RoleGroup selectedRoleFilter;

    /**
     * Creates new form Pengaturan
     */
    public Pengaturan() {
        this("Admin");
    }

    public Pengaturan(String groupUserLogin) {
        this.groupUserLogin = groupUserLogin == null || groupUserLogin.isBlank() ? "-" : groupUserLogin;
        initComponents();
        utils.PanelStyleUtil.makeCard(pnlAksi, 16);
        setupCardStyles();
        setupUserHakAkses();
        setupKonfigurasiSistem();
        applyNamaKoperasiKeTentang();
    }

    private void setupCardStyles() {
        utils.PanelStyleUtil.makeCard(jPanel10, 16);
        utils.PanelStyleUtil.makeCard(jPanel11, 16);
        utils.PanelStyleUtil.makeCard(jPanel9, 16);
    }

    private void applyNamaKoperasiKeTentang() {
        String nama = PengaturanSistem.muat().namaKoperasi();
        jLabel19.setText(nama);
    }

    private void setupKonfigurasiSistem() {
        muatKonfigurasiSistem();
        muatPreviewLogo();
        BtPilihFile.addActionListener(e -> pilihFileLogo());
        BtSimpan.addActionListener(e -> simpanProfileKoperasi(true));
        BtReset.addActionListener(e -> resetProfileKoperasi());

        // keuangan ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â tombol Simpan dan Reset
        BtSimpanKeu.addActionListener(e -> simpanKonfigurasiSistem(true));
        BtResetKeu.addActionListener(e -> resetKonfigurasiKeuangan());

        // keuangan ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â simpan otomatis saat berubah
        cbbMatauang.addActionListener(e -> simpanKonfigurasiSistem(false));
        tfPersenbunga.addActionListener(e -> simpanKonfigurasiSistem(true));
        tfSimpananWajib.addActionListener(e -> simpanKonfigurasiSistem(true));

        FocusAdapter autoSaveKeuangan = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                simpanKonfigurasiSistem(false);
            }
        };
        tfPersenbunga.addFocusListener(autoSaveKeuangan);
        tfSimpananWajib.addFocusListener(autoSaveKeuangan);

        // profile ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â simpan saat focus hilang dari field profile
        FocusAdapter autoSaveProfile = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                simpanProfileKoperasi(false);
            }
        };
        tfNamakoperasi.addFocusListener(autoSaveProfile);
        tfAlamatpengaturan.addFocusListener(autoSaveProfile);
        tfNotelppengaturan.addFocusListener(autoSaveProfile);
        tfEmailpengaturan.addFocusListener(autoSaveProfile);

        tfNamakoperasi.addActionListener(e -> simpanProfileKoperasi(true));
        tfAlamatpengaturan.addActionListener(e -> simpanProfileKoperasi(true));
        tfNotelppengaturan.addActionListener(e -> simpanProfileKoperasi(true));
        tfEmailpengaturan.addActionListener(e -> simpanProfileKoperasi(true));
    }

    private void muatPreviewLogo() {
        String path = LogoManager.getPath();
        // BtPilihFile juga jadi tombol preview ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â teks menampilkan nama file jika sudah dipilih
        if (path != null) {
            BtPilihFile.setText(new File(path).getName());
            BtPilihFile.setToolTipText(path);
        } else {
            BtPilihFile.setText("Pilih File");
            BtPilihFile.setToolTipText("Klik untuk memilih file logo koperasi (PNG/JPG)");
        }
    }

    private void pilihFileLogo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih File Logo Koperasi");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (*.png, *.jpg, *.jpeg, *.gif, *.bmp)", "png", "jpg", "jpeg", "gif", "bmp"));
        chooser.setAcceptAllFileFilterUsed(false);

        // buka di direktori terakhir atau home
        String pathLama = LogoManager.getPath();
        if (pathLama != null) {
            chooser.setCurrentDirectory(new File(pathLama).getParentFile());
        }

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        LogoManager.simpanPath(file.getAbsolutePath());
        muatPreviewLogo();
        JOptionPane.showMessageDialog(this,
                "Logo berhasil diubah ke:\n" + file.getName()
                + "\n\nLogo baru akan tampil di seluruh aplikasi.",
                "Logo Diperbarui", JOptionPane.INFORMATION_MESSAGE);
    }

    private void muatKonfigurasiSistem() {
        PengaturanSistem.Data data = PengaturanSistem.muat();
        cbbMatauang.setSelectedItem(data.mataUang());
        tfPersenbunga.setText(data.persenBunga().stripTrailingZeros().toPlainString());
        tfSimpananWajib.setText(PengaturanSistem.formatUang(data.simpananWajib(), data.mataUang()));
        tfNamakoperasi.setText(data.namaKoperasi() == null ? "" : data.namaKoperasi());
        tfAlamatpengaturan.setText(data.alamat() == null ? "" : data.alamat());
        tfNotelppengaturan.setText(data.noTelepon() == null ? "" : data.noTelepon());
        tfEmailpengaturan.setText(data.email() == null ? "" : data.email());
    }

    private void simpanKonfigurasiSistem(boolean tampilkanPesan) {
        BigDecimal bunga = PengaturanSistem.parseNominal(tfPersenbunga.getText());
        BigDecimal simpananWajib = PengaturanSistem.nominalTransaksi(
                tfSimpananWajib.getText().trim().replaceFirst("^(RM|\\$)\\s*", ""));
        if (simpananWajib.compareTo(dao.SimpananDAO.MINIMAL_WAJIB) < 0) {
            tfSimpananWajib.setText(PengaturanSistem.formatUang(PengaturanSistem.muat().simpananWajib()));
            JOptionPane.showMessageDialog(this,"Minimum simpanan wajib paling rendah Rp10.000.","Periksa nominal",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String mataUang = cbbMatauang.getSelectedItem() == null
                ? "Rupiah(Rp)"
                : cbbMatauang.getSelectedItem().toString();

        try {
            PengaturanSistem.simpan(mataUang, bunga, simpananWajib);
            tfPersenbunga.setText(bunga.stripTrailingZeros().toPlainString());
            tfSimpananWajib.setText(PengaturanSistem.formatUang(simpananWajib, mataUang));

            if (tampilkanPesan) {
                JOptionPane.showMessageDialog(this, "Konfigurasi sistem berhasil disimpan.");
            }
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan konfigurasi sistem.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void simpanProfileKoperasi(boolean tampilkanPesan) {
        String nama     = tfNamakoperasi.getText().trim();
        String alamat   = tfAlamatpengaturan.getText().trim();
        String noTelp   = tfNotelppengaturan.getText().trim();
        String email    = tfEmailpengaturan.getText().trim();

        PengaturanSistem.Data current = PengaturanSistem.muat();
        String mataUang = current.mataUang();
        java.math.BigDecimal bunga = current.persenBunga();
        java.math.BigDecimal simpananWajib = current.simpananWajib();

        try {
            PengaturanSistem.simpanProfile(nama, alamat, noTelp, email, mataUang, bunga, simpananWajib);
            if (tampilkanPesan) {
                JOptionPane.showMessageDialog(this, "Profile koperasi berhasil disimpan.");
            }
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan profile koperasi.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetKonfigurasiKeuangan() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Reset data keuangan ke nilai dari database?\nPerubahan yang belum disimpan akan hilang.",
                "Konfirmasi Reset",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            PengaturanSistem.Data data = PengaturanSistem.muat();
            cbbMatauang.setSelectedItem(data.mataUang());
            tfPersenbunga.setText(data.persenBunga().stripTrailingZeros().toPlainString());
            tfSimpananWajib.setText(PengaturanSistem.formatUang(data.simpananWajib(), data.mataUang()));
            JOptionPane.showMessageDialog(this, "Konfigurasi keuangan berhasil direset.");
        }
    }

    private void resetProfileKoperasi() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Reset semua data profile ke nilai dari database?\nPerubahan yang belum disimpan akan hilang.",
                "Konfirmasi Reset",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            muatKonfigurasiSistem();
            muatPreviewLogo();
            LogoManager.simpanPath(null);
            muatPreviewLogo();
            JOptionPane.showMessageDialog(this, "Profile koperasi berhasil direset.");
        }
    }

    private void setupUserHakAkses() {
        setupTabelUser();
        pastikanRoleDefault();
        muatTreeGroupPengguna();
        TGroupPengguna.addTreeSelectionListener(this::pilihGroupPengguna);
        btEdituser.addActionListener(e -> editUserTerpilih());
        btHapususer.addActionListener(e -> hapusUserTerpilih());
        setAksiUserEnabled();
        loadUserByGroup(null);
    }

    private void setupTabelUser() {
        TabelUser.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "No", "No Anggota", "Nama", "Email", "Jabatan", "Role", "Status", "Waktu Dibuat"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        TabelUser.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        if (TabelUser.getColumnModel().getColumnCount() > 0) {
            TabelUser.getColumnModel().getColumn(0).setMinWidth(0);
            TabelUser.getColumnModel().getColumn(0).setPreferredWidth(0);
            TabelUser.getColumnModel().getColumn(0).setMaxWidth(0);
            TabelUser.getColumnModel().getColumn(1).setPreferredWidth(42);
            TabelUser.getColumnModel().getColumn(1).setMaxWidth(55);
            TabelUser.getColumnModel().getColumn(2).setPreferredWidth(110);
            TabelUser.getColumnModel().getColumn(3).setPreferredWidth(180);
            TabelUser.getColumnModel().getColumn(4).setPreferredWidth(220);
            TabelUser.getColumnModel().getColumn(5).setPreferredWidth(140);
            TabelUser.getColumnModel().getColumn(6).setPreferredWidth(150);
            TabelUser.getColumnModel().getColumn(7).setPreferredWidth(90);
            TabelUser.getColumnModel().getColumn(8).setPreferredWidth(150);
        }
        utils.TableStyleUtil.apply(TabelUser);
    }

    private void setAksiUserEnabled() {
        boolean admin = isAdminLogin();
        btTambahuser.setEnabled(admin);
        btEdituser.setEnabled(admin);
        btHapususer.setEnabled(admin);
        String tooltip = admin ? null : "Hanya Admin yang bisa tambah, edit, dan hapus user.";
        btTambahuser.setToolTipText(tooltip);
        btEdituser.setToolTipText(tooltip);
        btHapususer.setToolTipText(tooltip);
    }

    private boolean isAdminLogin() {
        return "Admin".equalsIgnoreCase(groupUserLogin) || "Super Admin".equalsIgnoreCase(groupUserLogin);
    }

    private boolean pastikanAdmin(String aksi) {
        if (isAdminLogin()) {
            return true;
        }

        JOptionPane.showMessageDialog(
                this,
                "Hanya Admin yang bisa " + aksi + " user.",
                "Akses Ditolak",
                JOptionPane.WARNING_MESSAGE
        );
        return false;
    }

    private void pastikanRoleDefault() {
        try {
            userDAO.pastikanRoleDefault();
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyiapkan role pengguna.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void muatTreeGroupPengguna() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Role Pengguna");

        try {
            for (UserDAO.RoleData role : userDAO.getRoles()) {
                root.add(new DefaultMutableTreeNode(new RoleGroup(
                        role.idRole(),
                        role.namaRole()
                )));
            }
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat group pengguna.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        TGroupPengguna.setModel(new DefaultTreeModel(root));
        TGroupPengguna.setRootVisible(true);
        TGroupPengguna.expandRow(0);
        TGroupPengguna.setSelectionRow(0);
    }

    private void pilihGroupPengguna(TreeSelectionEvent event) {
        TreePath path = event.getPath();
        if (path == null) {
            loadUserByGroup(null);
            return;
        }

        Object selected = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
        if (selected instanceof RoleGroup roleGroup) {
            loadUserByGroup(roleGroup);
        } else {
            loadUserByGroup(null);
        }
    }

    private void loadUserByGroup(RoleGroup roleGroup) {
        selectedRoleFilter = roleGroup;
        DefaultTableModel model = (DefaultTableModel) TabelUser.getModel();
        model.setRowCount(0);
        jLabel10.setText(roleGroup == null
                ? "Tabel User - Semua Role"
                : "Tabel User - " + roleGroup);

        try {
            int nomor = 1;
            Integer idGroup = roleGroup == null ? null : roleGroup.idGroup();
            for (UserDAO.UserData user : userDAO.getUsersByGroup(idGroup)) {
                model.addRow(new Object[]{
                    user.idUser(),
                    nomor++,
                    user.noAnggota(),
                    user.nama(),
                    user.email(),
                    user.jabatan(),
                    displayRole(user.namaGroup()),
                    user.status(),
                    user.createdAt()
                });
            }
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data user.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tambahUser() {
        if (!pastikanAdmin("menambah")) {
            return;
        }

        FormPengisianUser formUser = new FormPengisianUser();
        formUser.setModeTambah();
        formUser.setOnDataSaved(this::refreshDataUser);
        formUser.setVisible(true);
    }

    private void editUserTerpilih() {
        if (!pastikanAdmin("mengedit")) {
            return;
        }

        int modelRow = getSelectedUserModelRow();
        if (modelRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan diedit terlebih dahulu.", "Edit User", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) TabelUser.getModel();
        FormPengisianUser formUser = new FormPengisianUser();
        formUser.setModeEdit(
                (Integer) model.getValueAt(modelRow, 0),
                String.valueOf(model.getValueAt(modelRow, 3)),
                String.valueOf(model.getValueAt(modelRow, 4)),
                String.valueOf(model.getValueAt(modelRow, 6)),
                nilaiTabel(model.getValueAt(modelRow, 2)),
                nilaiTabel(model.getValueAt(modelRow, 5))
        );
        formUser.setOnDataSaved(this::refreshDataUser);
        formUser.setVisible(true);
    }

    private void hapusUserTerpilih() {
        if (!pastikanAdmin("menghapus")) {
            return;
        }

        int modelRow = getSelectedUserModelRow();
        if (modelRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan dihapus terlebih dahulu.", "Hapus User", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) TabelUser.getModel();
        int idUser = (Integer) model.getValueAt(modelRow, 0);
        String nama = String.valueOf(model.getValueAt(modelRow, 3));

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Hapus user " + nama + "?",
                "Hapus User",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            userDAO.delete(idUser);
            JOptionPane.showMessageDialog(this, "User berhasil dihapus.");
            refreshDataUser();
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus user.\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getSelectedUserModelRow() {
        int selectedRow = TabelUser.getSelectedRow();
        return selectedRow < 0 ? -1 : TabelUser.convertRowIndexToModel(selectedRow);
    }

    private void refreshDataUser() {
        loadUserByGroup(selectedRoleFilter);
    }

    private String nilaiTabel(Object value) {
        return value == null ? "" : value.toString();
    }

    private String displayRole(String namaRole) {
        if ("Pengguna".equalsIgnoreCase(namaRole)) {
            return "User/Pengguna (Anggota)";
        }

        return namaRole;
    }

    private record RoleGroup(int idRole, String namaRole) {
        public int idGroup() {
            return idRole;
        }

        public String namaGroup() {
            return namaRole;
        }

        @Override
        public String toString() {
            if ("Pengguna".equalsIgnoreCase(namaRole)) {
                return "User/Pengguna (Anggota)";
            }

            return namaRole;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlAksi = new javax.swing.JPanel();

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TGroupPengguna = new javax.swing.JTree();
        jPanel4 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelUser = new javax.swing.JTable();
        btHapususer = new javax.swing.JButton();
        btEdituser = new javax.swing.JButton();
        btTambahuser = new javax.swing.JButton();
        PengaturanUmum = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cbbMatauang = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        tfPersenbunga = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        tfSimpananWajib = new javax.swing.JTextField();
        BtSimpanKeu = new javax.swing.JButton();
        BtResetKeu = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        tfNotelppengaturan = new javax.swing.JTextField();
        tfAlamatpengaturan = new javax.swing.JTextField();
        tfNamakoperasi = new javax.swing.JTextField();
        tfEmailpengaturan = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        BtPilihFile = new javax.swing.JButton();
        BtSimpan = new javax.swing.JButton();
        BtReset = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(241, 245, 249));

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setOpaque(false);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel3.setOpaque(false);

        jScrollPane2.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane2.setOpaque(false);

        javax.swing.tree.DefaultMutableTreeNode treeNode1 = new javax.swing.tree.DefaultMutableTreeNode("Group Pengguna");
        TGroupPengguna.setModel(new javax.swing.tree.DefaultTreeModel(treeNode1));
        jScrollPane2.setViewportView(TGroupPengguna);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 166, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel4.setOpaque(false);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Tabel User");

        TabelUser.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "No Anggota", "Nama", "Email", "Jabatan", "Role", "Status", "Waktu Dibuat"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(TabelUser);
        if (TabelUser.getColumnModel().getColumnCount() > 0) {
            TabelUser.getColumnModel().getColumn(0).setMaxWidth(30);
        }

        btHapususer.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btHapususer.setText("Delete");

        btEdituser.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btEdituser.setText("Edit");

        btTambahuser.setBackground(new java.awt.Color(0, 102, 255));
        btTambahuser.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btTambahuser.setForeground(new java.awt.Color(255, 255, 255));
        btTambahuser.setText("Add");
        btTambahuser.addActionListener(this::btTambahuserActionPerformed);

        pnlAksi.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        javax.swing.GroupLayout pnlAksiLayout = new javax.swing.GroupLayout(pnlAksi);
        pnlAksi.setLayout(pnlAksiLayout);
        pnlAksiLayout.setHorizontalGroup(
            pnlAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAksiLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(30, 30, 30)
                .addComponent(btTambahuser)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btEdituser)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btHapususer)
                .addContainerGap())
        );
        pnlAksiLayout.setVerticalGroup(
            pnlAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAksiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(jLabel10)
                    .addComponent(btTambahuser)
                    .addComponent(btEdituser)
                    .addComponent(btHapususer))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 468, Short.MAX_VALUE)
                    .addComponent(pnlAksi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlAksi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, 110, 244, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane1.addTab("User & Hak Acces", jPanel2);

        PengaturanUmum.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        PengaturanUmum.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jPanel10.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel23.setText("Pengaturan Keuangan");

        jLabel5.setText("Mata Uang");

        cbbMatauang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Rupiah(Rp)", "Dolar Amerika($)", "Ringgit(RM)" }));

        jLabel6.setText("Persen Bunga");

        jLabel24.setText("Min. Simpanan Wajib");

        BtSimpanKeu.setText("Save");

        BtResetKeu.setText("Clear");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel24)
                    .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel10Layout.createSequentialGroup()
                            .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGap(18, 18, 18)
                            .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(cbbMatauang, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(tfPersenbunga)
                                .addComponent(tfSimpananWajib)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtResetKeu)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BtSimpanKeu)
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbbMatauang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(tfPersenbunga)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(tfSimpananWajib)
                    .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtSimpanKeu)
                    .addComponent(BtResetKeu))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel11.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel1.setText("Nama Koperasi");

        jLabel2.setText("Alamat");

        jLabel3.setText("No. Telepon");

        jLabel4.setText("Email");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setText("Pengaturan Profile");

        jLabel7.setText("Logo");

        BtPilihFile.setText("Pilih File");

        BtSimpan.setText("Save");

        BtReset.setText("Clear");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel25, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel7)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(BtPilihFile, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tfNamakoperasi, 120, 220, Short.MAX_VALUE)
                            .addComponent(tfAlamatpengaturan, 120, 220, Short.MAX_VALUE)
                            .addComponent(tfNotelppengaturan, 120, 220, Short.MAX_VALUE)
                            .addComponent(tfEmailpengaturan, 120, 220, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(BtReset)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BtSimpan)))
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(tfNamakoperasi)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BtPilihFile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(tfAlamatpengaturan)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(tfNotelppengaturan)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfEmailpengaturan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtSimpan)
                    .addComponent(BtReset))
                .addContainerGap(129, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout PengaturanUmumLayout = new javax.swing.GroupLayout(PengaturanUmum);
        PengaturanUmum.setLayout(PengaturanUmumLayout);
        PengaturanUmumLayout.setHorizontalGroup(
            PengaturanUmumLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        PengaturanUmumLayout.setVerticalGroup(
            PengaturanUmumLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Konfigurasi Sistem", PengaturanUmum);

        jPanel9.setAlignmentX(0.0F);
        jPanel9.setAlignmentY(0.0F);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Developed by");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("Rangga Danuarta | Syafii Muhammad Arif | Ferry Kadafi");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Sabilarrusdi | Beni Akbar Suparman | Muhammad Alfaridzi | Julfi Alfiansyah");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("Teknologi Utama");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Netbeans | Java | Html | Mysql");

        jLabel18.setForeground(new java.awt.Color(153, 153, 153));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel18.setText("Dibuat Oleh Kelompok 2 Pemrograman Visual - Versi 1.0");
        jLabel18.setToolTipText("");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("Koperasi Raya Abadi Saudara");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("Version 1.0");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("Universitas Indraprasta PGRI");

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("2026");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 638, Short.MAX_VALUE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, 638, Short.MAX_VALUE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel21, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel19)
                .addGap(0, 0, 0)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13)
                .addGap(0, 0, 0)
                .addComponent(jLabel14)
                .addGap(0, 0, 0)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel16)
                .addGap(0, 0, 0)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel21)
                .addGap(0, 0, 0)
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 120, Short.MAX_VALUE)
                .addComponent(jLabel18))
        );

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Tentang", jPanel8);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btTambahuserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btTambahuserActionPerformed
        tambahUser();
    }//GEN-LAST:event_btTambahuserActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlAksi;
    private javax.swing.JButton BtPilihFile;
    private javax.swing.JButton BtReset;
    private javax.swing.JButton BtResetKeu;
    private javax.swing.JButton BtSimpan;
    private javax.swing.JButton BtSimpanKeu;
    private javax.swing.JPanel PengaturanUmum;
    private javax.swing.JTree TGroupPengguna;
    private javax.swing.JTable TabelUser;
    private javax.swing.JButton btEdituser;
    private javax.swing.JButton btHapususer;
    private javax.swing.JButton btTambahuser;
    private javax.swing.JComboBox<String> cbbMatauang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField tfAlamatpengaturan;
    private javax.swing.JTextField tfEmailpengaturan;
    private javax.swing.JTextField tfNamakoperasi;
    private javax.swing.JTextField tfNotelppengaturan;
    private javax.swing.JTextField tfPersenbunga;
    private javax.swing.JTextField tfSimpananWajib;
    // End of variables declaration//GEN-END:variables
}
