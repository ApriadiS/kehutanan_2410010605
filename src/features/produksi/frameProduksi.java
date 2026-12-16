/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.produksi;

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
public class frameProduksi extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameProduksi.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    private JComboBox<ComboItem> cmbPetak, cmbHhk, cmbHhbk;
    
    /**
     * Creates new form frameProduksi
     */
    public frameProduksi() {
        initComponents();
        loadUI();
        loadDropdowns();
        loadData("");
        resetForm();
        UIHelper.bindAutoRefreshOnFocus(this, this::loadDropdowns);
    }

    @SuppressWarnings("unchecked")
    private void loadUI() {
        UIHelper.styleFrame(this, "Data Produksi Hasil Hutan", 1000, 620, false);

        cmbPetak = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox1;
        cmbHhk = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox2;
        cmbHhbk = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox3;
        cmbPetak.setModel(new DefaultComboBoxModel<>());
        cmbHhk.setModel(new DefaultComboBoxModel<>());
        cmbHhbk.setModel(new DefaultComboBoxModel<>());

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Petak Hutan", cmbPetak),
            UIHelper.field("Berat / Volume", jTextField1),
            UIHelper.field("Komoditas Kayu (HHK)", cmbHhk),
            UIHelper.field("Bukan Kayu (HHBK)", cmbHhbk)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Operasional Produksi Hasil Hutan",
                "Pencatatan hasil produksi kayu (HHK) dan bukan kayu (HHBK) per petak",
                rows, buttons, jTextField2, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Contoh: 20 m3 atau 2 ton");

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> ubahData());
        jButton3.addActionListener(e -> hapusData());
        jButton4.addActionListener(e -> resetForm());

        jTextField2.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadData(jTextField2.getText().trim());
            }
        });

        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = UIHelper.getSelectedModelRow(jTable1);
                if (row >= 0) {
                    selectedId = Long.valueOf(jTable1.getModel().getValueAt(row, 0).toString());
                    jTextField1.setText(String.valueOf(jTable1.getModel().getValueAt(row, 4)));
                    UIHelper.selectComboById(cmbPetak, jTable1.getModel().getValueAt(row, 5));
                    UIHelper.selectComboById(cmbHhk, jTable1.getModel().getValueAt(row, 6));
                    UIHelper.selectComboById(cmbHhbk, jTable1.getModel().getValueAt(row, 7));
                    UIHelper.setCrudMode(frameProduksi.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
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
        db.isiComboBox(cmbHhk, "SELECT id_hhk, jenis_tgk FROM hhk ORDER BY jenis_tgk ASC", true, "-- Tidak Ada --");
        db.isiComboBox(cmbHhbk, "SELECT id_hhbk, jenis_tgk FROM hhbk ORDER BY jenis_tgk ASC", true, "-- Tidak Ada --");
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT pr.id_prod, CONCAT('Petak ', p.nomor_ptk, ' - ', r.nama_rph, ' (', b.nama_bdh, ')'), "
                + "COALESCE(h.jenis_tgk, '-'), COALESCE(hb.jenis_tgk, '-'), pr.berat_volume, "
                + "pr.id_ptk, pr.id_hhk, pr.id_hhbk "
                + "FROM produksi pr "
                + "JOIN petak p ON pr.id_ptk = p.id_ptk "
                + "JOIN rph r ON p.id_rph = r.id_rph "
                + "JOIN bdh b ON r.id_bdh = b.id_bdh "
                + "LEFT JOIN hhk h ON pr.id_hhk = h.id_hhk "
                + "LEFT JOIN hhbk hb ON pr.id_hhbk = hb.id_hhbk "
                + "WHERE pr.berat_volume LIKE ? OR COALESCE(h.jenis_tgk, '') LIKE ? "
                + "OR COALESCE(hb.jenis_tgk, '') LIKE ? OR r.nama_rph LIKE ? "
                + "ORDER BY pr.id_prod DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID", "Lokasi Petak", "Kayu (HHK)", "Bukan Kayu (HHBK)", "Berat / Volume", "id_ptk", "id_hhk", "id_hhbk"},
                key, key, key, key);
        sembunyikanKolom(5, 6, 7);
    }

    private void sembunyikanKolom(int... indices) {
        for (int idx : indices) {
            jTable1.getColumnModel().getColumn(idx).setMinWidth(0);
            jTable1.getColumnModel().getColumn(idx).setMaxWidth(0);
            jTable1.getColumnModel().getColumn(idx).setWidth(0);
        }
    }

    private void simpanData() {
        Long idPtk = UIHelper.getSelectedComboId(cmbPetak);
        if (idPtk == null) {
            JOptionPane.showMessageDialog(this, "Data Petak belum tersedia!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idHhk = UIHelper.getSelectedComboId(cmbHhk);
        Long idHhbk = UIHelper.getSelectedComboId(cmbHhbk);
        if (idHhk == null && idHhbk == null) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu komoditas (HHK atau HHBK)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validator.wajibIsi(this, jTextField1, "Berat / Volume")) return;

        if (db.simpanDinamis("produksi",
                new String[]{"id_hhk", "id_hhbk", "id_ptk", "berat_volume", "id_user"},
                new Object[]{idHhk, idHhbk, idPtk, jTextField1.getText().trim(), Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data produksi berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data produksi di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idPtk = UIHelper.getSelectedComboId(cmbPetak);
        Long idHhk = UIHelper.getSelectedComboId(cmbHhk);
        Long idHhbk = UIHelper.getSelectedComboId(cmbHhbk);
        if (idHhk == null && idHhbk == null) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu komoditas (HHK atau HHBK)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validator.wajibIsi(this, jTextField1, "Berat / Volume")) return;

        if (db.ubahDinamis("produksi", "id_prod", selectedId,
                new String[]{"id_hhk", "id_hhbk", "id_ptk", "berat_volume", "id_user"},
                new Object[]{idHhk, idHhbk, idPtk, jTextField1.getText().trim(), Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data produksi berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data produksi yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data produksi ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("produksi", "id_prod", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data produksi berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        if (cmbPetak.getItemCount() > 0) cmbPetak.setSelectedIndex(0);
        if (cmbHhk.getItemCount() > 0) cmbHhk.setSelectedIndex(0);
        if (cmbHhbk.getItemCount() > 0) cmbHhbk.setSelectedIndex(0);
        jTextField1.setText("");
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("jLabel1");

        jTextField1.setText("jTextField1");

        jLabel2.setText("jLabel2");

        jTextField2.setText("jTextField2");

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
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton4))))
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
        java.awt.EventQueue.invokeLater(() -> new frameProduksi().setVisible(true));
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
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
