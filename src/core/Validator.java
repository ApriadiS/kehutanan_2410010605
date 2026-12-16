/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package core;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
/**
 *
 * @author Apriadi Salim
 */
public class Validator {

    public static boolean wajibIsi(Component parent, JTextField field, String namaField) {
        if (field.getText() == null || field.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, namaField + " wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return false;
        }
        return true;
    }

    public static Integer parseInt(Component parent, JTextField field, String namaField, boolean opsional) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            if (opsional) return null;
            JOptionPane.showMessageDialog(parent, namaField + " wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, namaField + " harus berupa bilangan bulat!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return null;
        }
    }

    public static Long parseLong(Component parent, JTextField field, String namaField, boolean opsional) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            if (opsional) return null;
            JOptionPane.showMessageDialog(parent, namaField + " wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, namaField + " harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return null;
        }
    }

    public static Double parseDouble(Component parent, JTextField field, String namaField, boolean opsional) {
        String text = field.getText().trim().replace(",", ".");
        if (text.isEmpty()) {
            if (opsional) return null;
            JOptionPane.showMessageDialog(parent, namaField + " wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return null;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, namaField + " harus berupa angka desimal!", "Validasi", JOptionPane.WARNING_MESSAGE);
            field.requestFocus();
            return null;
        }
    }
}
