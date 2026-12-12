/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package red;

/**
 *
 * @author luise
 */
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class ConfiguracionRed {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = ConfiguracionRed.class.getClassLoader().getResourceAsStream("red.properties")) {
            if (is != null) {
                PROPS.load(is);
            } else {
                try (FileInputStream fis = new FileInputStream("config/red.properties")) {
                    PROPS.load(fis);
                }
            }
        } catch (Exception e) {
            System.err.println("[CONFIG] No se pudo cargar red.properties, usando valores por defecto: " + e.getMessage());
        }
    }

    public static String get(String clave, String defecto) {
        return PROPS.getProperty(clave, defecto);
    }

    public static int getInt(String clave, int defecto) {
        try {
            return Integer.parseInt(PROPS.getProperty(clave, String.valueOf(defecto)).trim());
        } catch (NumberFormatException e) {
            return defecto;
        }
    }
}
