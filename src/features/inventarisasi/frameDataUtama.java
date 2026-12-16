/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.inventarisasi;

import com.toedter.calendar.JDateChooser;
import core.ComboItem;
import core.DbCrud;
import core.Session;
import core.UIHelper;
import core.Validator;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 *
 * @author Apriadi Salim
 */
public class frameDataUtama extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameDataUtama.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    private JComboBox<ComboItem> cmbPetak;
    private final JDateChooser dcTanggal = new JDateChooser();

    // 23 Field atribut Petak Ukur
    private final JTextField txtNoPu = new JTextField();
    private final JTextField txtKoorX = new JTextField();
    private final JTextField txtKoorY = new JTextField();
    private final JTextField txtLuasPu = new JTextField();
    private final JTextField txtTanamSela = new JTextField();
    private final JTextField txtTahunTanam = new JTextField();
    private final JTextField txtJarakTanam = new JTextField();
    private final JTextField txtUmurTgk = new JTextField();
    private final JTextField txtKeadaanKes = new JTextField();
    private final JTextField txtKerataanTgk = new JTextField();
    private final JTextField txtKemurnian = new JTextField();
    private final JTextField txtBentukLap = new JTextField();
    private final JTextField txtDerajatLereng = new JTextField();
    private final JTextField txtArahLereng = new JTextField();
    private final JTextField txtKemiringanLap = new JTextField();
    private final JTextField txtJnsTanah = new JTextField();
    private final JTextField txtTinKarang = new JTextField();
    private final JTextField txtKeadaan = new JTextField();
    private final JTextField txtJnsBatu = new JTextField();
    private final JTextField txtJnsHumus = new JTextField();
    private final JTextField txtPenemuan = new JTextField();
    private final JTextField txtErosi = new JTextField();
    private final JTextField txtTinggiTempat = new JTextField();
    
    /**
     * Creates new form frameDataUtama
     */
    public frameDataUtama() {
        initComponents();
        loadUI();
        loadDropdown();
        loadData("");
        resetForm();
        UIHelper.bindAutoRefreshOnFocus(this, this::loadDropdown);
    }

    @SuppressWarnings("unchecked")
    private void loadUI() {
        UIHelper.styleFrame(this, "Data Utama Inventarisasi (Petak Ukur)", 1120, 700, false);

        cmbPetak = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox1;
        cmbPetak.setModel(new DefaultComboBoxModel<>());

        dcTanggal.setDateFormatString("yyyy-MM-dd");
        dcTanggal.setDate(new java.util.Date());

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Tanggal Ukur*", dcTanggal),
            UIHelper.field("Petak Hutan*", cmbPetak),
            UIHelper.field("No. Petak Ukur*", txtNoPu),
            UIHelper.field("Luas PU (Ha)*", txtLuasPu),
            UIHelper.field("Koordinat X*", txtKoorX),
            UIHelper.field("Koordinat Y*", txtKoorY),
            UIHelper.field("Tanaman Sela", txtTanamSela),
            UIHelper.field("Tahun Tanam", txtTahunTanam),
            UIHelper.field("Jarak Tanam", txtJarakTanam),
            UIHelper.field("Umur Tegakan (Thn)", txtUmurTgk),
            UIHelper.field("Keadaan Kesehatan", txtKeadaanKes),
            UIHelper.field("Kerataan Tegakan", txtKerataanTgk),
            UIHelper.field("Kemurnian", txtKemurnian),
            UIHelper.field("Bentuk Lapangan", txtBentukLap),
            UIHelper.field("Derajat Lereng (°)", txtDerajatLereng),
            UIHelper.field("Arah Lereng", txtArahLereng),
            UIHelper.field("Kemiringan Lap.", txtKemiringanLap),
            UIHelper.field("Jenis Tanah", txtJnsTanah),
            UIHelper.field("Tinggi Karang (m)", txtTinKarang),
            UIHelper.field("Keadaan", txtKeadaan),
            UIHelper.field("Jenis Batu", txtJnsBatu),
            UIHelper.field("Jenis Humus", txtJnsHumus),
            UIHelper.field("Penemuan", txtPenemuan),
            UIHelper.field("Erosi", txtErosi),
            UIHelper.field("Tinggi Tempat (mdpl)", txtTinggiTempat)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Inventarisasi Data Utama (Petak Ukur)",
                "Formulir lapangan 25 atribut petak ukur (scroll form untuk mengisi atribut opsional)",
                rows, buttons, jTextField1, jTable1, 2
        );

        UIHelper.setPlaceholder(txtNoPu, "Contoh: 1");
        UIHelper.setPlaceholder(txtLuasPu, "Contoh: 0.10");
        UIHelper.setPlaceholder(txtKoorX, "Contoh: -93.096734");
        UIHelper.setPlaceholder(txtKoorY, "Contoh: 70.0542324");

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> ubahData());
        jButton3.addActionListener(e -> hapusData());
        jButton4.addActionListener(e -> resetForm());

        jTextField1.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadData(jTextField1.getText().trim());
            }
        });

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = UIHelper.getSelectedModelRow(jTable1);
                if (row >= 0) {
                    selectedId = Long.valueOf(jTable1.getModel().getValueAt(row, 0).toString());
                    muatDetailById(selectedId);
                    UIHelper.setCrudMode(frameDataUtama.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
                }
            }
        });
    }

    private void loadDropdown() {
        db.isiComboBox(cmbPetak,
                "SELECT p.id_ptk, CONCAT('Petak ', p.nomor_ptk, ' (', b.nama_bdh, ' - ', r.nama_rph, ')') "
                + "FROM petak p JOIN rph r ON p.id_rph = r.id_rph JOIN bdh b ON r.id_bdh = b.id_bdh "
                + "ORDER BY b.nama_bdh, r.nama_rph, p.nomor_ptk",
                false, "");
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT du.id_PU, du.tanggal, CONCAT('Petak ', p.nomor_ptk, ' - ', r.nama_rph), "
                + "du.no_PU, du.luas_PU, CONCAT(du.koor_x, ', ', du.koor_y), "
                + "COALESCE(du.jns_tanah, '-'), COALESCE(du.keadaan_kes, '-') "
                + "FROM data_utama du "
                + "JOIN petak p ON du.id_ptk = p.id_ptk "
                + "JOIN rph r ON p.id_rph = r.id_rph "
                + "WHERE CAST(du.no_PU AS CHAR) LIKE ? OR r.nama_rph LIKE ? "
                + "OR COALESCE(du.jns_tanah, '') LIKE ? OR CAST(du.tanggal AS CHAR) LIKE ? "
                + "ORDER BY du.id_PU DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID PU", "Tanggal", "Petak - RPH", "No. PU", "Luas PU", "Koordinat (X, Y)", "Jenis Tanah", "Kesehatan"},
                key, key, key, key);
    }

    private void muatDetailById(long idPu) {
        String sql = "SELECT * FROM data_utama WHERE id_PU = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setLong(1, idPu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dcTanggal.setDate(rs.getDate("tanggal"));
                    UIHelper.selectComboById(cmbPetak, rs.getLong("id_ptk"));
                    txtNoPu.setText(str(rs.getObject("no_PU")));
                    txtKoorX.setText(str(rs.getObject("koor_x")));
                    txtKoorY.setText(str(rs.getObject("koor_y")));
                    txtLuasPu.setText(str(rs.getObject("luas_PU")));
                    txtTanamSela.setText(str(rs.getObject("tanam_sela")));
                    txtTahunTanam.setText(str(rs.getObject("tahun_tanam")));
                    txtJarakTanam.setText(str(rs.getObject("jarak_tanam")));
                    txtUmurTgk.setText(str(rs.getObject("umur_tgk")));
                    txtKeadaanKes.setText(str(rs.getObject("keadaan_kes")));
                    txtKerataanTgk.setText(str(rs.getObject("kerataan_tgk")));
                    txtKemurnian.setText(str(rs.getObject("kemurnian")));
                    txtBentukLap.setText(str(rs.getObject("bentuk_lap")));
                    txtDerajatLereng.setText(str(rs.getObject("derajat_lereng")));
                    txtArahLereng.setText(str(rs.getObject("arah_lereng")));
                    txtKemiringanLap.setText(str(rs.getObject("kemiringan_lap")));
                    txtJnsTanah.setText(str(rs.getObject("jns_tanah")));
                    txtTinKarang.setText(str(rs.getObject("tin_karang")));
                    txtKeadaan.setText(str(rs.getObject("keadaan")));
                    txtJnsBatu.setText(str(rs.getObject("jns_batu")));
                    txtJnsHumus.setText(str(rs.getObject("jns_humus")));
                    txtPenemuan.setText(str(rs.getObject("penemuan")));
                    txtErosi.setText(str(rs.getObject("erosi")));
                    txtTinggiTempat.setText(str(rs.getObject("tinggi_tempat")));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail Data Utama: " + e.getMessage());
        }
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private String optText(JTextField f) {
        String t = f.getText().trim();
        return t.isEmpty() ? null : t;
    }

    private Object[] kumpulkanNilai() {
        if (dcTanggal.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal Ukur wajib dipilih!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Long idPtk = UIHelper.getSelectedComboId(cmbPetak);
        if (idPtk == null) {
            JOptionPane.showMessageDialog(this, "Data Petak belum tersedia!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Integer noPu = Validator.parseInt(this, txtNoPu, "No. Petak Ukur", false);
        if (noPu == null) return null;
        Double luasPu = Validator.parseDouble(this, txtLuasPu, "Luas PU", false);
        if (luasPu == null) return null;
        Double koorX = Validator.parseDouble(this, txtKoorX, "Koordinat X", false);
        if (koorX == null) return null;
        Double koorY = Validator.parseDouble(this, txtKoorY, "Koordinat Y", false);
        if (koorY == null) return null;

        Integer thnTanam = Validator.parseInt(this, txtTahunTanam, "Tahun Tanam", true);
        if (!txtTahunTanam.getText().trim().isEmpty() && thnTanam == null) return null;
        Integer umurTgk = Validator.parseInt(this, txtUmurTgk, "Umur Tegakan", true);
        if (!txtUmurTgk.getText().trim().isEmpty() && umurTgk == null) return null;
        Double derLereng = Validator.parseDouble(this, txtDerajatLereng, "Derajat Lereng", true);
        if (!txtDerajatLereng.getText().trim().isEmpty() && derLereng == null) return null;
        Double tinKarang = Validator.parseDouble(this, txtTinKarang, "Tinggi Karang", true);
        if (!txtTinKarang.getText().trim().isEmpty() && tinKarang == null) return null;
        Double tinTempat = Validator.parseDouble(this, txtTinggiTempat, "Tinggi Tempat", true);
        if (!txtTinggiTempat.getText().trim().isEmpty() && tinTempat == null) return null;

        return new Object[]{
            new Date(dcTanggal.getDate().getTime()), idPtk, noPu, koorX, koorY, luasPu,
            optText(txtTanamSela), thnTanam, optText(txtJarakTanam), umurTgk,
            optText(txtKeadaanKes), optText(txtKerataanTgk), optText(txtKemurnian),
            optText(txtBentukLap), derLereng, optText(txtArahLereng), optText(txtKemiringanLap),
            optText(txtJnsTanah), tinKarang, optText(txtKeadaan), optText(txtJnsBatu),
            optText(txtJnsHumus), optText(txtPenemuan), optText(txtErosi), tinTempat,
            Session.getIdUser()
        };
    }

    private final String[] KOLOM = {
        "tanggal", "id_ptk", "no_PU", "koor_x", "koor_y", "luas_PU",
        "tanam_sela", "tahun_tanam", "jarak_tanam", "umur_tgk",
        "keadaan_kes", "kerataan_tgk", "kemurnian",
        "bentuk_lap", "derajat_lereng", "arah_lereng", "kemiringan_lap",
        "jns_tanah", "tin_karang", "keadaan", "jns_batu",
        "jns_humus", "penemuan", "erosi", "tinggi_tempat", "id_user"
    };

    private void simpanData() {
        Object[] nilai = kumpulkanNilai();
        if (nilai == null) return;
        if (db.simpanDinamis("data_utama", KOLOM, nilai)) {
            JOptionPane.showMessageDialog(this, "Data Utama Petak Ukur berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data Petak Ukur di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Object[] nilai = kumpulkanNilai();
        if (nilai == null) return;
        if (db.ubahDinamis("data_utama", "id_PU", selectedId, KOLOM, nilai)) {
            JOptionPane.showMessageDialog(this, "Data Utama Petak Ukur berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data Petak Ukur yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus Data Utama ID " + selectedId + "? Data Tegakan (pohon) di dalamnya juga akan terhapus.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("data_utama", "id_PU", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data Utama berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        dcTanggal.setDate(new java.util.Date());
        if (cmbPetak.getItemCount() > 0) cmbPetak.setSelectedIndex(0);
        JTextField[] all = {
            txtNoPu, txtKoorX, txtKoorY, txtLuasPu, txtTanamSela, txtTahunTanam,
            txtJarakTanam, txtUmurTgk, txtKeadaanKes, txtKerataanTgk, txtKemurnian,
            txtBentukLap, txtDerajatLereng, txtArahLereng, txtKemiringanLap,
            txtJnsTanah, txtTinKarang, txtKeadaan, txtJnsBatu, txtJnsHumus,
            txtPenemuan, txtErosi, txtTinggiTempat
        };
        for (JTextField f : all) f.setText("");
        jTable1.clearSelection();
        UIHelper.setCrudMode(this, false, null, jButton1, jButton2, jButton3, jButton4);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("jLabel1");

        jTextField1.setText("jTextField1");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jButton1.setText("jButton1");

        jButton2.setText("jButton2");

        jButton3.setText("jButton3");

        jButton4.setText("jButton4");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new frameDataUtama().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
