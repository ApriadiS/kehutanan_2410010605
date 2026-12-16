/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

package features.bdh;

import core.Config;
import core.DbCrud;
import core.Session;
import core.UIHelper;
import core.Validator;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JOptionPane;

/**
 *
 * @author Apriadi Salim
 */
public class frameBdh extends javax.swing.JFrame {    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameBdh.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    
    /**
     * Creates new form frameBdh
     */
    public frameBdh() {
        initComponents();
        loadUI();
        loadData("");
        resetForm();
    }

    private void loadUI() {
        UIHelper.styleFrame(this, "Data BDH (Bagian Daerah Hutan)", 960, 620, false);

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");
        UIHelper.styleInfoButton(jButton5, "Simpan (Statement Manual)");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("ID BDH (Opsional)", jTextField1),
            UIHelper.field("Nama BDH", jTextField2),
            UIHelper.field("Kepala BDH", jTextField3),
            UIHelper.field("Luas BDH (Ha)", jTextField4)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4, jButton5};
        UIHelper.buildCrudLayout(
                this,
                "Master Data BDH",
                "Pengelolaan Bagian Daerah Hutan (dilengkapi demo Statement Manual)",
                rows, buttons, jTextField5, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Kosongkan = Auto ID");
        UIHelper.setPlaceholder(jTextField2, "Contoh: Bantul");
        UIHelper.setPlaceholder(jTextField3, "Nama Kepala BDH");
        UIHelper.setPlaceholder(jTextField4, "Contoh: 456.85");

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> ubahData());
        jButton3.addActionListener(e -> hapusData());
        jButton4.addActionListener(e -> resetForm());
        jButton5.addActionListener(e -> simpanStatementManual());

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
                    jTextField1.setText(String.valueOf(selectedId));
                    jTextField1.setEnabled(false);
                    jTextField2.setText(String.valueOf(jTable1.getModel().getValueAt(row, 1)));
                    jTextField3.setText(String.valueOf(jTable1.getModel().getValueAt(row, 2)));
                    jTextField4.setText(String.valueOf(jTable1.getModel().getValueAt(row, 3)));
                    UIHelper.setCrudMode(frameBdh.this, true, selectedId, jButton1, jButton2, jButton3, jButton4, jButton5);
                }
            }
        });
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT id_bdh, nama_bdh, kepala_bdh, luas_bdh FROM bdh "
                + "WHERE nama_bdh LIKE ? OR kepala_bdh LIKE ? ORDER BY id_bdh DESC";
        db.tampilTabel(jTable1, sql, new String[]{"ID BDH", "Nama BDH", "Kepala BDH", "Luas (Ha)"}, key, key);
    }

    private void simpanData() {
        if (!Validator.wajibIsi(this, jTextField2, "Nama BDH")) return;
        if (!Validator.wajibIsi(this, jTextField3, "Kepala BDH")) return;
        Double luas = Validator.parseDouble(this, jTextField4, "Luas BDH", false);
        if (luas == null) return;

        Long idManual = Validator.parseLong(this, jTextField1, "ID BDH", true);
        if (!jTextField1.getText().trim().isEmpty() && idManual == null) return;

        boolean sukses;
        if (idManual != null) {
            if (db.duplicateKey("bdh", "id_bdh", idManual)) {
                JOptionPane.showMessageDialog(this, "ID BDH " + idManual + " sudah terdaftar!", "Duplicate Key", JOptionPane.WARNING_MESSAGE);
                return;
            }
            sukses = db.simpanDinamis("bdh",
                    new String[]{"id_bdh", "nama_bdh", "kepala_bdh", "luas_bdh", "id_user"},
                    new Object[]{idManual, jTextField2.getText().trim(), jTextField3.getText().trim(), luas, Session.getIdUser()});
        } else {
            sukses = db.simpanDinamis("bdh",
                    new String[]{"nama_bdh", "kepala_bdh", "luas_bdh", "id_user"},
                    new Object[]{jTextField2.getText().trim(), jTextField3.getText().trim(), luas, Session.getIdUser()});
        }

        if (sukses) {
            JOptionPane.showMessageDialog(this, "Data BDH berhasil disimpan (PreparedStatement DbCrud).");
            resetForm();
            loadData("");
        }
    }

    // Demo Perbandingan Statement Manual (Materi Pertemuan 5-6)
    private void simpanStatementManual() {
        if (!Validator.wajibIsi(this, jTextField2, "Nama BDH")) return;
        if (!Validator.wajibIsi(this, jTextField3, "Kepala BDH")) return;
        Double luas = Validator.parseDouble(this, jTextField4, "Luas BDH", false);
        if (luas == null) return;

        Long idManual = Validator.parseLong(this, jTextField1, "ID BDH", true);
        if (!jTextField1.getText().trim().isEmpty() && idManual == null) return;
        if (idManual != null && db.duplicateKey("bdh", "id_bdh", idManual)) {
            JOptionPane.showMessageDialog(this, "ID BDH " + idManual + " sudah terdaftar!", "Duplicate Key", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Driver driver = new com.mysql.jdbc.Driver();
            DriverManager.registerDriver(driver);
            try (Connection kon = DriverManager.getConnection(Config.getJdbcUrl(), Config.getUser(), Config.getPass());
                 Statement stmt = kon.createStatement()) {
                String nama = jTextField2.getText().trim().replace("'", "''");
                String kepala = jTextField3.getText().trim().replace("'", "''");
                String userVal = Session.getIdUser() == null ? "NULL" : String.valueOf(Session.getIdUser());
                String sql = (idManual != null)
                        ? "INSERT INTO bdh (id_bdh, nama_bdh, kepala_bdh, luas_bdh, id_user) VALUES ("
                          + idManual + ", '" + nama + "', '" + kepala + "', " + luas + ", " + userVal + ")"
                        : "INSERT INTO bdh (nama_bdh, kepala_bdh, luas_bdh, id_user) VALUES ('"
                          + nama + "', '" + kepala + "', " + luas + ", " + userVal + ")";
                stmt.executeUpdate(sql);
                JOptionPane.showMessageDialog(this, "Data BDH berhasil disimpan (Statement Manual).");
                resetForm();
                loadData("");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error Statement Manual:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data BDH di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Validator.wajibIsi(this, jTextField2, "Nama BDH")) return;
        if (!Validator.wajibIsi(this, jTextField3, "Kepala BDH")) return;
        Double luas = Validator.parseDouble(this, jTextField4, "Luas BDH", false);
        if (luas == null) return;

        if (db.ubahDinamis("bdh", "id_bdh", selectedId,
                new String[]{"nama_bdh", "kepala_bdh", "luas_bdh", "id_user"},
                new Object[]{jTextField2.getText().trim(), jTextField3.getText().trim(), luas, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data BDH berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data BDH yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus BDH ID " + selectedId + "? Data RPH/Petak terkait juga akan terhapus (CASCADE).",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("bdh", "id_bdh", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data BDH berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        jTextField1.setEnabled(true);
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTable1.clearSelection();
        UIHelper.setCrudMode(this, false, null, jButton1, jButton2, jButton3, jButton4, jButton5);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jTextField1.setText("jTextField1");

        jTextField2.setText("jTextField2");

        jTextField3.setText("jTextField3");

        jTextField4.setText("jTextField4");

        jTextField5.setText("jTextField5");

        jLabel1.setText("jLabel1");

        jLabel2.setText("jLabel2");

        jLabel3.setText("jLabel3");

        jLabel4.setText("jLabel4");

        jLabel5.setText("jLabel5");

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

        jButton5.setText("jButton5");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4)
                    .addComponent(jButton5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addGap(2, 2, 2)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addGap(4, 4, 4)
                        .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5)
                        .addGap(0, 41, Short.MAX_VALUE)))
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
        java.awt.EventQueue.invokeLater(() -> new frameBdh().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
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
