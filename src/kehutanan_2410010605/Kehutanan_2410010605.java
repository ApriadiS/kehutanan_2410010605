/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package kehutanan_2410010605;

import core.UIHelper;
import features.auth.frameLogin;
import javax.swing.SwingUtilities;

/**
 *
 * @author Apriadi Salim
 */
public class Kehutanan_2410010605 {

    public static void main(String[] args) {
        UIHelper.initTheme();
        SwingUtilities.invokeLater(() -> new frameLogin().setVisible(true));
    }
}