/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package core;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 *
 * @author Apriadi Salim
 */
public class Config {
    private static final Properties props = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            props.load(fis);
        } catch (IOException e) {
            System.out.println("Info: config.properties tidak ditemukan, memakai konfigurasi default.");
        }
    }

    public static String getHost() {
        return props.getProperty("db.host", "localhost");
    }

    public static String getPort() {
        return props.getProperty("db.port", "3306");
    }

    public static String getDbName() {
        return props.getProperty("db.name", "kehutanan_2410010605");
    }

    public static String getUser() {
        return props.getProperty("db.user", "root");
    }

    public static String getPass() {
        return props.getProperty("db.pass", "");
    }

    public static String getJdbcUrl() {
        return "jdbc:mysql://" + getHost() + ":" + getPort() + "/" + getDbName();
    }
}
