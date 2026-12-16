/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package features.about;

import core.UIHelper;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.net.URI;
import java.net.URL;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.KeyStroke;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author Apriadi Salim
 */
public class frameAbout extends javax.swing.JFrame {   
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frameAbout.class.getName());
    private static final String JOURNAL_URL =
            "https://ejournal.poltekharber.ac.id/index.php/informatika/article/view/6262";
    
    /**
     * Creates new form frameAbout
     */
    public frameAbout() {
        initComponents();
        loadUI();
    }

    private void loadUI() {
        UIHelper.styleFrame(this, "Tentang Aplikasi", 640, 560, false);
        setMinimumSize(new Dimension(600, 520));
        setResizable(false);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UIHelper.BG_LIGHT);

        // 1. Header
        getContentPane().add(
                UIHelper.createHeader(
                        "Tentang SIKPH Kehutanan",
                        "Sistem Informasi Pengelolaan Hutan — Versi 1.0.0"
                ),
                BorderLayout.NORTH
        );

        // 2. Body
        JPanel body = new JPanel(new MigLayout("fillx, insets 18 22 18 22, gapy 14", "[grow, fill]"));
        body.setBackground(UIHelper.BG_LIGHT);

        // Card Profil Pengembang
        JPanel profileCard = new JPanel(new MigLayout("fillx, insets 18, gapx 18", "[120!][grow, fill]"));
        profileCard.setBackground(Color.WHITE);
        profileCard.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));

        profileCard.add(new AvatarPanel(loadProfileImage(), 112), "top, alignx center");

        JPanel infoPanel = new JPanel(new MigLayout("fillx, insets 0, gapy 6", "[115!][grow, fill]"));
        infoPanel.setOpaque(false);

        JLabel lblNama = new JLabel("Apriadi Salim");
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNama.setForeground(UIHelper.TEXT_DARK);
        infoPanel.add(lblNama, "span 2, wrap, gapbottom 4");

        addInfoRow(infoPanel, "NPM", "2410010605");
        addInfoRow(infoPanel, "Kelas", "5A Non Reguler Banjarmasin");
        addInfoRow(infoPanel, "Program Studi", "S1 Teknik Informatika");
        addInfoRow(infoPanel, "Universitas", "UNISKA Muhammad Arsyad Al Banjari Banjarmasin");
        addInfoRow(infoPanel, "Mata Kuliah", "Pemrograman Berbasis Object 2");

        profileCard.add(infoPanel, "growx, top");
        body.add(profileCard, "wrap");

        // Card Referensi Jurnal
        JPanel refCard = new JPanel(new MigLayout("fillx, insets 16, gapy 6", "[grow, fill]"));
        refCard.setBackground(Color.WHITE);
        refCard.setBorder(BorderFactory.createLineBorder(UIHelper.BORDER_COLOR));

        JLabel lblRefTitle = new JLabel("Referensi Jurnal Penelitian");
        lblRefTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRefTitle.setForeground(UIHelper.TEXT_DARK);
        refCard.add(lblRefTitle, "wrap");

        JLabel lblRefSub = new JLabel("Skema basis data dan ruang lingkup sistem mengacu pada publikasi jurnal berikut:");
        lblRefSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRefSub.setForeground(UIHelper.TEXT_MUTED);
        refCard.add(lblRefSub, "wrap");

        JLabel lblLink = new JLabel("<html><a href=''>" + JOURNAL_URL + "</a></html>");
        lblLink.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLink.setForeground(UIHelper.INFO);
        lblLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblLink.setToolTipText("Klik untuk membuka jurnal di browser");
        lblLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                bukaJurnal();
            }
        });
        refCard.add(lblLink, "gaptop 2, wrap");

        refCard.add(new JSeparator(), "gaptop 6, gapbottom 4, wrap");

        JLabel lblStack = new JLabel("Teknologi: Java Swing • FlatLaf • MigLayout • JCalendar • MySQL");
        lblStack.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStack.setForeground(UIHelper.TEXT_MUTED);
        refCard.add(lblStack);

        body.add(refCard, "wrap");

        // Footer Tombol Tutup
        JPanel footer = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        footer.setOpaque(false);

        JLabel lblHint = new JLabel("Tekan Esc untuk menutup jendela");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(UIHelper.TEXT_MUTED);
        footer.add(lblHint, "left");

        JButton btnTutup = new JButton("Tutup");
        UIHelper.stylePrimaryButton(btnTutup, "Tutup");
        btnTutup.addActionListener(e -> dispose());
        footer.add(btnTutup, "w 100!, h 32!, right");

        body.add(footer);

        // Shortcut Esc untuk menutup jendela
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeAbout");
        getRootPane().getActionMap().put("closeAbout", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        getContentPane().add(body, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel lblKey = new JLabel(label);
        lblKey.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblKey.setForeground(UIHelper.TEXT_MUTED);

        JLabel lblVal = new JLabel("<html>" + value + "</html>");
        lblVal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblVal.setForeground(UIHelper.TEXT_DARK);

        panel.add(lblKey, "top");
        panel.add(lblVal, "growx, wrap");
    }

    private Image loadProfileImage() {
        URL url = getClass().getResource("/assets/profile.jpg");
        if (url == null) {
            url = getClass().getResource("/assets/profile.png");
        }
        return (url != null) ? new ImageIcon(url).getImage() : null;
    }

    private void bukaJurnal() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(JOURNAL_URL));
            } else {
                JOptionPane.showMessageDialog(this, "Salin tautan berikut di browser:\n" + JOURNAL_URL);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka browser:\n" + ex.getMessage(),
                    "Info", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static class AvatarPanel extends JPanel {
        private final Image image;
        private final int size;

        AvatarPanel(Image image, int size) {
            this.image = image;
            this.size = size;
            setOpaque(false);
            setPreferredSize(new Dimension(size + 8, size + 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int pad = 4;
            Ellipse2D.Double circle = new Ellipse2D.Double(pad, pad, size, size);

            if (image != null) {
                int imgW = image.getWidth(this);
                int imgH = image.getHeight(this);
                if (imgW > 0 && imgH > 0) {
                    // Center-crop persegi agar foto tidak gepeng
                    int side = Math.min(imgW, imgH);
                    int sx = (imgW - side) / 2;
                    int sy = (imgH - side) / 2;
                    g2.setClip(circle);
                    g2.drawImage(image, pad, pad, pad + size, pad + size, sx, sy, sx + side, sy + side, this);
                    g2.setClip(null);
                }
            } else {
                g2.setColor(UIHelper.PRIMARY_SOFT);
                g2.fill(circle);
                g2.setColor(UIHelper.PRIMARY_DARK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
                FontMetrics fm = g2.getFontMetrics();
                String initials = "AS";
                int tx = pad + (size - fm.stringWidth(initials)) / 2;
                int ty = pad + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initials, tx, ty);
            }

            g2.setColor(UIHelper.PRIMARY);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(circle);
            g2.dispose();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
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
        java.awt.EventQueue.invokeLater(() -> new frameAbout().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
