/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package core;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Apriadi Salim
 */
public class DbCrud {
    private static Connection koneksi;
    private static boolean offlineWarningShown = false;

    public DbCrud() {
        getConnection();
    }

    public Connection getConnection() {
        try {
            if (koneksi == null || koneksi.isClosed()) {
                Driver driver = new com.mysql.jdbc.Driver();
                DriverManager.registerDriver(driver);
                koneksi = DriverManager.getConnection(Config.getJdbcUrl(), Config.getUser(), Config.getPass());
                offlineWarningShown = false;
            }
        } catch (SQLException e) {
            koneksi = null;
            if (!offlineWarningShown) {
                offlineWarningShown = true;
                JOptionPane.showMessageDialog(null,
                        "Tidak dapat terhubung ke database MySQL!\n\n"
                        + "Pastikan:\n"
                        + "1. XAMPP sudah dibuka dan layanan MySQL berstatus Running (hijau)\n"
                        + "2. Database '" + Config.getDbName() + "' sudah di-import\n"
                        + "3. Pengaturan di config.properties sudah sesuai\n\n"
                        + "Detail: " + e.getMessage(),
                        "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
        return koneksi;
    }

    public boolean isConnected() {
        offlineWarningShown = false;
        return getConnection() != null;
    }

    public boolean authenticate(String username, String password) {
        Connection con = getConnection();
        if (con == null) return false;

        String sql = "SELECT id, name, username, hak_user FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Session.setUser(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("username"),
                            rs.getString("hak_user")
                    );
                    return true;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error login: " + e.getMessage());
        }
        return false;
    }

    public boolean duplicateKey(String tabel, String primaryKey, Object nilai) {
        Connection con = getConnection();
        if (con == null) return false;

        String sql = "SELECT 1 FROM `" + tabel + "` WHERE `" + primaryKey + "` = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, nilai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error cek duplicate key: " + e.getMessage());
            return false;
        }
    }

    public boolean simpanDinamis(String tabel, String[] kolom, Object[] nilai) {
        Connection con = getConnection();
        if (con == null) return false;

        StringBuilder cols = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                cols.append(", ");
                placeholders.append(", ");
            }
            cols.append("`").append(kolom[i]).append("`");
            placeholders.append("?");
        }

        String sql = "INSERT INTO `" + tabel + "` (" + cols + ") VALUES (" + placeholders + ")";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < nilai.length; i++) {
                ps.setObject(i + 1, nilai[i]);
            }
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menyimpan ke " + tabel + ":\n" + e.getMessage(),
                    "Error Simpan", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean ubahDinamis(String tabel, String primaryKey, Object nilaiPK, String[] kolom, Object[] nilai) {
        Connection con = getConnection();
        if (con == null) return false;

        StringBuilder sets = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) sets.append(", ");
            sets.append("`").append(kolom[i]).append("` = ?");
        }

        String sql = "UPDATE `" + tabel + "` SET " + sets + " WHERE `" + primaryKey + "` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < nilai.length; i++) {
                ps.setObject(i + 1, nilai[i]);
            }
            ps.setObject(nilai.length + 1, nilaiPK);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mengubah data " + tabel + ":\n" + e.getMessage(),
                    "Error Ubah", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean hapusDinamis(String tabel, String primaryKey, Object nilaiPK) {
        Connection con = getConnection();
        if (con == null) return false;

        String sql = "DELETE FROM `" + tabel + "` WHERE `" + primaryKey + "` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, nilaiPK);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menghapus data " + tabel + ":\n" + e.getMessage(),
                    "Error Hapus", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void tampilTabel(JTable tabel, String sql, String[] judulKolom, Object... params) {
        DefaultTableModel model = new DefaultTableModel(judulKolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Connection con = getConnection();
        if (con != null) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                for (int i = 0; i < params.length; i++) {
                    ps.setObject(i + 1, params[i]);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    int colCount = judulKolom.length;
                    while (rs.next()) {
                        Vector<Object> row = new Vector<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.add(rs.getObject(i));
                        }
                        model.addRow(row);
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Gagal memuat tabel:\n" + e.getMessage(),
                        "Error Tabel", JOptionPane.ERROR_MESSAGE);
            }
        }

        tabel.setModel(model);

        // Update otomatis counter jumlah data (Poin 6)
        Object prop = tabel.getClientProperty("rowCountLabel");
        if (prop instanceof JLabel) {
            ((JLabel) prop).setText("Menampilkan " + model.getRowCount()
                    + " data   •   Klik judul kolom untuk urutkan   •   Tekan Esc untuk reset");
        }
    }

    public void isiComboBox(JComboBox<ComboItem> combo, String sql, boolean nullable, String placeholder) {
        // Simpan pilihan sebelumnya agar tidak hilang saat auto-refresh (Poin 7)
        Object prevSelected = combo.getSelectedItem();
        Long prevId = (prevSelected instanceof ComboItem) ? ((ComboItem) prevSelected).getId() : null;

        combo.removeAllItems();
        if (nullable) {
            combo.addItem(new ComboItem(null, placeholder));
        }

        Connection con = getConnection();
        if (con == null) return;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                combo.addItem(new ComboItem(rs.getLong(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat pilihan dropdown:\n" + e.getMessage());
        }

        if (prevId != null) {
            UIHelper.selectComboById(combo, prevId);
        }
    }

    public byte[] getBlob(String tabel, String kolomBlob, String primaryKey, Object nilaiPK) {
        Connection con = getConnection();
        if (con == null) return null;

        String sql = "SELECT `" + kolomBlob + "` FROM `" + tabel + "` WHERE `" + primaryKey + "` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, nilaiPK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBytes(1);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat file gambar: " + e.getMessage());
        }
        return null;
    }

    public long hitungBaris(String tabel) {
        Connection con = getConnection();
        if (con == null) return 0;

        String sql = "SELECT COUNT(*) FROM `" + tabel + "`";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            System.err.println("Error hitungBaris(" + tabel + "): " + e.getMessage());
        }
        return 0;
    }

    public double hitungTotal(String sql) {
        Connection con = getConnection();
        if (con == null) return 0.0;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Error hitungTotal: " + e.getMessage());
        }
        return 0.0;
    }
}