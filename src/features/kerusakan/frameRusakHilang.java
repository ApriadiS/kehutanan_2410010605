/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.kerusakan;

import com.toedter.calendar.JDateChooser;
import core.ComboItem;
import core.DbCrud;
import core.Session;
import core.UIHelper;
import core.Validator;
import java.awt.Image;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.sql.Date;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author Apriadi Salim
 */
public class frameRusakHilang extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameRusakHilang.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    private byte[] fotoBytes = null;

    private JComboBox<ComboItem> cmbPetak, cmbPohon;
    private final JDateChooser dcTglInput = new JDateChooser();
    private final JDateChooser dcTglRusak = new JDateChooser();
    private final JButton btnPilihFoto = new JButton("Pilih Foto");
    private final JButton btnLihatFoto = new JButton("Lihat");
    private final JLabel lblInfoFoto = new JLabel("Belum ada foto");

    /**
     * Creates new form frameRusakHilang
     */
    public frameRusakHilang() {
        initComponents();
        loadUI();
        loadDropdowns();
        loadData("");
        resetForm();
        UIHelper.bindAutoRefreshOnFocus(this, this::loadDropdowns);
    }

    @SuppressWarnings("unchecked")
    private void loadUI() {
        UIHelper.styleFrame(this, "Data Kerusakan & Kehilangan Hutan", 1100, 680, false);

        cmbPetak = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox1;
        cmbPohon = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox2;
        cmbPetak.setModel(new DefaultComboBoxModel<>());
        cmbPohon.setModel(new DefaultComboBoxModel<>());

        dcTglInput.setDateFormatString("yyyy-MM-dd");
        dcTglInput.setDate(new java.util.Date());
        dcTglRusak.setDateFormatString("yyyy-MM-dd");
        dcTglRusak.setDate(new java.util.Date());

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        // Panel khusus upload & preview foto BLOB
        UIHelper.styleInfoButton(btnPilihFoto, "Pilih Foto");
        UIHelper.styleSecondaryButton(btnLihatFoto, "Preview");
        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnLihatFoto.addActionListener(e -> lihatFoto());

        JPanel panelFoto = new JPanel(new MigLayout("insets 0, gapx 6", "[][][grow]"));
        panelFoto.setOpaque(false);
        panelFoto.add(btnPilihFoto, "h 28!");
        panelFoto.add(btnLihatFoto, "h 28!");
        panelFoto.add(lblInfoFoto, "growx");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Jenis Kerusakan*", jTextField1),
            UIHelper.field("Lokasi Petak*", cmbPetak),
            UIHelper.field("Tanggal Input*", dcTglInput),
            UIHelper.field("Tanggal Kejadian*", dcTglRusak),
            UIHelper.field("Koordinat X*", jTextField2),
            UIHelper.field("Koordinat Y*", jTextField3),
            UIHelper.field("Pohon Terkait", cmbPohon),
            UIHelper.field("Keterangan", jTextField4),
            UIHelper.field("Foto Bukti", panelFoto)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Log Kerusakan & Kehilangan Hutan",
                "Pencatatan insiden gangguan hutan lengkap dengan koordinat dan bukti foto (LONGBLOB)",
                rows, buttons, jTextField5, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Contoh: Pohon Tumbang / Kebakaran");
        UIHelper.setPlaceholder(jTextField2, "Contoh: -93.096734");
        UIHelper.setPlaceholder(jTextField3, "Contoh: 70.0542324");
        UIHelper.setPlaceholder(jTextField4, "Keterangan tambahan (opsional)");

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> ubahData());
        jButton3.addActionListener(e -> hapusData());
        jButton4.addActionListener(e -> resetForm());

        jTextField5.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadData(jTextField5.getText().trim());
            }
        });

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = UIHelper.getSelectedModelRow(jTable1);
                if (row >= 0) {
                    selectedId = Long.valueOf(jTable1.getModel().getValueAt(row, 0).toString());
                    jTextField1.setText(String.valueOf(jTable1.getModel().getValueAt(row, 1)));
                    dcTglInput.setDate((java.util.Date) jTable1.getModel().getValueAt(row, 2));
                    dcTglRusak.setDate((java.util.Date) jTable1.getModel().getValueAt(row, 3));
                    jTextField2.setText(String.valueOf(jTable1.getModel().getValueAt(row, 5)));
                    jTextField3.setText(String.valueOf(jTable1.getModel().getValueAt(row, 6)));
                    Object ket = jTable1.getModel().getValueAt(row, 7);
                    jTextField4.setText(ket != null && !"-".equals(ket.toString()) ? ket.toString() : "");

                    UIHelper.selectComboById(cmbPetak, jTable1.getModel().getValueAt(row, 9));
                    UIHelper.selectComboById(cmbPohon, jTable1.getModel().getValueAt(row, 10));

                    fotoBytes = db.getBlob("rusak_hilang", "foto", "id_rusak", selectedId);
                    updateStatusFoto();
                    UIHelper.setCrudMode(frameRusakHilang.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
                }
            }
        });
    }

    private void loadDropdowns() {
        db.isiComboBox(cmbPetak,
                "SELECT p.id_ptk, CONCAT('Petak ', p.nomor_ptk, ' (', b.nama_bdh, ' - ', r.nama_rph, ')') "
                + "FROM petak p JOIN rph r ON p.id_rph = r.id_rph JOIN bdh b ON r.id_bdh = b.id_bdh "
                + "ORDER BY b.nama_bdh, r.nama_rph, p.nomor_ptk",
                false, "");
        db.isiComboBox(cmbPohon,
                "SELECT dt.id_tgk, CONCAT('Pohon #', dt.no_pohon, ' - PU #', du.no_PU, ' (', COALESCE(h.jenis_tgk, 'Lainnya'), ')') "
                + "FROM data_tegak dt JOIN data_utama du ON dt.id_PU = du.id_PU "
                + "LEFT JOIN hhk h ON dt.id_hhk = h.id_hhk ORDER BY dt.id_tgk DESC",
                true, "-- Tidak Spesifik --");
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT rh.id_rusak, rh.jns_rusak, rh.tgl_input, rh.tgl_rusak, "
                + "CONCAT('Petak ', p.nomor_ptk, ' - ', r.nama_rph), "
                + "rh.koor_x, rh.koor_y, COALESCE(rh.keterangan, '-'), "
                + "CASE WHEN rh.foto IS NOT NULL THEN 'Ada Foto' ELSE '-' END, "
                + "rh.id_ptk, rh.id_pohon "
                + "FROM rusak_hilang rh "
                + "JOIN petak p ON rh.id_ptk = p.id_ptk "
                + "JOIN rph r ON p.id_rph = r.id_rph "
                + "WHERE rh.jns_rusak LIKE ? OR COALESCE(rh.keterangan, '') LIKE ? OR r.nama_rph LIKE ? "
                + "ORDER BY rh.id_rusak DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID", "Jenis Kerusakan", "Tgl Input", "Tgl Kejadian", "Lokasi Petak", "Koor X", "Koor Y", "Keterangan", "Foto", "id_ptk", "id_pohon"},
                key, key, key);
        sembunyikanKolom(9, 10);
    }

    private void sembunyikanKolom(int... indices) {
        for (int idx : indices) {
            jTable1.getColumnModel().getColumn(idx).setMinWidth(0);
            jTable1.getColumnModel().getColumn(idx).setMaxWidth(0);
            jTable1.getColumnModel().getColumn(idx).setWidth(0);
        }
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = fc.getSelectedFile();
                if (file.length() > 5 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(this, "Ukuran foto maksimal 5 MB!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                fotoBytes = Files.readAllBytes(file.toPath());
                updateStatusFoto();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal membaca foto: " + ex.getMessage());
            }
        }
    }

    private void lihatFoto() {
        if (fotoBytes == null || fotoBytes.length == 0) {
            JOptionPane.showMessageDialog(this, "Belum ada foto bukti untuk data ini.", "Preview Foto", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        ImageIcon raw = new ImageIcon(fotoBytes);
        Image scaled = raw.getImage().getScaledInstance(480, -1, Image.SCALE_SMOOTH);
        JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(scaled)), "Preview Foto Bukti", JOptionPane.PLAIN_MESSAGE);
    }

    private void updateStatusFoto() {
        if (fotoBytes != null && fotoBytes.length > 0) {
            lblInfoFoto.setText("Terlampir (" + (fotoBytes.length / 1024) + " KB)");
        } else {
            lblInfoFoto.setText("Belum ada foto");
        }
    }

    private void simpanData() {
        if (!Validator.wajibIsi(this, jTextField1, "Jenis Kerusakan")) return;
        if (dcTglInput.getDate() == null || dcTglRusak.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal Input dan Tanggal Kejadian wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idPtk = UIHelper.getSelectedComboId(cmbPetak);
        if (idPtk == null) {
            JOptionPane.showMessageDialog(this, "Data Petak belum tersedia!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double koorX = Validator.parseDouble(this, jTextField2, "Koordinat X", false);
        if (koorX == null) return;
        Double koorY = Validator.parseDouble(this, jTextField3, "Koordinat Y", false);
        if (koorY == null) return;

        String ket = jTextField4.getText().trim();
        Long idPohon = UIHelper.getSelectedComboId(cmbPohon);

        if (db.simpanDinamis("rusak_hilang",
                new String[]{"jns_rusak", "tgl_input", "tgl_rusak", "id_ptk", "koor_x", "koor_y", "keterangan", "id_pohon", "foto", "id_user"},
                new Object[]{
                    jTextField1.getText().trim(),
                    new Date(dcTglInput.getDate().getTime()),
                    new Date(dcTglRusak.getDate().getTime()),
                    idPtk, koorX, koorY,
                    ket.isEmpty() ? null : ket,
                    idPohon, fotoBytes, Session.getIdUser()
                })) {
            JOptionPane.showMessageDialog(this, "Data Kerusakan/Kehilangan berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validator.wajibIsi(this, jTextField1, "Jenis Kerusakan")) return;
        if (dcTglInput.getDate() == null || dcTglRusak.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal Input dan Tanggal Kejadian wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idPtk = UIHelper.getSelectedComboId(cmbPetak);
        Double koorX = Validator.parseDouble(this, jTextField2, "Koordinat X", false);
        if (koorX == null) return;
        Double koorY = Validator.parseDouble(this, jTextField3, "Koordinat Y", false);
        if (koorY == null) return;

        String ket = jTextField4.getText().trim();
        Long idPohon = UIHelper.getSelectedComboId(cmbPohon);

        if (db.ubahDinamis("rusak_hilang", "id_rusak", selectedId,
                new String[]{"jns_rusak", "tgl_input", "tgl_rusak", "id_ptk", "koor_x", "koor_y", "keterangan", "id_pohon", "foto", "id_user"},
                new Object[]{
                    jTextField1.getText().trim(),
                    new Date(dcTglInput.getDate().getTime()),
                    new Date(dcTglRusak.getDate().getTime()),
                    idPtk, koorX, koorY,
                    ket.isEmpty() ? null : ket,
                    idPohon, fotoBytes, Session.getIdUser()
                })) {
            JOptionPane.showMessageDialog(this, "Data Kerusakan/Kehilangan berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data kerusakan ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("rusak_hilang", "id_rusak", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data Kerusakan/Kehilangan berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        fotoBytes = null;
        updateStatusFoto();
        dcTglInput.setDate(new java.util.Date());
        dcTglRusak.setDate(new java.util.Date());
        if (cmbPetak.getItemCount() > 0) cmbPetak.setSelectedIndex(0);
        if (cmbPohon.getItemCount() > 0) cmbPohon.setSelectedIndex(0);
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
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
        jLabel2 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("jLabel1");

        jTextField1.setText("jTextField1");

        jLabel2.setText("jLabel2");

        jTextField2.setText("jTextField2");

        jLabel3.setText("jLabel3");

        jTextField3.setText("jTextField3");

        jLabel4.setText("jLabel4");

        jTextField4.setText("jTextField4");

        jLabel5.setText("jLabel5");

        jTextField5.setText("jTextField5");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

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

        jButton1.setText("jButton1");

        jButton2.setText("jButton2");

        jButton3.setText("jButton3");

        jButton4.setText("jButton4");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(42, 42, 42)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton1)
                            .addComponent(jButton2)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton3)
                            .addComponent(jButton4))))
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
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton4)))))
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
        java.awt.EventQueue.invokeLater(() -> new frameRusakHilang().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    // End of variables declaration//GEN-END:variables
}
