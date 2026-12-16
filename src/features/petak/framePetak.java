/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.petak;

import core.ComboItem;
import core.DbCrud;
import core.Session;
import core.UIHelper;
import core.Validator;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

/**
 *
 * @author Apriadi Salim
 */
public class framePetak extends javax.swing.JFrame { 
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(framePetak.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    private JComboBox<ComboItem> cmbRph, cmbHhk, cmbHhbk;
        
    /**
     * Creates new form framePetak
     */
    public framePetak() {
        initComponents();
        loadUI();
        loadDropdowns();
        loadData("");
        resetForm();
        UIHelper.bindAutoRefreshOnFocus(this, this::loadDropdowns);
    }

    @SuppressWarnings("unchecked")
    private void loadUI() {
        UIHelper.styleFrame(this, "Data Petak Hutan", 1040, 650, false);

        cmbRph = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox1;
        cmbHhk = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox2;
        cmbHhbk = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox3;
        cmbRph.setModel(new DefaultComboBoxModel<>());
        cmbHhk.setModel(new DefaultComboBoxModel<>());
        cmbHhbk.setModel(new DefaultComboBoxModel<>());

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Wilayah RPH", cmbRph),
            UIHelper.field("Nomor Petak", jTextField1),
            UIHelper.field("Luas Petak (Ha)", jTextField2),
            UIHelper.field("Potensi Utama", jTextField3),
            UIHelper.field("Potensi Kayu (HHK)", cmbHhk),
            UIHelper.field("Bukan Kayu (HHBK)", cmbHhbk)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Master Data Petak Hutan",
                "Pengelolaan unit petak hutan beserta relasi RPH, HHK, dan HHBK",
                rows, buttons, jTextField4, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Angka, contoh: 8");
        UIHelper.setPlaceholder(jTextField2, "Contoh: 35.00");
        UIHelper.setPlaceholder(jTextField3, "Contoh: Kayu Jati / Wisata Alam");

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> ubahData());
        jButton3.addActionListener(e -> hapusData());
        jButton4.addActionListener(e -> resetForm());

        jTextField4.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadData(jTextField4.getText().trim());
            }
        });

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = UIHelper.getSelectedModelRow(jTable1);
                if (row >= 0) {
                    selectedId = Long.valueOf(jTable1.getModel().getValueAt(row, 0).toString());
                    jTextField1.setText(String.valueOf(jTable1.getModel().getValueAt(row, 1)));
                    jTextField2.setText(String.valueOf(jTable1.getModel().getValueAt(row, 2)));
                    Object pot = jTable1.getModel().getValueAt(row, 3);
                    jTextField3.setText(pot != null && !"-".equals(pot.toString()) ? pot.toString() : "");
                    UIHelper.selectComboById(cmbRph, jTable1.getModel().getValueAt(row, 7));
                    UIHelper.selectComboById(cmbHhk, jTable1.getModel().getValueAt(row, 8));
                    UIHelper.selectComboById(cmbHhbk, jTable1.getModel().getValueAt(row, 9));
                    UIHelper.setCrudMode(framePetak.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
                }
            }
        });
    }

    private void loadDropdowns() {
        db.isiComboBox(cmbRph,
                "SELECT r.id_rph, CONCAT(b.nama_bdh, ' - ', r.nama_rph) "
                + "FROM rph r JOIN bdh b ON r.id_bdh = b.id_bdh ORDER BY b.nama_bdh, r.nama_rph",
                false, "");
        db.isiComboBox(cmbHhk, "SELECT id_hhk, jenis_tgk FROM hhk ORDER BY jenis_tgk ASC", true, "-- Tidak Ada --");
        db.isiComboBox(cmbHhbk, "SELECT id_hhbk, jenis_tgk FROM hhbk ORDER BY jenis_tgk ASC", true, "-- Tidak Ada --");
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT p.id_ptk, p.nomor_ptk, p.luas_ptk, COALESCE(p.potensi_ptk, '-'), "
                + "CONCAT(b.nama_bdh, ' - ', r.nama_rph), "
                + "COALESCE(h.jenis_tgk, '-'), COALESCE(hb.jenis_tgk, '-'), "
                + "p.id_rph, p.id_hhk, p.id_hhbk "
                + "FROM petak p "
                + "JOIN rph r ON p.id_rph = r.id_rph "
                + "JOIN bdh b ON r.id_bdh = b.id_bdh "
                + "LEFT JOIN hhk h ON p.id_hhk = h.id_hhk "
                + "LEFT JOIN hhbk hb ON p.id_hhbk = hb.id_hhbk "
                + "WHERE CAST(p.nomor_ptk AS CHAR) LIKE ? OR COALESCE(p.potensi_ptk, '') LIKE ? "
                + "OR r.nama_rph LIKE ? OR b.nama_bdh LIKE ? "
                + "ORDER BY p.id_ptk DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID", "No. Petak", "Luas (Ha)", "Potensi", "BDH - RPH", "Kayu (HHK)", "Bukan Kayu (HHBK)", "id_rph", "id_hhk", "id_hhbk"},
                key, key, key, key);
        sembunyikanKolom(7, 8, 9);
    }

    private void sembunyikanKolom(int... indices) {
        for (int idx : indices) {
            jTable1.getColumnModel().getColumn(idx).setMinWidth(0);
            jTable1.getColumnModel().getColumn(idx).setMaxWidth(0);
            jTable1.getColumnModel().getColumn(idx).setWidth(0);
        }
    }

    private void simpanData() {
        Long idRph = UIHelper.getSelectedComboId(cmbRph);
        if (idRph == null) {
            JOptionPane.showMessageDialog(this, "Data RPH belum tersedia! Isi Master RPH terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer noPtk = Validator.parseInt(this, jTextField1, "Nomor Petak", false);
        if (noPtk == null) return;
        Double luas = Validator.parseDouble(this, jTextField2, "Luas Petak", false);
        if (luas == null) return;

        String potensi = jTextField3.getText().trim();
        Long idHhk = UIHelper.getSelectedComboId(cmbHhk);
        Long idHhbk = UIHelper.getSelectedComboId(cmbHhbk);

        if (db.simpanDinamis("petak",
                new String[]{"nomor_ptk", "luas_ptk", "potensi_ptk", "id_rph", "id_hhk", "id_hhbk", "id_user"},
                new Object[]{noPtk, luas, potensi.isEmpty() ? null : potensi, idRph, idHhk, idHhbk, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data Petak berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data Petak di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idRph = UIHelper.getSelectedComboId(cmbRph);
        Integer noPtk = Validator.parseInt(this, jTextField1, "Nomor Petak", false);
        if (noPtk == null) return;
        Double luas = Validator.parseDouble(this, jTextField2, "Luas Petak", false);
        if (luas == null) return;

        String potensi = jTextField3.getText().trim();
        Long idHhk = UIHelper.getSelectedComboId(cmbHhk);
        Long idHhbk = UIHelper.getSelectedComboId(cmbHhbk);

        if (db.ubahDinamis("petak", "id_ptk", selectedId,
                new String[]{"nomor_ptk", "luas_ptk", "potensi_ptk", "id_rph", "id_hhk", "id_hhbk", "id_user"},
                new Object[]{noPtk, luas, potensi.isEmpty() ? null : potensi, idRph, idHhk, idHhbk, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data Petak berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data Petak yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus Petak ID " + selectedId + "? Data Inventarisasi/Produksi terkait juga akan terhapus.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("petak", "id_ptk", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data Petak berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        if (cmbRph.getItemCount() > 0) cmbRph.setSelectedIndex(0);
        if (cmbHhk.getItemCount() > 0) cmbHhk.setSelectedIndex(0);
        if (cmbHhbk.getItemCount() > 0) cmbHhbk.setSelectedIndex(0);
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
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

        jTextField3 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        jTextField3.setText("jTextField3");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("jLabel1");

        jTextField1.setText("jTextField1");

        jLabel2.setText("jLabel2");

        jTextField2.setText("jTextField2");

        jLabel3.setText("jLabel3");

        jTextField4.setText("jTextField4");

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

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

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
                    .addComponent(jLabel1)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addGap(0, 27, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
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
        java.awt.EventQueue.invokeLater(() -> new framePetak().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    // End of variables declaration//GEN-END:variables
}
