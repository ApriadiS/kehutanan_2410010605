/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package core;

/**
 *
 * @author LENOVO
 */
public class Session {
    private static Long idUser;
    private static String name;
    private static String username;
    private static String hakUser;

    private Session() {
    }

    public static void setUser(long id, String nama, String uname, String role) {
        idUser = id;
        name = nama;
        username = uname;
        hakUser = role;
    }

    public static void clear() {
        idUser = null;
        name = null;
        username = null;
        hakUser = null;
    }

    public static boolean isLoggedIn() {
        return idUser != null;
    }

    public static boolean isAdmin() {
        return "admin".equalsIgnoreCase(hakUser);
    }

    public static Long getIdUser() {
        return idUser;
    }

    public static String getName() {
        return name != null ? name : "-";
    }

    public static String getUsername() {
        return username != null ? username : "-";
    }

    public static String getHakUser() {
        return hakUser != null ? hakUser : "user";
    }
}
