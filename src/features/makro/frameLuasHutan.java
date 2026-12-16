/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.makro;

import core.DbCrud;
import core.Session;
import core.UIHelper;
import core.Validator;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JOptionPane;

/**
 *
 * @author Apriadi Salim
 */
public class frameLuasHutan extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameLuasHutan.class.getName());
    private final DbCrud db = new DbCrud();
    private Long selectedId = null;
    
    /**
     * Creates new form frameLuasHutan
     */
    public frameLuasHutan() {
        initComponents();
        loadUI();
        loadData("");
        resetForm();
    }

    private void loadUI() {
        UIHelper.styleFrame(this, "Data Luas Hutan", 860, 560, false);

        UIHelper.stylePrimaryButton(jButton1, "Simpan");
        UIHelper.styleWarningButton(jButton2, "Ubah");
        UIHelper.styleDangerButton(jButton3, "Hapus");
        UIHelper.styleSecondaryButton(jButton4, "Reset");

        UIHelper.FieldRow[] rows = {
            UIHelper.field("Luas Hutan Lindung (Ha)", jTextField1),
            UIHelper.field("Luas Hutan Produksi (Ha)", jTextField2)
        };

        JButton[] buttons = {jButton1, jButton2, jButton3, jButton4};
        UIHelper.buildCrudLayout(
                this,
                "Data Makro Luas Hutan",
                "Rekapitulasi luas kawasan hutan lindung dan hutan produksi (otomatis tampil di strip Dashboard)",
                rows, buttons, jTextField3, jTable1, 2
        );

        UIHelper.setPlaceholder(jTextField1, "Contoh: 1250.50");
        UIHelper.setPlaceholder(jTextField2, "Contoh: 1340.75");

        jButton1.addActionListener(e -> simpanData());
        jButton2.addActionListener(e -> ubahData());
        jButton3.addActionListener(e -> hapusData());
        jButton4.addActionListener(e -> resetForm());

        jTextField3.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadData(jTextField3.getText().trim());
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
                    UIHelper.setCrudMode(frameLuasHutan.this, true, selectedId, jButton1, jButton2, jButton3, jButton4);
                }
            }
        });
    }

    private void loadData(String keyword) {
        String key = "%" + keyword + "%";
        String sql = "SELECT id_luas, luas_lindung, luas_produksi, ROUND(luas_lindung + luas_produksi, 2) "
                + "FROM luas_hutan "
                + "WHERE CAST(luas_lindung AS CHAR) LIKE ? OR CAST(luas_produksi AS CHAR) LIKE ? "
                + "ORDER BY id_luas DESC";
        db.tampilTabel(jTable1, sql,
                new String[]{"ID", "Hutan Lindung (Ha)", "Hutan Produksi (Ha)", "Total Luas (Ha)"},
                key, key);
    }

    private void simpanData() {
        Double lindung = Validator.parseDouble(this, jTextField1, "Luas Hutan Lindung", false);
        if (lindung == null) return;
        Double produksi = Validator.parseDouble(this, jTextField2, "Luas Hutan Produksi", false);
        if (produksi == null) return;

        if (db.simpanDinamis("luas_hutan",
                new String[]{"luas_lindung", "luas_produksi", "id_user"},
                new Object[]{lindung, produksi, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data Luas Hutan berhasil disimpan.");
            resetForm();
            loadData("");
        }
    }

    private void ubahData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double lindung = Validator.parseDouble(this, jTextField1, "Luas Hutan Lindung", false);
        if (lindung == null) return;
        Double produksi = Validator.parseDouble(this, jTextField2, "Luas Hutan Produksi", false);
        if (produksi == null) return;

        if (db.ubahDinamis("luas_hutan", "id_luas", selectedId,
                new String[]{"luas_lindung", "luas_produksi", "id_user"},
                new Object[]{lindung, produksi, Session.getIdUser()})) {
            JOptionPane.showMessageDialog(this, "Data Luas Hutan berhasil diubah.");
            resetForm();
            loadData("");
        }
    }

    private void hapusData() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data Luas Hutan ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && db.hapusDinamis("luas_hutan", "id_luas", selectedId)) {
            JOptionPane.showMessageDialog(this, "Data Luas Hutan berhasil dihapus.");
            resetForm();
            loadData("");
        }
    }

    private void resetForm() {
        selectedId = null;
        jTextField1.setText("");
        jTextField2.setText("");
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
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("jLabel1");

        jTextField1.setText("jTextField1");

        jLabel2.setText("jLabel2");

        jTextField2.setText("jTextField2");

        jLabel3.setText("jLabel3");

        jTextField3.setText("jTextField3");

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
                    .addComponent(jLabel2)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        java.awt.EventQueue.invokeLater(() -> new frameLuasHutan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    // End of variables declaration//GEN-END:variables
}
