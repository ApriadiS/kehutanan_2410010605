/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.rph;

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
public class frameRph extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameRph.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    private JComboBox<ComboItem> cmbBdh;
    
    /**
     * Creates new form frameRph
     */
    public frameRph() {
        initComponents();
        loadUI();
        loadDropdown();
        loadData("");
        resetForm();
        UIHelper.bindAutoRefreshOnFocus(this, this::loadDropdown);
    }

    @SuppressWarnings("unchecked")
    private void loadUI() {
        UIHelper.styleFrame(this, "Data RPH (Resort Pemangkuan Hutan)", 960, 620, false);

        cmbBdh = (JComboBox<ComboItem>) (JComboBox<?>) jComboBox1;
        cmbBdh.setModel(new DefaultComboBoxModel<>());

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Wilayah BDH", cmbBdh),
            UIHelper.field("Nama RPH", jTextField1),
            UIHelper.field("Kepala RPH", jTextField2),
            UIHelper.field("Luas RPH (Ha)", jTextField3)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Master Data RPH",
                "Pengelolaan Resort Pemangkuan Hutan berdasarkan wilayah BDH",
                rows, buttons, jTextField4, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Contoh: Ngaglik");
        UIHelper.setPlaceholder(jTextField2, "Nama Kepala RPH");
        UIHelper.setPlaceholder(jTextField3, "Contoh: 120.50");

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
                    jTextField3.setText(String.valueOf(jTable1.getModel().getValueAt(row, 3)));
                    UIHelper.selectComboById(cmbBdh, jTable1.getModel().getValueAt(row, 5));
                    UIHelper.setCrudMode(frameRph.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
                }
            }
        });
    }

    private void loadDropdown() {
        db.isiComboBox(cmbBdh, "SELECT id_bdh, nama_bdh FROM bdh ORDER BY nama_bdh ASC", false, "");
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT r.id_rph, r.nama_rph, r.kepala_rph, r.luas_rph, b.nama_bdh, r.id_bdh "
                + "FROM rph r JOIN bdh b ON r.id_bdh = b.id_bdh "
                + "WHERE r.nama_rph LIKE ? OR r.kepala_rph LIKE ? OR b.nama_bdh LIKE ? "
                + "ORDER BY r.id_rph DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID RPH", "Nama RPH", "Kepala RPH", "Luas (Ha)", "BDH", "ID BDH"},
                key, key, key);
        sembunyikanKolom(5);
    }

    private void sembunyikanKolom(int... indices) {
        for (int idx : indices) {
            jTable1.getColumnModel().getColumn(idx).setMinWidth(0);
            jTable1.getColumnModel().getColumn(idx).setMaxWidth(0);
            jTable1.getColumnModel().getColumn(idx).setWidth(0);
        }
    }

    private void simpanData() {
        Long idBdh = UIHelper.getSelectedComboId(cmbBdh);
        if (idBdh == null) {
            JOptionPane.showMessageDialog(this, "Data BDH belum tersedia! Isi Master BDH terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validator.wajibIsi(this, jTextField1, "Nama RPH")) return;
        if (!Validator.wajibIsi(this, jTextField2, "Kepala RPH")) return;
        Double luas = Validator.parseDouble(this, jTextField3, "Luas RPH", false);
        if (luas == null) return;

        if (db.simpanDinamis("rph",
                new String[]{"nama_rph", "kepala_rph", "luas_rph", "id_bdh", "id_user"},
                new Object[]{jTextField1.getText().trim(), jTextField2.getText().trim(), luas, idBdh, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data RPH berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data RPH di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Long idBdh = UIHelper.getSelectedComboId(cmbBdh);
        if (!Validator.wajibIsi(this, jTextField1, "Nama RPH")) return;
        if (!Validator.wajibIsi(this, jTextField2, "Kepala RPH")) return;
        Double luas = Validator.parseDouble(this, jTextField3, "Luas RPH", false);
        if (luas == null) return;

        if (db.ubahDinamis("rph", "id_rph", selectedId,
                new String[]{"nama_rph", "kepala_rph", "luas_rph", "id_bdh", "id_user"},
                new Object[]{jTextField1.getText().trim(), jTextField2.getText().trim(), luas, idBdh, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data RPH berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data RPH yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus RPH ID " + selectedId + "? Data Petak terkait juga akan terhapus.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("rph", "id_rph", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data RPH berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        if (cmbBdh.getItemCount() > 0) cmbBdh.setSelectedIndex(0);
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

        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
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

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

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
                    .addComponent(jLabel1)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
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
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton4)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(72, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(78, Short.MAX_VALUE))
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
        java.awt.EventQueue.invokeLater(() -> new frameRph().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    // End of variables declaration//GEN-END:variables
}
