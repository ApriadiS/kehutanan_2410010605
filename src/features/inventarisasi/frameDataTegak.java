/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.inventarisasi;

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
public class frameDataTegak extends javax.swing.JFrame {   
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameDataTegak.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    private JComboBox<ComboItem> cmbPu, cmbHhk, cmbHhbk;
    
    /**
     * Creates new form frameDataTegak
     */
    public frameDataTegak() {
        initComponents();
        loadUI();
        loadDropdowns();
        loadData("");
        resetForm();
        UIHelper.bindAutoRefreshOnFocus(this, this::loadDropdowns);
    }

    @SuppressWarnings("unchecked")
    private void loadUI() {
        UIHelper.styleFrame(this, "Data Tegakan (Pohon)", 1040, 640, false);

        cmbPu = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox1;
        cmbHhk = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox2;
        cmbHhbk = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox3;
        cmbPu.setModel(new DefaultComboBoxModel<>());
        cmbHhk.setModel(new DefaultComboBoxModel<>());
        cmbHhbk.setModel(new DefaultComboBoxModel<>());

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Petak Ukur (PU)", cmbPu),
            UIHelper.field("Nomor Pohon", jTextField1),
            UIHelper.field("Jenis Pohon Kecil", jTextField2),
            UIHelper.field("Keliling (cm)", jTextField3),
            UIHelper.field("Tinggi (m)", jTextField4),
            UIHelper.field("Jenis Kayu (HHK)", cmbHhk),
            UIHelper.field("Bukan Kayu (HHBK)", cmbHhbk)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Inventarisasi Data Tegakan (Pohon)",
                "Pencatatan keliling dan tinggi pohon per Petak Ukur (otomatis menghitung estimasi volume di Dashboard)",
                rows, buttons, jTextField5, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Contoh: 1");
        UIHelper.setPlaceholder(jTextField2, "Contoh: Jati Muda (opsional)");
        UIHelper.setPlaceholder(jTextField3, "Contoh: 75.00");
        UIHelper.setPlaceholder(jTextField4, "Contoh: 18.50");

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
                    jTextField1.setText(String.valueOf(jTable1.getModel().getValueAt(row, 2)));
                    Object pk = jTable1.getModel().getValueAt(row, 3);
                    jTextField2.setText(pk != null && !"-".equals(pk.toString()) ? pk.toString() : "");
                    jTextField3.setText(String.valueOf(jTable1.getModel().getValueAt(row, 6)));
                    jTextField4.setText(String.valueOf(jTable1.getModel().getValueAt(row, 7)));
                    UIHelper.selectComboById(cmbPu, jTable1.getModel().getValueAt(row, 8));
                    UIHelper.selectComboById(cmbHhk, jTable1.getModel().getValueAt(row, 9));
                    UIHelper.selectComboById(cmbHhbk, jTable1.getModel().getValueAt(row, 10));
                    UIHelper.setCrudMode(frameDataTegak.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
                }
            }
        });
    }

    private void loadDropdowns() {
        db.isiComboBox(cmbPu,
                "SELECT du.id_PU, CONCAT('PU #', du.no_PU, ' - Petak ', p.nomor_ptk, ' (', r.nama_rph, ')') "
                + "FROM data_utama du JOIN petak p ON du.id_ptk = p.id_ptk JOIN rph r ON p.id_rph = r.id_rph "
                + "ORDER BY du.id_PU DESC",
                false, "");
        db.isiComboBox(cmbHhk, "SELECT id_hhk, jenis_tgk FROM hhk ORDER BY jenis_tgk ASC", true, "-- Tidak Ada --");
        db.isiComboBox(cmbHhbk, "SELECT id_hhbk, jenis_tgk FROM hhbk ORDER BY jenis_tgk ASC", true, "-- Tidak Ada --");
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT dt.id_tgk, CONCAT('PU #', du.no_PU, ' (Petak ', p.nomor_ptk, ')'), "
                + "dt.no_pohon, COALESCE(dt.j_pohon_kcl, '-'), "
                + "COALESCE(h.jenis_tgk, '-'), COALESCE(hb.jenis_tgk, '-'), "
                + "dt.keliling, dt.tinggi, dt.id_PU, dt.id_hhk, dt.id_hhbk "
                + "FROM data_tegak dt "
                + "JOIN data_utama du ON dt.id_PU = du.id_PU "
                + "JOIN petak p ON du.id_ptk = p.id_ptk "
                + "LEFT JOIN hhk h ON dt.id_hhk = h.id_hhk "
                + "LEFT JOIN hhbk hb ON dt.id_hhbk = hb.id_hhbk "
                + "WHERE CAST(dt.no_pohon AS CHAR) LIKE ? OR COALESCE(dt.j_pohon_kcl, '') LIKE ? "
                + "OR COALESCE(h.jenis_tgk, '') LIKE ? OR CAST(du.no_PU AS CHAR) LIKE ? "
                + "ORDER BY dt.id_tgk DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID", "Petak Ukur", "No. Pohon", "Pohon Kecil", "Kayu (HHK)", "HHBK", "Keliling (cm)", "Tinggi (m)", "id_PU", "id_hhk", "id_hhbk"},
                key, key, key, key);
        sembunyikanKolom(8, 9, 10);
    }

    private void sembunyikanKolom(int... indices) {
        for (int idx : indices) {
            jTable1.getColumnModel().getColumn(idx).setMinWidth(0);
            jTable1.getColumnModel().getColumn(idx).setMaxWidth(0);
            jTable1.getColumnModel().getColumn(idx).setWidth(0);
        }
    }

    private void simpanData() {
        Long idPu = UIHelper.getSelectedComboId(cmbPu);
        if (idPu == null) {
            JOptionPane.showMessageDialog(this, "Data Petak Ukur belum tersedia!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer noPohon = Validator.parseInt(this, jTextField1, "Nomor Pohon", false);
        if (noPohon == null) return;
        Double keliling = Validator.parseDouble(this, jTextField3, "Keliling (cm)", false);
        if (keliling == null) return;
        Double tinggi = Validator.parseDouble(this, jTextField4, "Tinggi (m)", false);
        if (tinggi == null) return;

        String pKecil = jTextField2.getText().trim();
        Long idHhk = UIHelper.getSelectedComboId(cmbHhk);
        Long idHhbk = UIHelper.getSelectedComboId(cmbHhbk);

        if (db.simpanDinamis("data_tegak",
                new String[]{"id_PU", "no_pohon", "j_pohon_kcl", "id_hhk", "id_hhbk", "keliling", "tinggi", "id_user"},
                new Object[]{idPu, noPohon, pKecil.isEmpty() ? null : pKecil, idHhk, idHhbk, keliling, tinggi, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data Tegakan berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data Tegakan di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idPu = UIHelper.getSelectedComboId(cmbPu);
        Integer noPohon = Validator.parseInt(this, jTextField1, "Nomor Pohon", false);
        if (noPohon == null) return;
        Double keliling = Validator.parseDouble(this, jTextField3, "Keliling (cm)", false);
        if (keliling == null) return;
        Double tinggi = Validator.parseDouble(this, jTextField4, "Tinggi (m)", false);
        if (tinggi == null) return;

        String pKecil = jTextField2.getText().trim();
        Long idHhk = UIHelper.getSelectedComboId(cmbHhk);
        Long idHhbk = UIHelper.getSelectedComboId(cmbHhbk);

        if (db.ubahDinamis("data_tegak", "id_tgk", selectedId,
                new String[]{"id_PU", "no_pohon", "j_pohon_kcl", "id_hhk", "id_hhbk", "keliling", "tinggi", "id_user"},
                new Object[]{idPu, noPohon, pKecil.isEmpty() ? null : pKecil, idHhk, idHhbk, keliling, tinggi, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data Tegakan berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data Tegakan yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data Tegakan ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("data_tegak", "id_tgk", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data Tegakan berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        if (cmbPu.getItemCount() > 0) cmbPu.setSelectedIndex(0);
        if (cmbHhk.getItemCount() > 0) cmbHhk.setSelectedIndex(0);
        if (cmbHhbk.getItemCount() > 0) cmbHhbk.setSelectedIndex(0);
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

        jLabel3.setText("jLabel3");

        jTextField3.setText("jTextField3");

        jLabel4.setText("jLabel4");

        jTextField4.setText("jTextField4");

        jLabel5.setText("jLabel5");

        jTextField5.setText("jTextField5");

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
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(9, 9, 9)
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
                        .addGap(0, 2, Short.MAX_VALUE))
                    .addComponent(jScrollPane1))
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
        java.awt.EventQueue.invokeLater(() -> new frameDataTegak().setVisible(true));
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
